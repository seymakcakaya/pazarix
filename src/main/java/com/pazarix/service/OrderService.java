package com.pazarix.service;

import com.pazarix.dto.Quote;
import java.util.stream.Collectors;
import com.pazarix.entity.*;
import com.pazarix.repository.CartItemRepository;
import com.pazarix.repository.OrderItemRepository;
import com.pazarix.repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orders;
    private final OrderItemRepository orderItems;
    private final CartItemRepository cart;
    private final CouponService couponService;
    private final AddressService addressService;

    public OrderService(OrderRepository orders, OrderItemRepository orderItems, CartItemRepository cart,
                        CouponService couponService, AddressService addressService) {
        this.orders = orders;
        this.orderItems = orderItems;
        this.cart = cart;
        this.couponService = couponService;
        this.addressService = addressService;
    }

    /**
     * Fiyat hesabı: ara toplam -> kupon indirimi -> ödenecek tutar.
     * strictCoupon=false iken geçersiz kupon hata fırlatmaz, sadece mesaj döner (canlı doğrulama için).
     */
    public Quote quote(Long userId, String couponCode, boolean strictCoupon) {
        List<CartItem> items = cart.findByUserIdOrderByIdDesc(userId);
        BigDecimal subtotal = items.stream().map(CartItem::getLineTotal).reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        Coupon coupon = null;
        String couponError = null;
        if (couponCode != null && !couponCode.trim().isEmpty()) {
            try {
                coupon = couponService.validate(couponCode, subtotal);
            } catch (BusinessException e) {
                if (strictCoupon) throw e;
                couponError = e.getMessage();
            }
        }
        BigDecimal couponDiscount = coupon == null ? BigDecimal.ZERO.setScale(2) : coupon.discountFor(subtotal);
        BigDecimal finalAmount = subtotal.subtract(couponDiscount).setScale(2, RoundingMode.HALF_UP);

        return new Quote(subtotal, coupon == null ? null : coupon.getCode(), coupon == null ? null : coupon.getLabel(),
                couponError, couponDiscount, finalAmount);
    }

    /** Sepetten sipariş oluşturma (tek transaction): stok düş, kupon uygula, sepeti boşalt. */
    @Transactional
    public Order checkout(Long userId, Long addressId, String couponCode) {
        if (addressId == null) throw new BusinessException("Lütfen teslimat adresi seçiniz");
        Address address = addressService.owned(addressId, userId);
        List<CartItem> items = cart.findByUserIdOrderByIdDesc(userId);
        if (items.isEmpty()) throw new BusinessException("Sepetiniz boş");

        Quote q = quote(userId, couponCode, true);

        Order order = new Order();
        order.setCustomer(address.getUser());
        order.setShippingAddress(address);
        order.setStatus(OrderStatus.PREPARING);
        for (CartItem ci : items) {
            Product p = ci.getProduct();
            if (!p.isPurchasable()) {
                throw new BusinessException("\"" + p.getName() + "\" artık satışta değil, sepetten çıkarınız");
            }
            if (ci.getQuantity() > p.getStock()) {
                throw new BusinessException("\"" + p.getName() + "\" için stok yetersiz (kalan: " + p.getStock() + ")");
            }
            p.setStock(p.getStock() - ci.getQuantity());
            OrderItem oi = new OrderItem();
            oi.setProduct(p);
            oi.setUnitPrice(p.getPrice());
            oi.setQuantity(ci.getQuantity());
            oi.setStatus(OrderStatus.PREPARING);
            order.addItem(oi);
        }
        order.setCoupon(q.getCouponCode() == null ? null : couponService.validate(q.getCouponCode(), q.getSubtotal()));
        order.setTotalAmount(q.getSubtotal());
        order.setFinalAmount(q.getFinalAmount());
        Order saved = orders.save(order);

        cart.deleteAllByUserId(userId);
        return saved;
    }

    public List<Order> customerOrders(Long userId) {
        return orders.findByCustomerIdOrderByIdDesc(userId);
    }

    public Order getForCustomer(Long orderId, Long userId) {
        Order o = get(orderId);
        if (!o.getCustomer().getId().equals(userId)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return o;
    }

    public Order get(Long orderId) {
        return orders.findById(orderId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public List<Order> listForAdmin(OrderStatus status) {
        return status == null ? orders.findAllByOrderByIdDesc() : orders.findByStatusOrderByIdDesc(status);
    }

    /** Müşteri iptali: tüm kalemler hâlâ "Hazırlanıyor" ise. */
    @Transactional
    public Order cancelByCustomer(Long orderId, Long userId) {
        Order o = getForCustomer(orderId, userId);
        if (o.getStatus() != OrderStatus.PREPARING) {
            throw new BusinessException("Sadece hazırlanan siparişler iptal edilebilir");
        }
        cancel(o);
        return o;
    }

    /**
     * Satıcı yalnızca KENDİ mağazasına ait kalemin durumunu ileri taşıyabilir:
     * Hazırlanıyor -> Kargoda -> Teslim Edildi
     */
    @Transactional
    public OrderItem updateItemStatusBySeller(Long itemId, Long sellerId, OrderStatus newStatus) {
        OrderItem item = orderItems.findById(itemId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!item.getProduct().getStore().getSeller().getId().equals(sellerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        if (item.getStatus() == OrderStatus.CANCELLED || item.getStatus() == OrderStatus.DELIVERED
                || item.getStatus() == OrderStatus.RETURNED) {
            throw new BusinessException("Bu kalemin durumu artık değiştirilemez");
        }
        if (newStatus == OrderStatus.CANCELLED || newStatus == OrderStatus.RETURNED
                || newStatus.ordinal() <= item.getStatus().ordinal()) {
            throw new BusinessException("Durum yalnızca ileri taşınabilir");
        }
        item.setStatus(newStatus);
        refreshOrderStatus(item.getOrder());
        return item;
    }

    /** Admin: siparişin tüm kalemlerini birlikte günceller. */
    @Transactional
    public Order updateStatusByAdmin(Long orderId, OrderStatus status) {
        Order o = get(orderId);
        if (o.getStatus() == OrderStatus.CANCELLED) throw new BusinessException("İptal edilmiş sipariş değiştirilemez");
        if (o.getStatus() == OrderStatus.DELIVERED) throw new BusinessException("Teslim edilmiş sipariş değiştirilemez");
        if (status == OrderStatus.RETURNED) throw new BusinessException("İade, müşteri talebi ve satıcı onayıyla yapılır");
        if (status == OrderStatus.CANCELLED) {
            cancel(o);
        } else {
            o.getItems().forEach(i -> i.setStatus(status));
            refreshOrderStatus(o);
        }
        return o;
    }

    private void cancel(Order o) {
        for (OrderItem i : o.getItems()) {
            i.getProduct().setStock(i.getProduct().getStock() + i.getQuantity());
            i.setStatus(OrderStatus.CANCELLED);
        }
        o.setStatus(OrderStatus.CANCELLED);
        o.setCancelledAt(java.time.LocalDateTime.now());
    }

    /** Sipariş genel durumu kalemlerden türetilir. */
    private void refreshOrderStatus(Order o) {
        List<OrderItem> live = o.getItems().stream().filter(i -> i.getStatus() != OrderStatus.CANCELLED).collect(Collectors.toList());
        OrderStatus s;
        if (live.isEmpty()) s = OrderStatus.CANCELLED;
        else if (live.stream().allMatch(i -> i.getStatus() == OrderStatus.DELIVERED)) s = OrderStatus.DELIVERED;
        else if (live.stream().anyMatch(i -> i.getStatus() != OrderStatus.PREPARING)) s = OrderStatus.SHIPPED;
        else s = OrderStatus.PREPARING;
        o.setStatus(s);
    }
}
