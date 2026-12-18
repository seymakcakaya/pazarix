package com.pazarix.controller;

import com.pazarix.entity.Store;
import java.util.List;
import com.pazarix.entity.OrderStatus;
import com.pazarix.entity.Role;
import com.pazarix.repository.OrderRepository;
import com.pazarix.repository.ProductRepository;
import com.pazarix.repository.RoleRepository;
import com.pazarix.repository.StoreRepository;
import com.pazarix.repository.UserRepository;
import com.pazarix.service.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.LinkedHashMap;
import java.util.Map;


@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final UserService userService;
    private final StoreService storeService;
    private final ProductService productService;
    private final OrderService orderService;
    private final ReviewService reviewService;
    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final StoreRepository storeRepo;
    private final ProductRepository productRepo;
    private final OrderRepository orderRepo;

    public AdminController(UserService userService, StoreService storeService, ProductService productService,
                           OrderService orderService, ReviewService reviewService,
                           UserRepository userRepo, RoleRepository roleRepo, StoreRepository storeRepo,
                           ProductRepository productRepo, OrderRepository orderRepo) {
        this.userService = userService;
        this.storeService = storeService;
        this.productService = productService;
        this.orderService = orderService;
        this.reviewService = reviewService;
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.storeRepo = storeRepo;
        this.productRepo = productRepo;
        this.orderRepo = orderRepo;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("customerCount", userRepo.countByRole_Name(Role.CUSTOMER));
        model.addAttribute("sellerCount", userRepo.countByRole_Name(Role.SELLER));
        model.addAttribute("pendingStores", storeRepo.countByApprovedFalse());
        model.addAttribute("productCount", productRepo.count());
        model.addAttribute("passiveProducts", productRepo.countByActiveFalse());
        model.addAttribute("orderCount", orderRepo.count());
        model.addAttribute("revenue", orderRepo.totalRevenue());
        Map<OrderStatus, Long> byStatus = new LinkedHashMap<>();
        for (OrderStatus s : OrderStatus.values()) byStatus.put(s, orderRepo.countByStatus(s));
        model.addAttribute("ordersByStatus", byStatus);
        model.addAttribute("recentOrders", orderRepo.findTop5ByOrderByIdDesc());
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String users(@RequestParam(required = false) String role, Model model) {
        model.addAttribute("users", userService.list(role));
        model.addAttribute("roles", roleRepo.findAll());
        model.addAttribute("selectedRole", role);
        return "admin/users";
    }

    @GetMapping("/stores")
    public String stores(Model model) {
        List<Store> list = storeService.all();
        Map<Long, Long> counts = new LinkedHashMap<>();
        list.forEach(s -> counts.put(s.getId(), productRepo.countByStoreId(s.getId())));
        model.addAttribute("stores", list);
        model.addAttribute("counts", counts);
        return "admin/stores";
    }

    @GetMapping("/categories")
    public String categories() {
        return "admin/categories";
    }


    @GetMapping("/coupons")
    public String coupons() {
        return "admin/coupons";
    }

    @GetMapping("/products")
    public String products(Model model) {
        model.addAttribute("products", productService.all());
        return "admin/products";
    }

    @GetMapping("/reviews")
    public String reviews(Model model) {
        model.addAttribute("reviews", reviewService.all());
        return "admin/reviews";
    }

    @GetMapping("/orders")
    public String orders(@RequestParam(required = false) OrderStatus status, Model model) {
        model.addAttribute("orders", orderService.listForAdmin(status));
        model.addAttribute("statuses", OrderStatus.values());
        model.addAttribute("selectedStatus", status);
        return "admin/orders";
    }
}
