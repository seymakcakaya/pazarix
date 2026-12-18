package com.pazarix.repository;

import com.pazarix.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    @Query("select i from OrderItem i join fetch i.order o where i.product.store.id = :storeId order by o.id desc, i.id asc")
    List<OrderItem> findSalesByStore(@Param("storeId") Long storeId);

    @Query("select coalesce(sum(i.unitPrice * i.quantity), 0) from OrderItem i " +
           "where i.product.store.id = :storeId and i.status <> com.pazarix.entity.OrderStatus.CANCELLED")
    BigDecimal totalSalesByStore(@Param("storeId") Long storeId);

    @Query("select count(distinct i.order.id) from OrderItem i where i.product.store.id = :storeId")
    long countOrdersByStore(@Param("storeId") Long storeId);

    @Query("select count(i) from OrderItem i where i.product.store.id = :storeId " +
           "and i.status = com.pazarix.entity.OrderStatus.PREPARING")
    long countPendingByStore(@Param("storeId") Long storeId);

    boolean existsByProductId(Long productId);
}
