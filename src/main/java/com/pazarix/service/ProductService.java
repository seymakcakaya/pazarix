package com.pazarix.service;

import com.pazarix.dto.Rating;
import java.util.ArrayList;
import java.util.stream.Collectors;
import com.pazarix.dto.ProductForm;
import com.pazarix.entity.Category;
import com.pazarix.entity.Product;
import com.pazarix.entity.Store;
import com.pazarix.repository.CategoryRepository;
import com.pazarix.repository.OrderItemRepository;
import com.pazarix.repository.ProductRepository;
import com.pazarix.repository.ReviewRepository;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.*;

@Service
public class ProductService {

    private final ProductRepository products;
    private final CategoryRepository categories;
    private final ReviewRepository reviews;
    private final OrderItemRepository orderItems;
    private final StoreService storeService;

    public ProductService(ProductRepository products, CategoryRepository categories, ReviewRepository reviews,
                          OrderItemRepository orderItems, StoreService storeService) {
        this.products = products;
        this.categories = categories;
        this.reviews = reviews;
        this.orderItems = orderItems;
        this.storeService = storeService;
    }

    /** Vitrin kuralı: ürün aktif + mağaza onaylı + satıcı hesabı aktif */
    private static List<Predicate> visible(Root<Product> root, CriteriaBuilder cb) {
        List<Predicate> ps = new ArrayList<>();
        ps.add(cb.isTrue(root.get("active")));
        ps.add(cb.isTrue(root.get("store").get("approved")));
        ps.add(cb.isTrue(root.get("store").get("seller").get("active")));
        return ps;
    }

    public List<Product> searchPublic(Long categoryId, Long storeId, String q, BigDecimal min, BigDecimal max,
                                      boolean inStockOnly, String sort) {
        Specification<Product> spec = (root, query, cb) -> {
            List<Predicate> ps = visible(root, cb);
            if (categoryId != null) ps.add(cb.equal(root.get("category").get("id"), categoryId));
            if (storeId != null) ps.add(cb.equal(root.get("store").get("id"), storeId));
            if (q != null && !q.trim().isEmpty()) {
                String like = "%" + q.trim().toLowerCase(new Locale("tr")) + "%";
                ps.add(cb.or(cb.like(cb.lower(root.get("name")), like),
                             cb.like(cb.lower(root.get("description")), like),
                             cb.like(cb.lower(root.get("category").get("name")), like),
                             cb.like(cb.lower(root.get("store").get("storeName")), like)));
            }
            if (min != null) ps.add(cb.greaterThanOrEqualTo(root.get("price"), min));
            if (max != null) ps.add(cb.lessThanOrEqualTo(root.get("price"), max));
            if (inStockOnly) ps.add(cb.greaterThan(root.get("stock"), 0));
            return cb.and(ps.toArray(new Predicate[0]));
        };
        Sort s;
        if ("price_asc".equals(sort)) {
            s = Sort.by("price").ascending();
        } else if ("price_desc".equals(sort)) {
            s = Sort.by("price").descending();
        } else if ("name".equals(sort)) {
            s = Sort.by("name").ascending();
        } else {
            s = Sort.by("id").descending(); // en yeni
        }
        return products.findAll(spec, s);
    }

    /** Navbar canlı arama (AJAX) için ilk 6 sonuç */
    public List<Product> quickSearch(String q) {
        if (q == null || q.trim().length() < 2) return new ArrayList<>();
        return searchPublic(null, null, q, null, null, false, "name").stream().limit(6).collect(Collectors.toList());
    }

    public Map<Long, Rating> ratingSummary() {
        Map<Long, Rating> map = new HashMap<>();
        for (Object[] row : reviews.ratingSummary()) {
            map.put((Long) row[0], new Rating(((Number) row[1]).doubleValue(), ((Number) row[2]).longValue()));
        }
        return map;
    }

    /** Ürün detay: vitrinde olmayan ürünü sadece sahibi satıcı ve admin görebilir. */
    public Product getVisible(Long id, Long viewerId, boolean isAdmin) {
        Product p = products.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        boolean owner = viewerId != null && p.getStore().getSeller().getId().equals(viewerId);
        if (!p.isPurchasable() && !owner && !isAdmin) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return p;
    }

    // ------------------------- SATICI işlemleri -------------------------

    public List<Product> storeProducts(Long storeId) {
        return products.findByStoreIdOrderByIdDesc(storeId);
    }

    /** Sahiplik kontrolü: satıcı başka mağazanın ürününe erişemez (403). */
    public Product getOwned(Long productId, Long sellerId) {
        Product p = products.findById(productId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!p.getStore().getSeller().getId().equals(sellerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Bu ürün size ait değil");
        }
        return p;
    }

    @Transactional
    public Product save(ProductForm f, Long sellerId) {
        Product p;
        if (f.getId() == null) {
            Store store = storeService.ofSeller(sellerId);
            p = new Product();
            p.setStore(store);
            p.setActive(true);
        } else {
            p = getOwned(f.getId(), sellerId);
        }
        Category c = categories.findById(f.getCategoryId()).orElseThrow(() -> new BusinessException("Geçersiz kategori"));
        // Pasif kategoriye yeni ürün konamaz; ürün zaten o kategorideyse dokunulmaz
        boolean sameAsBefore = p.getCategory() != null && p.getCategory().getId().equals(c.getId());
        if (!c.isActive() && !sameAsBefore) throw new BusinessException("Bu kategori pasif, başka bir kategori seçin");
        p.setName(f.getName().trim());
        p.setDescription(f.getDescription());
        p.setPrice(f.getPrice());
        p.setStock(f.getStock());
        p.setCategory(c);
        p.setImageUrl(f.getImageUrl() == null || f.getImageUrl().trim().isEmpty() ? null : f.getImageUrl().trim());
        return products.save(p);
    }

    /**
     * Siparişlerde geçen ürün silinemez (order_items FK RESTRICT); bu durumda yayından kaldırılır.
     * @return true: silindi, false: pasife alındı
     */
    @Transactional
    public boolean deleteOwned(Long productId, Long sellerId) {
        Product p = getOwned(productId, sellerId);
        if (orderItems.existsByProductId(productId)) {
            p.setActive(false);
            return false;
        }
        products.delete(p);
        return true;
    }

    @Transactional
    public Product updateStock(Long productId, Long sellerId, int stock) {
        if (stock < 0 || stock > 100000) throw new BusinessException("Geçersiz stok değeri");
        Product p = getOwned(productId, sellerId);
        p.setStock(stock);
        return p;
    }

    @Transactional
    public Product toggleActiveBySeller(Long productId, Long sellerId) {
        Product p = getOwned(productId, sellerId);
        p.setActive(!p.isActive());
        return p;
    }

    // ------------------------- ADMIN (moderasyon) -------------------------

    public List<Product> all() {
        return products.findAllByOrderByIdDesc();
    }

    @Transactional
    public Product toggleActiveByAdmin(Long productId) {
        Product p = products.findById(productId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        p.setActive(!p.isActive());
        return p;
    }
}
