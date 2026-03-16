package com.example.ecomm.oms.service;

import com.example.ecomm.oms.dto.OrderItemRequestDTO;
import com.example.ecomm.oms.dto.OrderRequestDTO;
import com.example.ecomm.oms.models.*;
import com.example.ecomm.oms.exception.InvalidStateTransitionException;
import com.example.ecomm.oms.exception.OutOfStockException;
import com.example.ecomm.oms.exception.ResourceNotFoundException;
import com.example.ecomm.oms.repository.CustomerRepository;
import com.example.ecomm.oms.repository.OrderAuditLogRepository;
import com.example.ecomm.oms.repository.OrderRepository;
import com.example.ecomm.oms.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private OrderAuditLogRepository auditLogRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Customer customer;
    private Product product;
    private Order order;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setId(1L);

        product = new Product();
        product.setId(2L);
        product.setStockQuantity(10);
        product.setPrice(new BigDecimal("100.00"));

        order = new Order(customer);
        order.setId(3L);
        order.setStatus(OrderStatus.PENDING);
    }

    @Test
    void placeOrder_Success() {
        OrderRequestDTO request = new OrderRequestDTO();
        request.setCustomerId(1L);
        OrderItemRequestDTO itemReq = new OrderItemRequestDTO();
        itemReq.setProductId(2L);
        itemReq.setQuantity(2);
        request.setItems(List.of(itemReq));

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepository.findById(2L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);

        Order result = orderService.placeOrder(request);

        assertNotNull(result);
        assertEquals(1, result.getItems().size());
        assertEquals(new BigDecimal("200.00"), result.getTotalAmount());
        assertEquals(8, product.getStockQuantity());
        verify(orderRepository).save(any(Order.class));
        verify(auditLogRepository).save(any(OrderAuditLog.class));
    }

    @Test
    void placeOrder_OutOfStock() {
        OrderRequestDTO request = new OrderRequestDTO();
        request.setCustomerId(1L);
        OrderItemRequestDTO itemReq = new OrderItemRequestDTO();
        itemReq.setProductId(2L);
        itemReq.setQuantity(15);
        request.setItems(List.of(itemReq));

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepository.findById(2L)).thenReturn(Optional.of(product));

        assertThrows(OutOfStockException.class, () -> orderService.placeOrder(request));
    }

    @Test
    void updateOrderStatus_Success() {
        when(orderRepository.findById(3L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);

        Order result = orderService.updateOrderStatus(3L, OrderStatus.PROCESSING, "TEST");

        assertEquals(OrderStatus.PROCESSING, result.getStatus());
        verify(auditLogRepository).save(any(OrderAuditLog.class));
    }

    @Test
    void updateOrderStatus_InvalidTransition() {
        order.setStatus(OrderStatus.SHIPPED);
        when(orderRepository.findById(3L)).thenReturn(Optional.of(order));

        assertThrows(InvalidStateTransitionException.class, 
            () -> orderService.updateOrderStatus(3L, OrderStatus.PENDING, "TEST"));
    }

    @Test
    void cancelOrder_Success() {
        OrderItem item = new OrderItem(product, 2, new BigDecimal("100.00"));
        order.addItem(item);

        when(orderRepository.findById(3L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);

        Order result = orderService.cancelOrder(3L);

        assertEquals(OrderStatus.CANCELLED, result.getStatus());
        assertEquals(12, product.getStockQuantity()); // 10 original + 2 returned
        verify(auditLogRepository).save(any(OrderAuditLog.class));
    }

    @Test
    void cancelOrder_InvalidState() {
        order.setStatus(OrderStatus.PROCESSING);
        when(orderRepository.findById(3L)).thenReturn(Optional.of(order));

        assertThrows(InvalidStateTransitionException.class, () -> orderService.cancelOrder(3L));
    }

    @Test
    void getOrderById_NotFound() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> orderService.getOrderById(99L));
    }
    
    @Test
    void getAllOrders_Success() {
        when(orderRepository.findByStatus(OrderStatus.PENDING)).thenReturn(List.of(order));
        List<Order> results = orderService.getAllOrders(OrderStatus.PENDING);
        assertEquals(1, results.size());
        
        when(orderRepository.findAll()).thenReturn(List.of(order));
        List<Order> allResults = orderService.getAllOrders(null);
        assertEquals(1, allResults.size());
    }
}
