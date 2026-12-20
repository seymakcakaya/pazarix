package com.pazarix.controller;

import com.pazarix.entity.Category;
import com.pazarix.security.AppUserDetails;
import com.pazarix.service.CartService;
import com.pazarix.service.CategoryService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;


@ControllerAdvice(basePackages = "com.pazarix.controller")
public class GlobalModelAdvice {
    private final CategoryService categoryService;
    private final CartService cartService;

    public GlobalModelAdvice(CategoryService categoryService, CartService cartService) {
        this.categoryService = categoryService;
        this.cartService = cartService;
    }

    @ModelAttribute("navCategories")
    public List<Category> navCategories() {
        return categoryService.active();
    }

    @ModelAttribute("cartCount")
    public long cartCount(@AuthenticationPrincipal AppUserDetails me) {
        return me != null && me.isCustomer() ? cartService.count(me.getId()) : 0;
    }
}
