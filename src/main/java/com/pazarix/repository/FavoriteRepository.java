package com.pazarix.repository;

import com.pazarix.entity.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    Optional<Favorite> findByUserIdAndProductId(Long userId, Long productId);

    List<Favorite> findByUserIdOrderByIdDesc(Long userId);

    @Query("select f.product.id from Favorite f where f.user.id = :userId")
    Set<Long> findProductIdsByUserId(@Param("userId") Long userId);
}
