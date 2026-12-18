package com.pazarix.controller;

import com.pazarix.dto.Rating;
import java.util.Map;
import java.util.stream.Collectors;
import com.pazarix.entity.Product;
import com.pazarix.entity.Store;
import com.pazarix.security.AppUserDetails;
import com.pazarix.service.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;


@Controller
public class HomeController {
    private final ProductService productService;
    private final CategoryService categoryService;
    private final FavoriteService favoriteService;
    private final ReviewService reviewService;
    private final StoreService storeService;

    public HomeController(ProductService productService, CategoryService categoryService,
                          FavoriteService favoriteService, ReviewService reviewService, StoreService storeService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.favoriteService = favoriteService;
        this.reviewService = reviewService;
        this.storeService = storeService;
    }

    @GetMapping("/")
    public String home(@RequestParam(required = false) Long category,
                       @RequestParam(required = false) String q,
                       @RequestParam(required = false) BigDecimal min,
                       @RequestParam(required = false) BigDecimal max,
                       @RequestParam(defaultValue = "false") boolean inStock,
                       @RequestParam(defaultValue = "newest") String sort,
                       @AuthenticationPrincipal AppUserDetails me, Model model) {
        fillGrid(model, me, productService.searchPublic(category, null, q, min, max, inStock, sort));
        model.addAttribute("selectedCategory", category);
        model.addAttribute("q", q);
        model.addAttribute("min", min);
        model.addAttribute("max", max);
        model.addAttribute("inStock", inStock);
        model.addAttribute("sort", sort);
        return "index";
    }


    @GetMapping("/products/fragment")
    public String productsFragment(@RequestParam(required = false) Long category,
                                   @RequestParam(required = false) Long store,
                                   @RequestParam(required = false) String q,
                                   @RequestParam(required = false) BigDecimal min,
                                   @RequestParam(required = false) BigDecimal max,
                                   @RequestParam(defaultValue = "false") boolean inStock,
                                   @RequestParam(defaultValue = "newest") String sort,
                                   @AuthenticationPrincipal AppUserDetails me, Model model) {
        fillGrid(model, me, productService.searchPublic(category, store, q, min, max, inStock, sort));
        return "fragments/product-grid :: grid";
    }

    @GetMapping("/product/{id}")
    public String detail(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails me, Model model) {
        Long myId = me == null ? null : me.getId();
        Product p = productService.getVisible(id, myId, me != null && me.isAdmin());
        Map<Long, Rating> ratings = productService.ratingSummary();
        model.addAttribute("product", p);
        model.addAttribute("reviews", reviewService.forProduct(id));
        model.addAttribute("rating", ratings.get(id));
        model.addAttribute("favIds", favoriteService.productIds(myId));
        model.addAttribute("alreadyReviewed", reviewService.hasReviewed(id, myId));
        return "product-detail";
    }


    @GetMapping("/tracking")
    public String tracking(@RequestParam(required = false) String no, Model model) {
        model.addAttribute("no", no);
        return "tracking";
    }

    @GetMapping("/store/{id}")
    public String store(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails me, Model model) {
        Store s = storeService.get(id);
        boolean owner = me != null && s.getSeller().getId().equals(me.getId());
        if (!s.isOpen() && !owner && (me == null || !me.isAdmin())) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        model.addAttribute("store", s);
        model.addAttribute("storeReviews", reviewService.forStore(id).stream().limit(5).collect(Collectors.toList()));
        fillGrid(model, me, productService.searchPublic(null, id, null, null, null, false, "newest"));
        return "store";
    }

    private void fillGrid(Model model, AppUserDetails me, List<Product> list) {
        model.addAttribute("products", list);
        model.addAttribute("ratings", productService.ratingSummary());
        model.addAttribute("favIds", favoriteService.productIds(me == null ? null : me.getId()));
    }
}
