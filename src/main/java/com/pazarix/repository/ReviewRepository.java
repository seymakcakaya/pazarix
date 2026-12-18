package com.pazarix.repository;

import com.pazarix.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByProductIdOrderByIdDesc(Long productId);

    List<Review> findByProduct_Store_IdOrderByIdDesc(Long storeId);

    List<Review> findAllByOrderByIdDesc();

    List<Review> findByUserIdOrderByIdDesc(Long userId);

    boolean existsByProductIdAndUserId(Long productId, Long userId);

    /** [productId, ortalama puan, yorum sayısı] */
    @Query("select r.product.id, avg(r.rating), count(r) from Review r group by r.product.id")
    List<Object[]> ratingSummary();
}
