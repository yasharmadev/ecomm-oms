package com.example.ecomm.oms.service;

import com.example.ecomm.oms.dto.OrderItemRequestDTO;
import com.example.ecomm.oms.dto.OrderRequestDTO;
import com.example.ecomm.oms.models.*;
import com.example.ecomm.oms.exception.InvalidStateTransitionException;
import com.example.ecomm.oms.exception.OutOfStockException;
import com.example.ecomm.oms.exception.ResourceNotFoundException;
import com.example.ecomm.oms.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final OrderAuditLogRepository auditLogRepository;

    // Define valid state transitions
    private static final Map<OrderStatus, Set<OrderStatus>> VALID_TRANSITIONS = Map.of(
            OrderStatus.PENDING, Set.of(OrderStatus.PROCESSING, OrderStatus.CANCELLED),
            OrderStatus.PROCESSING, Set.of(OrderStatus.SHIPPED),
            OrderStatus.SHIPPED, Set.of(OrderStatus.DELIVERED),
            OrderStatus.DELIVERED, Set.of(),
            OrderStatus.CANCELLED, Set.of()
    );

    public OrderServiceImpl(OrderRepository orderRepository,
                            CustomerRepository customerRepository,
                            ProductRepository productRepository,
                            OrderAuditLogRepository auditLogRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    @Transactional
    public Order placeOrder(OrderRequestDTO request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        Order order = new Order(customer);

        for (OrderItemRequestDTO itemDto : request.getItems()) {
            // Retrieve product, potentially we should use pessimistic locking here if highly concurrent
            // for simplicity we rely on optimistic locking or standard transaction isolation
            Product product = productRepository.findById(itemDto.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + itemDto.getProductId()));

            if (product.getStockQuantity() < itemDto.getQuantity()) {
                throw new OutOfStockException("Insufficient stock for product: " + product.getName());
            }

            // Decrement stock immediately (reservation at checkout)
            product.setStockQuantity(product.getStockQuantity() - itemDto.getQuantity());
            productRepository.save(product);

            // Capture PriceAtPurchase guarantees financial integrity
            OrderItem orderItem = new OrderItem(product, itemDto.getQuantity(), product.getPrice());
            order.addItem(orderItem);
        }

        // recalculateTotal is handled automatically inside addItem, but explicitly enforced by constraints 
        // Order status is PENDING by default
        Order savedOrder = orderRepository.save(order);

        // Audit Log for initialization
        OrderAuditLog auditLog = new OrderAuditLog(
                savedOrder.getId(),
                null, // No previous status
                OrderStatus.PENDING,
                "SYSTEM_USER" // Or extract from SecurityContext if auth is present
        );
        auditLogRepository.save(auditLog);

        return savedOrder;
    }

    @Override
    @Transactional(readOnly = true)
    public Order getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        
        // Eagerly fetch audit logs if they aren't directly associated in the entity to avoid lazily loading later 
        // in controllers if we returned a combined DTO. For this implementation we'll let the controller
        // fetch the audit log right alongside it, or we could return a specific DTO here. 
        // We will just return the Order here and the controller will fetch audits.
        return order;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> getAllOrders(OrderStatus status) {
        if (status != null) {
            return orderRepository.findByStatus(status);
        }
        return orderRepository.findAll();
    }

    @Override
    @Transactional
    public Order updateOrderStatus(Long id, OrderStatus newStatus, String changedBy) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        OrderStatus currentStatus = order.getStatus();

        if (!isValidTransition(currentStatus, newStatus)) {
            throw new InvalidStateTransitionException(
                    "Cannot transition order from " + currentStatus + " to " + newStatus);
        }

        order.setStatus(newStatus);
        Order savedOrder = orderRepository.save(order);

        OrderAuditLog auditLog = new OrderAuditLog(
                savedOrder.getId(),
                currentStatus,
                newStatus,
                changedBy
        );
        auditLogRepository.save(auditLog);

        return savedOrder;
    }

    @Override
    @Transactional
    public Order cancelOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        // Strict Cancellation Lock rule
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new InvalidStateTransitionException("Cannot cancel order that is past PENDING state");
        }
        
        // Increment stock back
        for(OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
            productRepository.save(product);
        }

        return updateOrderStatus(id, OrderStatus.CANCELLED, "SYSTEM_USER");
    }

    private boolean isValidTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        return VALID_TRANSITIONS.getOrDefault(currentStatus, Set.of()).contains(newStatus);
    }
}
