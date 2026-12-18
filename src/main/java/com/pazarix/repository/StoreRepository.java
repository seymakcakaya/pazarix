package com.pazarix.repository;

import com.pazarix.entity.Store;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StoreRepository extends JpaRepository<Store, Long> {
    Optional<Store> findBySellerId(Long sellerId);

    boolean existsByStoreNameIgnoreCase(String name);

    boolean existsByStoreNameIgnoreCaseAndIdNot(String name, Long id);

    List<Store> findAllByOrderByApprovedAscIdDesc();

    long countByApprovedFalse();
}
