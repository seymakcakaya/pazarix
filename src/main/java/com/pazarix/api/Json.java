package com.pazarix.api;

import com.pazarix.entity.*;

import java.util.LinkedHashMap;
import java.util.Map;


final class Json {
    private Json() { }

    static Map<String, Object> ok(String message) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("success", true);
        m.put("message", message);
        return m;
    }

    static Map<String, Object> product(Product p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.getId());
        m.put("name", p.getName());
        m.put("price", p.getPrice());
        m.put("stock", p.getStock());
        m.put("imageUrl", p.getImageUrl());
        m.put("category", p.getCategory().getName());
        m.put("categoryIcon", p.getCategory().getIcon());
        m.put("active", p.isActive());
        m.put("store", p.getStore().getStoreName());
        return m;
    }

    static Map<String, Object> cartItem(CartItem c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.getId());
        m.put("quantity", c.getQuantity());
        m.put("lineTotal", c.getLineTotal());
        m.put("purchasable", c.getProduct().isPurchasable());
        m.put("product", product(c.getProduct()));
        return m;
    }

    static Map<String, Object> category(Category c, long productCount) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.getId());
        m.put("name", c.getName());
        m.put("description", c.getDescription());
        m.put("icon", c.getIcon());
        m.put("active", c.isActive());
        m.put("productCount", productCount);
        return m;
    }

    static Map<String, Object> address(Address a) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", a.getId());
        m.put("title", a.getTitle());
        m.put("city", a.getCity());
        m.put("district", a.getDistrict());
        m.put("fullAddress", a.getFullAddress());
        m.put("isDefault", a.isDefaultAddress());
        return m;
    }

    static Map<String, Object> coupon(Coupon c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.getId());
        m.put("code", c.getCode());
        m.put("discountType", c.getDiscountType().name());
        m.put("discountValue", c.getDiscountValue());
        m.put("minOrderAmount", c.getMinOrderAmount());
        m.put("expiryDate", c.getExpiryDate());
        m.put("active", c.isActive());
        m.put("expired", c.isExpired());
        m.put("label", c.getLabel());
        return m;
    }
}
