package com.pazarix.controller;

import java.util.stream.Collectors;
import com.pazarix.dto.ProductForm;
import com.pazarix.entity.OrderStatus;
import com.pazarix.entity.Store;
import com.pazarix.repository.OrderItemRepository;
import com.pazarix.repository.ProductRepository;
import com.pazarix.security.AppUserDetails;
import com.pazarix.service.*;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** SATICI (Üretici) paneli */
@Controller
@RequestMapping("/seller")
@PreAuthorize("hasRole('SELLER')")
public class SellerController {
    private final ProductService productService;
    private final CategoryService categoryService;
    private final StoreService storeService;
    private final ReviewService reviewService;
    private final ProductRepository productRepo;
    private final OrderItemRepository orderItemRepo;
    private final ReturnService returnService;

    public SellerController(ProductService productService, CategoryService categoryService, StoreService storeService,
                            ReviewService reviewService, ProductRepository productRepo, OrderItemRepository orderItemRepo,
                            ReturnService returnService) {
        this.returnService = returnService;
        this.productService = productService;
        this.categoryService = categoryService;
        this.storeService = storeService;
        this.reviewService = reviewService;
        this.productRepo = productRepo;
        this.orderItemRepo = orderItemRepo;
    }

    @ModelAttribute("store")
    public Store store(@AuthenticationPrincipal AppUserDetails me) {
        return storeService.ofSeller(me.getId());
    }

    @GetMapping
    public String dashboard(@ModelAttribute("store") Store store, Model model) {
        Long sid = store.getId();
        model.addAttribute("productCount", productRepo.countByStoreId(sid));
        model.addAttribute("orderCount", orderItemRepo.countOrdersByStore(sid));
        model.addAttribute("pendingItems", orderItemRepo.countPendingByStore(sid));
        model.addAttribute("totalSales", orderItemRepo.totalSalesByStore(sid));
        model.addAttribute("recentSales", orderItemRepo.findSalesByStore(sid).stream().limit(5).collect(Collectors.toList()));
        model.addAttribute("lowStock", productService.storeProducts(sid).stream().filter(p -> p.getStock() < 5).collect(Collectors.toList()));
        model.addAttribute("pendingReturns", returnService.pendingForStore(sid));
        return "seller/dashboard";
    }

    @GetMapping("/store")
    public String storeProfile() {
        return "seller/store";
    }

    @PostMapping("/store")
    public String saveStore(@RequestParam String storeName, @RequestParam(required = false) String description,
                            @AuthenticationPrincipal AppUserDetails me, RedirectAttributes ra) {
        try {
            storeService.updateProfile(me.getId(), storeName, description);
            ra.addFlashAttribute("success", "Mağaza profiliniz güncellendi");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/seller/store";
    }

    @GetMapping("/products")
    public String products() {
        return "seller/products";
    }

    @GetMapping("/products/new")
    public String newProduct(Model model) {
        model.addAttribute("form", new ProductForm());
        model.addAttribute("categories", categoryService.active());
        return "seller/product-form";
    }

    @GetMapping("/products/{id}/edit")
    public String edit(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails me, Model model) {
        ProductForm form = ProductForm.from(productService.getOwned(id, me.getId()));
        model.addAttribute("form", form);
        model.addAttribute("categories", categoryService.forProductForm(form.getCategoryId()));
        return "seller/product-form";
    }

    @PostMapping("/products/save")
    public String save(@Valid @ModelAttribute("form") ProductForm form, BindingResult br,
                       @AuthenticationPrincipal AppUserDetails me, Model model, RedirectAttributes ra) {
        if (!br.hasErrors()) {
            try {
                productService.save(form, me.getId());
                ra.addFlashAttribute("success", "Ürün kaydedildi");
                return "redirect:/seller/products";
            } catch (BusinessException e) {
                br.reject("save", e.getMessage());
            }
        }
        model.addAttribute("categories", categoryService.forProductForm(form.getCategoryId()));
        return "seller/product-form";
    }

    @GetMapping("/orders")
    public String orders(@ModelAttribute("store") Store store, Model model) {
        model.addAttribute("sales", orderItemRepo.findSalesByStore(store.getId()));
        model.addAttribute("statuses", OrderStatus.values());
        return "seller/orders";
    }

    @GetMapping("/returns")
    public String returns(@ModelAttribute("store") Store store, Model model) {
        model.addAttribute("returns", returnService.forStore(store.getId()));
        return "seller/returns";
    }

    @GetMapping("/reviews")
    public String reviews(@ModelAttribute("store") Store store, Model model) {
        model.addAttribute("reviews", reviewService.forStore(store.getId()));
        return "seller/reviews";
    }
}
