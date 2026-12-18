package com.pazarix.repository;

import com.pazarix.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    List<Product> findByStoreIdOrderByIdDesc(Long storeId);

    long countByStoreId(Long storeId);

    long countByCategoryId(Long categoryId);

    long countByActiveFalse();

    List<Product> findAllByOrderByIdDesc();
}
