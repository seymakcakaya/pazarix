package com.pazarix.service;

import com.pazarix.entity.CartItem;
import com.pazarix.entity.Product;
import com.pazarix.repository.CartItemRepository;
import com.pazarix.repository.ProductRepository;
import com.pazarix.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CartService {
    private final CartItemRepository cart;
    private final ProductRepository products;
    private final UserRepository users;

    public CartService(CartItemRepository cart, ProductRepository products, UserRepository users) {
        this.cart = cart;
        this.products = products;
        this.users = users;
    }

    public List<CartItem> items(Long userId) {
        return cart.findByUserIdOrderByIdDesc(userId);
    }

    public long count(Long userId) {
        return cart.sumQuantityByUserId(userId);
    }

    public BigDecimal subtotal(Long userId) {
        return items(userId).stream().map(CartItem::getLineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional
    public CartItem add(Long userId, Long productId, int qty) {
        if (qty < 1) throw new BusinessException("Adet en az 1 olmalıdır");
        Product p = products.findById(productId)
                .filter(Product::isPurchasable)
                .orElseThrow(() -> new BusinessException("Ürün satışta değil"));
        CartItem item = cart.findByUserIdAndProductId(userId, productId).orElseGet(() -> {
            CartItem c = new CartItem();
            c.setUser(users.getReferenceById(userId));
            c.setProduct(p);
            c.setQuantity(0);
            return c;
        });
        int newQty = item.getQuantity() + qty;
        if (newQty > p.getStock()) {
            throw new BusinessException(p.getStock() == 0 ? "Ürün stokta yok"
                    : "Stokta yalnızca " + p.getStock() + " adet var");
        }
        item.setQuantity(newQty);
        return cart.save(item);
    }

    @Transactional
    public CartItem updateQuantity(Long userId, Long itemId, int qty) {
        CartItem item = owned(userId, itemId);
        if (qty < 1) throw new BusinessException("Adet en az 1 olmalıdır");
        if (qty > item.getProduct().getStock()) {
            throw new BusinessException("Stokta yalnızca " + item.getProduct().getStock() + " adet var");
        }
        item.setQuantity(qty);
        return item;
    }

    @Transactional
    public void remove(Long userId, Long itemId) {
        cart.delete(owned(userId, itemId));
    }

    private CartItem owned(Long userId, Long itemId) {
        CartItem item = cart.findById(itemId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!item.getUser().getId().equals(userId)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return item;
    }
}
