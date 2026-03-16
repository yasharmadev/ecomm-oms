package com.example.ecomm.oms.repository;

import com.example.ecomm.oms.models.Order;
import com.example.ecomm.oms.models.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByStatus(OrderStatus status);
    
    // Custom query method useful for background processing to prevent pulling everything
    List<Order> findByStatusAndUpdatedAtBefore(OrderStatus status, LocalDateTime time);
}
