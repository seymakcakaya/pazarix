package com.pazarix.controller;

import com.pazarix.entity.Order;
import com.pazarix.security.AppUserDetails;
import com.pazarix.service.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerController {
    private final CartService cartService;
    private final OrderService orderService;
    private final FavoriteService favoriteService;
    private final ProductService productService;
    private final AddressService addressService;
    private final ReturnService returnService;

    public CustomerController(CartService cartService, OrderService orderService, FavoriteService favoriteService,
                              ProductService productService, AddressService addressService,
                              ReturnService returnService) {
        this.returnService = returnService;
        this.cartService = cartService;
        this.orderService = orderService;
        this.favoriteService = favoriteService;
        this.productService = productService;
        this.addressService = addressService;
    }

    @GetMapping("/cart")
    public String cart() {
        return "customer/cart";
    }

    @GetMapping("/checkout")
    public String checkout(@AuthenticationPrincipal AppUserDetails me, Model model, RedirectAttributes ra) {
        if (cartService.count(me.getId()) == 0) {
            ra.addFlashAttribute("error", "Sepetiniz boş");
            return "redirect:/cart";
        }
        model.addAttribute("items", cartService.items(me.getId()));
        model.addAttribute("addresses", addressService.list(me.getId()));
        model.addAttribute("quote", orderService.quote(me.getId(), null, false));
        return "customer/checkout";
    }

    @PostMapping("/checkout")
    public String placeOrder(@RequestParam(required = false) Long addressId,
                             @RequestParam(required = false) String couponCode,
                             @AuthenticationPrincipal AppUserDetails me, RedirectAttributes ra) {
        try {
            Order o = orderService.checkout(me.getId(), addressId, couponCode);
            ra.addFlashAttribute("success", "Siparişiniz alındı! Sipariş no: " + o.getOrderNo());
            return "redirect:/orders/" + o.getId();
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/checkout";
        }
    }

    @GetMapping("/orders")
    public String orders(@AuthenticationPrincipal AppUserDetails me, Model model) {
        model.addAttribute("orders", orderService.customerOrders(me.getId()));
        return "customer/orders";
    }

    @GetMapping("/orders/{id}")
    public String orderDetail(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails me, Model model) {
        Order order = orderService.getForCustomer(id, me.getId());
        model.addAttribute("order", order);

        java.util.Map<Long, com.pazarix.entity.ReturnRequest> returns = new java.util.HashMap<>();
        returnService.forCustomer(me.getId()).forEach(r -> returns.put(r.getOrderItem().getId(), r));
        java.util.Set<Long> returnable = new java.util.HashSet<>();
        order.getItems().forEach(i -> { if (returnService.canRequest(i)) returnable.add(i.getId()); });
        model.addAttribute("returns", returns);
        model.addAttribute("returnable", returnable);
        model.addAttribute("returnDays", ReturnService.RETURN_DAYS);
        return "customer/order-detail";
    }



    @GetMapping("/favorites")
    public String favorites(@AuthenticationPrincipal AppUserDetails me, Model model) {
        model.addAttribute("favorites", favoriteService.list(me.getId()));
        model.addAttribute("ratings", productService.ratingSummary());
        model.addAttribute("favIds", favoriteService.productIds(me.getId()));
        return "customer/favorites";
    }


    @GetMapping("/addresses")
    public String addresses() {
        return "customer/addresses";
    }
}
