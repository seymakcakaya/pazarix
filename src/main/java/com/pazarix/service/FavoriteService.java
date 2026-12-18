package com.pazarix.service;

import java.util.HashSet;
import com.pazarix.entity.Favorite;
import com.pazarix.repository.FavoriteRepository;
import com.pazarix.repository.ProductRepository;
import com.pazarix.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class FavoriteService {
    private final FavoriteRepository favorites;
    private final ProductRepository products;
    private final UserRepository users;

    public FavoriteService(FavoriteRepository favorites, ProductRepository products, UserRepository users) {
        this.favorites = favorites;
        this.products = products;
        this.users = users;
    }

    public List<Favorite> list(Long userId) {
        return favorites.findByUserIdOrderByIdDesc(userId);
    }

    public Set<Long> productIds(Long userId) {
        return userId == null ? new HashSet<>() : favorites.findProductIdsByUserId(userId);
    }

    /** Favorideyse çıkarır, değilse ekler. Dönüş: işlem sonrası favoride mi? */
    @Transactional
    public boolean toggle(Long userId, Long productId) {
        Optional<Favorite> existing = favorites.findByUserIdAndProductId(userId, productId);
        if (existing.isPresent()) {
            favorites.delete(existing.get());
            return false;
        }
        Favorite f = new Favorite();
        f.setUser(users.getReferenceById(userId));
        f.setProduct(products.findById(productId).orElseThrow(() -> new BusinessException("Ürün bulunamadı")));
        favorites.save(f);
        return true;
    }
}
