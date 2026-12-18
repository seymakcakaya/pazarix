package com.pazarix.api;

import com.pazarix.dto.Quote;
import com.pazarix.entity.Address;
import com.pazarix.entity.CartItem;
import com.pazarix.entity.Order;
import com.pazarix.entity.ReturnRequest;
import com.pazarix.entity.Review;
import com.pazarix.security.AppUserDetails;
import com.pazarix.service.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api")
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerApiController {
    private final CartService cartService;
    private final FavoriteService favoriteService;
    private final ReviewService reviewService;
    private final OrderService orderService;
    private final AddressService addressService;
    private final ReturnService returnService;

    public CustomerApiController(CartService cartService, FavoriteService favoriteService, ReviewService reviewService,
                                 OrderService orderService, AddressService addressService, ReturnService returnService) {
        this.returnService = returnService;
        this.cartService = cartService;
        this.favoriteService = favoriteService;
        this.reviewService = reviewService;
        this.orderService = orderService;
        this.addressService = addressService;
    }


    @GetMapping("/cart")
    public Map<String, Object> cart(@AuthenticationPrincipal AppUserDetails me) {
        return cartState(me.getId());
    }

    public static class AddRequest {
        private Long productId;
        private Integer quantity;

        public AddRequest() {}

        public AddRequest(Long productId, Integer quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }

        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
    }

    @PostMapping("/cart/add")
    public Map<String, Object> add(@RequestBody AddRequest req, @AuthenticationPrincipal AppUserDetails me) {
        cartService.add(me.getId(), req.getProductId(), req.getQuantity() == null ? 1 : req.getQuantity());
        Map<String, Object> m = Json.ok("Ürün sepete eklendi");
        m.put("cartCount", cartService.count(me.getId()));
        return m;
    }

    public static class QtyRequest {
        private Integer quantity;

        public QtyRequest() {}

        public QtyRequest(Integer quantity) {
            this.quantity = quantity;
        }

        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
    }

    @PutMapping("/cart/{itemId}")
    public Map<String, Object> update(@PathVariable Long itemId, @RequestBody QtyRequest req,
                                      @AuthenticationPrincipal AppUserDetails me) {
        cartService.updateQuantity(me.getId(), itemId, req.getQuantity() == null ? 0 : req.getQuantity());
        return cartState(me.getId());
    }

    @DeleteMapping("/cart/{itemId}")
    public Map<String, Object> remove(@PathVariable Long itemId, @AuthenticationPrincipal AppUserDetails me) {
        cartService.remove(me.getId(), itemId);
        return cartState(me.getId());
    }

    private Map<String, Object> cartState(Long userId) {
        Map<String, Object> m = Json.ok(null);
        List<Map<String, Object>> items = new ArrayList<>();
        for (CartItem c : cartService.items(userId)) {
            items.add(Json.cartItem(c));
        }
        m.put("items", items);
        m.put("subtotal", cartService.subtotal(userId));
        m.put("cartCount", cartService.count(userId));
        return m;
    }

    // ---------------- Ödeme: canlı kupon doğrulama ----------------

    @GetMapping("/checkout/quote")
    public Map<String, Object> quote(@RequestParam(required = false) String coupon,
                                     @AuthenticationPrincipal AppUserDetails me) {
        Quote q = orderService.quote(me.getId(), coupon, false);
        Map<String, Object> m = Json.ok(q.getCouponError() != null ? q.getCouponError()
                : q.getCouponCode() != null ? q.getCouponCode() + " uygulandı (" + q.getCouponLabel() + ")" : null);
        m.put("couponValid", q.getCouponCode() != null);
        m.put("quote", q);
        return m;
    }

    // ---------------- Adres defteri (Vue CRUD) ----------------

    @GetMapping("/addresses")
    public List<Map<String, Object>> addresses(@AuthenticationPrincipal AppUserDetails me) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Address a : addressService.list(me.getId())) {
            list.add(Json.address(a));
        }
        return list;
    }

    public static class AddressRequest {
        private String title;
        private String city;
        private String district;
        private String fullAddress;
        private Boolean isDefault;

        public AddressRequest() {}

        public AddressRequest(String title, String city, String district, String fullAddress, Boolean isDefault) {
            this.title = title;
            this.city = city;
            this.district = district;
            this.fullAddress = fullAddress;
            this.isDefault = isDefault;
        }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }
        public String getDistrict() { return district; }
        public void setDistrict(String district) { this.district = district; }
        public String getFullAddress() { return fullAddress; }
        public void setFullAddress(String fullAddress) { this.fullAddress = fullAddress; }
        public Boolean getIsDefault() { return isDefault; }
        public void setIsDefault(Boolean isDefault) { this.isDefault = isDefault; }
    }

    @PostMapping("/addresses")
    public Map<String, Object> createAddress(@RequestBody AddressRequest r, @AuthenticationPrincipal AppUserDetails me) {
        addressService.save(me.getId(), null, r.getTitle(), r.getCity(), r.getDistrict(), r.getFullAddress(), Boolean.TRUE.equals(r.getIsDefault()));
        return Json.ok("Adres eklendi");
    }

    @PutMapping("/addresses/{id}")
    public Map<String, Object> updateAddress(@PathVariable Long id, @RequestBody AddressRequest r,
                                             @AuthenticationPrincipal AppUserDetails me) {
        addressService.save(me.getId(), id, r.getTitle(), r.getCity(), r.getDistrict(), r.getFullAddress(), Boolean.TRUE.equals(r.getIsDefault()));
        return Json.ok("Adres güncellendi");
    }

    @PostMapping("/addresses/{id}/default")
    public Map<String, Object> defaultAddress(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails me) {
        addressService.setDefault(id, me.getId());
        return Json.ok("Varsayılan adres değiştirildi");
    }

    @DeleteMapping("/addresses/{id}")
    public Map<String, Object> deleteAddress(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails me) {
        addressService.delete(id, me.getId());
        return Json.ok("Adres silindi");
    }

    // ---------------- Favoriler ----------------

    @PostMapping("/favorites/{productId}/toggle")
    public Map<String, Object> toggleFavorite(@PathVariable Long productId, @AuthenticationPrincipal AppUserDetails me) {
        boolean fav = favoriteService.toggle(me.getId(), productId);
        Map<String, Object> m = Json.ok(fav ? "Favorilere eklendi" : "Favorilerden çıkarıldı");
        m.put("favorited", fav);
        return m;
    }

    // ---------------- Yorumlar ----------------

    public static class ReviewRequest {
        private Long productId;
        private Integer rating;
        private String comment;

        public ReviewRequest() {}

        public ReviewRequest(Long productId, Integer rating, String comment) {
            this.productId = productId;
            this.rating = rating;
            this.comment = comment;
        }

        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        public Integer getRating() { return rating; }
        public void setRating(Integer rating) { this.rating = rating; }
        public String getComment() { return comment; }
        public void setComment(String comment) { this.comment = comment; }
    }

    @PostMapping("/reviews")
    public Map<String, Object> addReview(@RequestBody ReviewRequest req, @AuthenticationPrincipal AppUserDetails me) {
        Review r = reviewService.add(me.getId(), req.getProductId(), req.getRating() == null ? 0 : req.getRating(), req.getComment());
        Map<String, Object> m = Json.ok("Değerlendirmeniz eklendi, teşekkürler!");
        Map<String, Object> review = new HashMap<>();
        review.put("id", r.getId());
        review.put("user", r.getUser().getFullName());
        review.put("rating", r.getRating());
        review.put("comment", r.getComment() == null ? "" : r.getComment());
        review.put("date", r.getCreatedAt().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));
        m.put("review", review);
        return m;
    }

    // ---------------- İade talebi ----------------

    public static class ReturnRequestBody {
        private Long itemId;
        private String reason;

        public ReturnRequestBody() {}

        public ReturnRequestBody(Long itemId, String reason) {
            this.itemId = itemId;
            this.reason = reason;
        }

        public Long getItemId() { return itemId; }
        public void setItemId(Long itemId) { this.itemId = itemId; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }

    @PostMapping("/returns")
    public Map<String, Object> requestReturn(@RequestBody ReturnRequestBody b, @AuthenticationPrincipal AppUserDetails me) {
        ReturnRequest r = returnService.request(me.getId(), b.getItemId(), b.getReason());
        Map<String, Object> m = Json.ok("İade talebiniz satıcıya iletildi");
        m.put("statusLabel", r.getStatus().getLabel());
        m.put("statusColor", r.getStatus().getColor());
        m.put("refundAmount", r.getRefundAmount());
        return m;
    }

    // ---------------- Sipariş iptali ----------------

    @PostMapping("/orders/{id}/cancel")
    public Map<String, Object> cancel(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails me) {
        Order o = orderService.cancelByCustomer(id, me.getId());
        Map<String, Object> m = Json.ok("Sipariş iptal edildi");
        m.put("statusLabel", o.getStatus().getLabel());
        m.put("statusColor", o.getStatus().getColor());
        return m;
    }
}
