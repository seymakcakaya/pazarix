package com.pazarix.service;

import com.pazarix.entity.*;
import com.pazarix.repository.OrderItemRepository;
import com.pazarix.repository.ReturnRequestRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * ÜRÜN İADESİ
 *  - Müşteri, teslim edilmiş bir kalem için sipariş tarihinden itibaren 30 gün içinde iade talebi açar.
 *  - İade tutarı, kupon indirimi orantılı dağıtılarak hesaplanır: kalem × (ödenen / ara toplam).
 *  - Talebi yalnızca o ürünün satıcısı onaylar/reddeder.
 *  - Onayda: kalem "İade Edildi" olur, stok geri eklenir.
 *  - Para iadesi demo amaçlıdır (gerçek ödeme altyapısı yok).
 */
@Service
public class ReturnService {
    public static final int RETURN_DAYS = 30;

    private final ReturnRequestRepository returns;
    private final OrderItemRepository orderItems;

    public ReturnService(ReturnRequestRepository returns, OrderItemRepository orderItems) {
        this.returns = returns;
        this.orderItems = orderItems;
    }

    public List<ReturnRequest> forCustomer(Long userId) {
        return returns.findByCustomerIdOrderByIdDesc(userId);
    }

    public List<ReturnRequest> forStore(Long storeId) {
        return returns.findByStore(storeId);
    }

    public long pendingForStore(Long storeId) {
        return returns.countByStoreAndStatus(storeId, ReturnStatus.REQUESTED);
    }

    /** Bu kalem şu an iade edilebilir mi? (sipariş detayında butonu göstermek için) */
    public boolean canRequest(OrderItem item) {
        return item.getStatus() == OrderStatus.DELIVERED
                && item.getOrder().getCreatedAt().plusDays(RETURN_DAYS).isAfter(LocalDateTime.now())
                && returns.findByOrderItemId(item.getId()).isEmpty();
    }

    @Transactional
    public ReturnRequest request(Long userId, Long itemId, String reason) {
        OrderItem item = orderItems.findById(itemId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Order order = item.getOrder();
        if (!order.getCustomer().getId().equals(userId)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        if (reason == null || reason.trim().length() < 5) throw new BusinessException("Lütfen iade nedenini yazın (en az 5 karakter)");
        if (returns.findByOrderItemId(itemId).isPresent()) throw new BusinessException("Bu ürün için zaten iade talebi var");
        if (item.getStatus() != OrderStatus.DELIVERED) throw new BusinessException("Yalnızca teslim edilmiş ürünler iade edilebilir");
        if (order.getCreatedAt().plusDays(RETURN_DAYS).isBefore(LocalDateTime.now())) {
            throw new BusinessException("İade süresi (" + RETURN_DAYS + " gün) dolmuş");
        }
        BigDecimal refund = order.getTotalAmount().signum() == 0 ? BigDecimal.ZERO
                : item.getLineTotal().multiply(order.getFinalAmount()).divide(order.getTotalAmount(), 2, RoundingMode.HALF_UP);
        ReturnRequest r = new ReturnRequest();
        r.setOrderItem(item);
        r.setCustomer(order.getCustomer());
        r.setReason(reason.trim());
        r.setRefundAmount(refund);
        r.setStatus(ReturnStatus.REQUESTED);
        return returns.save(r);
    }

    /** Satıcı kararı. Sahiplik: talep yalnızca ürünün mağazasının sahibine açıktır. */
    @Transactional
    public ReturnRequest decide(Long sellerId, Long returnId, boolean approve, String note) {
        ReturnRequest r = returns.findById(returnId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        OrderItem item = r.getOrderItem();
        if (!item.getProduct().getStore().getSeller().getId().equals(sellerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        if (r.getStatus() != ReturnStatus.REQUESTED) throw new BusinessException("Bu talep zaten sonuçlandırılmış");
        if (!approve && (note == null || note.trim().isEmpty())) throw new BusinessException("Ret için müşteriye bir açıklama yazın");
        r.setSellerNote(note == null || note.trim().isEmpty() ? null : note.trim());
        r.setResolvedAt(LocalDateTime.now());
        if (approve) {
            r.setStatus(ReturnStatus.APPROVED);
            item.setStatus(OrderStatus.RETURNED);
            item.getProduct().setStock(item.getProduct().getStock() + item.getQuantity());
        } else {
            r.setStatus(ReturnStatus.REJECTED);
        }
        return r;
    }
}
