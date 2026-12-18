package com.pazarix.repository;

import com.pazarix.entity.ReturnRequest;
import com.pazarix.entity.ReturnStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReturnRequestRepository extends JpaRepository<ReturnRequest, Long> {
    List<ReturnRequest> findByCustomerIdOrderByIdDesc(Long customerId);

    Optional<ReturnRequest> findByOrderItemId(Long orderItemId);

    @Query("select r from ReturnRequest r where r.orderItem.product.store.id = :storeId order by r.id desc")
    List<ReturnRequest> findByStore(@Param("storeId") Long storeId);

    @Query("select count(r) from ReturnRequest r where r.orderItem.product.store.id = :storeId and r.status = :status")
    long countByStoreAndStatus(@Param("storeId") Long storeId, @Param("status") ReturnStatus status);
}
