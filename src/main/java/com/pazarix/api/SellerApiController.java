package com.pazarix.api;

import com.pazarix.entity.OrderItem;
import com.pazarix.entity.ReturnRequest;
import com.pazarix.entity.OrderStatus;
import com.pazarix.entity.Product;
import com.pazarix.security.AppUserDetails;
import com.pazarix.service.OrderService;
import com.pazarix.service.ProductService;
import com.pazarix.service.StoreService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/seller/api")
@PreAuthorize("hasRole('SELLER')")
public class SellerApiController {
    private final ProductService productService;
    private final StoreService storeService;
    private final OrderService orderService;
    private final com.pazarix.service.ReturnService returnService;

    public SellerApiController(ProductService productService, StoreService storeService, OrderService orderService,
                               com.pazarix.service.ReturnService returnService) {
        this.returnService = returnService;
        this.productService = productService;
        this.storeService = storeService;
        this.orderService = orderService;
    }


    @GetMapping("/products")
    public List<Map<String, Object>> list(@AuthenticationPrincipal AppUserDetails me) {
        Long storeId = storeService.ofSeller(me.getId()).getId();
        List<Map<String, Object>> list = new ArrayList<>();
        for (Product p : productService.storeProducts(storeId)) {
            list.add(Json.product(p));
        }
        return list;
    }

    public static class StockRequest {
        private Integer stock;

        public StockRequest() {}

        public StockRequest(Integer stock) {
            this.stock = stock;
        }

        public Integer getStock() { return stock; }
        public void setStock(Integer stock) { this.stock = stock; }
    }

    @PutMapping("/products/{id}/stock")
    public Map<String, Object> stock(@PathVariable Long id, @RequestBody StockRequest req,
                                     @AuthenticationPrincipal AppUserDetails me) {
        Product p = productService.updateStock(id, me.getId(), req.getStock() == null ? -1 : req.getStock());
        Map<String, Object> m = Json.ok("Stok güncellendi");
        m.put("product", Json.product(p));
        return m;
    }

    @PostMapping("/products/{id}/toggle")
    public Map<String, Object> toggle(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails me) {
        Product p = productService.toggleActiveBySeller(id, me.getId());
        Map<String, Object> m = Json.ok(p.isActive() ? "Ürün yayına alındı" : "Ürün yayından kaldırıldı");
        m.put("product", Json.product(p));
        return m;
    }

    @DeleteMapping("/products/{id}")
    public Map<String, Object> delete(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails me) {
        boolean deleted = productService.deleteOwned(id, me.getId());
        Map<String, Object> m = Json.ok(deleted ? "Ürün silindi"
                : "Ürün siparişlerde geçtiği için silinemedi, yayından kaldırıldı");
        m.put("deleted", deleted);
        return m;
    }


    public static class DecisionRequest {
        private Boolean approve;
        private String note;

        public DecisionRequest() {}

        public DecisionRequest(Boolean approve, String note) {
            this.approve = approve;
            this.note = note;
        }

        public Boolean getApprove() { return approve; }
        public void setApprove(Boolean approve) { this.approve = approve; }
        public String getNote() { return note; }
        public void setNote(String note) { this.note = note; }
    }

    @PutMapping("/returns/{id}")
    public Map<String, Object> decideReturn(@PathVariable Long id, @RequestBody DecisionRequest req,
                                            @AuthenticationPrincipal AppUserDetails me) {
        ReturnRequest r = returnService.decide(me.getId(), id, Boolean.TRUE.equals(req.getApprove()), req.getNote());
        Map<String, Object> m = Json.ok(r.getStatus().getLabel());
        m.put("statusLabel", r.getStatus().getLabel());
        m.put("statusColor", r.getStatus().getColor());
        return m;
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

    @PutMapping("/order-items/{id}/status")
    public Map<String, Object> itemStatus(@PathVariable Long id, @RequestBody StatusRequest req,
                                          @AuthenticationPrincipal AppUserDetails me) {
        OrderItem i = orderService.updateItemStatusBySeller(id, me.getId(), OrderStatus.valueOf(req.getStatus()));
        Map<String, Object> m = Json.ok("Kalem durumu: " + i.getStatus().getLabel());
        m.put("status", i.getStatus().name());
        m.put("statusLabel", i.getStatus().getLabel());
        m.put("statusColor", i.getStatus().getColor());
        m.put("orderStatusLabel", i.getOrder().getStatus().getLabel());
        return m;
    }
}
