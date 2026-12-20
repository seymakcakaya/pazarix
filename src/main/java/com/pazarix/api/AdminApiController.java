package com.pazarix.api;

import com.pazarix.entity.*;
import com.pazarix.security.AppUserDetails;
import com.pazarix.service.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/admin/api")
@PreAuthorize("hasRole('ADMIN')")
public class AdminApiController {
    private final UserService userService;
    private final StoreService storeService;
    private final CategoryService categoryService;
    private final CouponService couponService;
    private final ProductService productService;
    private final OrderService orderService;
    private final ReviewService reviewService;

    public AdminApiController(UserService userService, StoreService storeService, CategoryService categoryService,
                              CouponService couponService, ProductService productService, OrderService orderService,
                              ReviewService reviewService) {
        this.userService = userService;
        this.storeService = storeService;
        this.categoryService = categoryService;
        this.couponService = couponService;
        this.productService = productService;
        this.orderService = orderService;
        this.reviewService = reviewService;
    }


    @PostMapping("/users/{id}/toggle")
    public Map<String, Object> toggleUser(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails me) {
        User u = userService.toggleActive(id, me.getId());
        Map<String, Object> m = Json.ok(u.isActive() ? "Kullanıcı aktif edildi" : "Kullanıcı pasif yapıldı");
        m.put("active", u.isActive());
        return m;
    }

    @PostMapping("/stores/{id}/toggle")
    public Map<String, Object> toggleStore(@PathVariable Long id) {
        Store s = storeService.toggleApproved(id);
        Map<String, Object> m = Json.ok(s.getStoreName() + (s.isApproved() ? " onaylandı" : " onayı kaldırıldı"));
        m.put("approved", s.isApproved());
        return m;
    }


    @GetMapping("/categories")
    public List<Map<String, Object>> categories() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Category c : categoryService.all()) {
            list.add(Json.category(c, categoryService.productCount(c.getId())));
        }
        return list;
    }

    public static class CategoryRequest {
        private String name;
        private String description;
        private String icon;

        public CategoryRequest() {}

        public CategoryRequest(String name, String description, String icon) {
            this.name = name;
            this.description = description;
            this.icon = icon;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getIcon() { return icon; }
        public void setIcon(String icon) { this.icon = icon; }
    }

    @PostMapping("/categories")
    public Map<String, Object> createCategory(@RequestBody CategoryRequest r) {
        categoryService.save(null, r.getName(), r.getDescription(), r.getIcon());
        return Json.ok("Kategori eklendi");
    }

    @PutMapping("/categories/{id}")
    public Map<String, Object> updateCategory(@PathVariable Long id, @RequestBody CategoryRequest r) {
        categoryService.save(id, r.getName(), r.getDescription(), r.getIcon());
        return Json.ok("Kategori güncellendi");
    }

    @PostMapping("/categories/{id}/toggle")
    public Map<String, Object> toggleCategory(@PathVariable Long id) {
        Category c = categoryService.toggleActive(id);
        Map<String, Object> m = Json.ok(c.getName() + (c.isActive() ? " aktif yapıldı" : " pasif yapıldı"));
        m.put("active", c.isActive());
        return m;
    }



    @GetMapping("/coupons")
    public List<Map<String, Object>> coupons() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Coupon c : couponService.all()) {
            list.add(Json.coupon(c));
        }
        return list;
    }

    public static class CouponRequest {
        private String code;
        private String discountType;
        private BigDecimal discountValue;
        private BigDecimal minOrderAmount;
        private String expiryDate;
        private Boolean active;

        public CouponRequest() {}

        public CouponRequest(String code, String discountType, BigDecimal discountValue, BigDecimal minOrderAmount, String expiryDate, Boolean active) {
            this.code = code;
            this.discountType = discountType;
            this.discountValue = discountValue;
            this.minOrderAmount = minOrderAmount;
            this.expiryDate = expiryDate;
            this.active = active;
        }

        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }
        public String getDiscountType() { return discountType; }
        public void setDiscountType(String discountType) { this.discountType = discountType; }
        public BigDecimal getDiscountValue() { return discountValue; }
        public void setDiscountValue(BigDecimal discountValue) { this.discountValue = discountValue; }
        public BigDecimal getMinOrderAmount() { return minOrderAmount; }
        public void setMinOrderAmount(BigDecimal minOrderAmount) { this.minOrderAmount = minOrderAmount; }
        public String getExpiryDate() { return expiryDate; }
        public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }
        public Boolean getActive() { return active; }
        public void setActive(Boolean active) { this.active = active; }
    }

    @PostMapping("/coupons")
    public Map<String, Object> createCoupon(@RequestBody CouponRequest r) {
        couponService.save(null, r.getCode(), r.getDiscountType(), r.getDiscountValue(), r.getMinOrderAmount(),
                r.getExpiryDate(), r.getActive() == null || r.getActive());
        return Json.ok("Kupon eklendi");
    }

    @PutMapping("/coupons/{id}")
    public Map<String, Object> updateCoupon(@PathVariable Long id, @RequestBody CouponRequest r) {
        couponService.save(id, r.getCode(), r.getDiscountType(), r.getDiscountValue(), r.getMinOrderAmount(),
                r.getExpiryDate(), r.getActive() == null || r.getActive());
        return Json.ok("Kupon güncellendi");
    }

    @DeleteMapping("/coupons/{id}")
    public Map<String, Object> deleteCoupon(@PathVariable Long id) {
        couponService.delete(id);
        return Json.ok("Kupon silindi");
    }

    @PostMapping("/products/{id}/toggle")
    public Map<String, Object> toggleProduct(@PathVariable Long id) {
        Product p = productService.toggleActiveByAdmin(id);
        Map<String, Object> m = Json.ok(p.isActive() ? "Ürün yayına alındı" : "Ürün yayından kaldırıldı");
        m.put("active", p.isActive());
        return m;
    }

    @DeleteMapping("/reviews/{id}")
    public Map<String, Object> deleteReview(@PathVariable Long id) {
        reviewService.delete(id);
        return Json.ok("Yorum silindi");
    }

    public static class StatusRequest {
        private String status;

        public StatusRequest() {}

        public StatusRequest(String status) {
            this.status = status;
        }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    @PutMapping("/orders/{id}/status")
    public Map<String, Object> orderStatus(@PathVariable Long id, @RequestBody StatusRequest req) {
        Order o = orderService.updateStatusByAdmin(id, OrderStatus.valueOf(req.getStatus()));
        Map<String, Object> m = Json.ok(o.getOrderNo() + " → " + o.getStatus().getLabel());
        m.put("status", o.getStatus().name());
        m.put("statusLabel", o.getStatus().getLabel());
        m.put("statusColor", o.getStatus().getColor());
        return m;
    }
}
