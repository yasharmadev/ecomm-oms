package com.example.ecomm.oms.job;

import com.example.ecomm.oms.models.Order;
import com.example.ecomm.oms.models.OrderStatus;
import com.example.ecomm.oms.repository.OrderRepository;
import com.example.ecomm.oms.service.OrderService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class OrderStatusJob {

    private static final Logger logger = LoggerFactory.getLogger(OrderStatusJob.class);

    private final OrderRepository orderRepository;
    private final OrderService orderService;

    public OrderStatusJob(OrderRepository orderRepository, OrderService orderService) {
        this.orderRepository = orderRepository;
        this.orderService = orderService;
    }

    /**
     * Runs every 5 minutes (300,000 milliseconds).
     * Moves all eligible PENDING orders to PROCESSING.
     */
    @Scheduled(fixedRate = 300000)
    public void processPendingOrders() {
        logger.info("Starting background job to process PENDING orders at {}", LocalDateTime.now());

        // Find all pending orders
        List<Order> pendingOrders = orderRepository.findByStatus(OrderStatus.PENDING);

        for (Order order : pendingOrders) {
            try {
                // The @Transactional in orderService ensures that each order update is atomic.
                // Optimistic locking (@Version on Order) guarantees idempotency if multiple nodes run
                // this job simultaneously or if a user concurrently alters the order.
                orderService.updateOrderStatus(order.getId(), OrderStatus.PROCESSING, "SYSTEM_JOB");
                logger.info("Successfully moved Order ID {} to PROCESSING", order.getId());
            } catch (Exception e) {
                // If there's an out-of-stock or state mismatch or concurrency fail on one order
                // The overall job continues to process the rest.
                logger.error("Failed to process Order ID {}: {}", order.getId(), e.getMessage());
            }
        }

        logger.info("Finished processing PENDING orders.");
    }
}
