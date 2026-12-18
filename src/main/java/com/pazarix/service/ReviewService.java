package com.pazarix.service;

import com.pazarix.entity.Product;
import com.pazarix.entity.Review;
import com.pazarix.repository.ProductRepository;
import com.pazarix.repository.ReviewRepository;
import com.pazarix.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ReviewService {
    private final ReviewRepository reviews;
    private final ProductRepository products;
    private final UserRepository users;

    public ReviewService(ReviewRepository reviews, ProductRepository products, UserRepository users) {
        this.reviews = reviews;
        this.products = products;
        this.users = users;
    }

    public List<Review> forProduct(Long productId) {
        return reviews.findByProductIdOrderByIdDesc(productId);
    }

    public List<Review> forStore(Long storeId) {
        return reviews.findByProduct_Store_IdOrderByIdDesc(storeId);
    }

    public List<Review> all() {
        return reviews.findAllByOrderByIdDesc();
    }

    public boolean hasReviewed(Long productId, Long userId) {
        return userId != null && reviews.existsByProductIdAndUserId(productId, userId);
    }

    /** Yorum ekler (her müşteri bir ürüne bir kez yorum yapabilir). */
    @Transactional
    public Review add(Long userId, Long productId, int rating, String comment) {
        if (rating < 1 || rating > 5) throw new BusinessException("Lütfen 1-5 arası yıldız seçiniz");
        if (comment != null && comment.length() > 1000) throw new BusinessException("Yorum en fazla 1000 karakter olabilir");
        Product p = products.findById(productId)
                .filter(Product::isPurchasable)
                .orElseThrow(() -> new BusinessException("Ürün bulunamadı"));
        if (reviews.existsByProductIdAndUserId(productId, userId)) {
            throw new BusinessException("Bu ürünü zaten değerlendirdiniz");
        }
        Review r = new Review();
        r.setProduct(p);
        r.setUser(users.findById(userId).orElseThrow(() -> new BusinessException("Kullanıcı bulunamadı")));
        r.setRating(rating);
        r.setComment(comment == null || comment.trim().isEmpty() ? null : comment.trim());
        reviews.save(r);
        return r;
    }

    /** Admin moderasyonu */
    @Transactional
    public void delete(Long reviewId) {
        reviews.delete(reviews.findById(reviewId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
    }
}
