package com.pazarix.api;

import com.pazarix.dto.Tracking;
import com.pazarix.entity.Product;
import com.pazarix.service.ProductService;
import com.pazarix.service.TrackingService;
import com.pazarix.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/public")
public class PublicApiController {
    private final ProductService productService;
    private final UserService userService;
    private final TrackingService trackingService;

    public PublicApiController(ProductService productService, UserService userService,
                               TrackingService trackingService) {
        this.productService = productService;
        this.userService = userService;
        this.trackingService = trackingService;
    }

    @GetMapping("/search")
    public List<Map<String, Object>> search(@RequestParam String q) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Product p : productService.quickSearch(q)) {
            list.add(Json.product(p));
        }
        return list;
    }


    @GetMapping("/check-email")
    public Map<String, Object> checkEmail(@RequestParam String email) {
        Map<String, Object> m = new HashMap<>();
        m.put("available", !userService.emailExists(email));
        return m;
    }

    @GetMapping("/tracking")
    public ResponseEntity<Object> tracking(@RequestParam String no) {
        Tracking t = trackingService.lookup(no);
        if (t == null) {
            Map<String, Object> m = new HashMap<>();
            m.put("success", false);
            m.put("message", "Bu takip numarasına ait gönderi bulunamadı");
            return ResponseEntity.status(404).body(m);
        }
        return ResponseEntity.ok(t);
    }

    @GetMapping("/check-store")
    public Map<String, Object> checkStore(@RequestParam String name) {
        Map<String, Object> m = new HashMap<>();
        m.put("available", !userService.storeNameExists(name));
        return m;
    }
}
