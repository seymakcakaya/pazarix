package com.pazarix.repository;

import com.pazarix.entity.Order;
import com.pazarix.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByCustomerIdOrderByIdDesc(Long customerId);

    List<Order> findAllByOrderByIdDesc();

    List<Order> findTop5ByOrderByIdDesc();

    List<Order> findByStatusOrderByIdDesc(OrderStatus status);

    long countByStatus(OrderStatus status);

    boolean existsByShippingAddressId(Long addressId);

    @Query("select coalesce(sum(o.finalAmount), 0) from Order o where o.status <> com.pazarix.entity.OrderStatus.CANCELLED")
    BigDecimal totalRevenue();
}
