package com.example.ecomm.oms.job;

import com.example.ecomm.oms.models.Order;
import com.example.ecomm.oms.models.OrderStatus;
import com.example.ecomm.oms.repository.OrderRepository;
import com.example.ecomm.oms.service.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderStatusJobTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderService orderService;

    @InjectMocks
    private OrderStatusJob orderStatusJob;

    @Test
    void processPendingOrders_Success() {
        Order pendingOrder1 = new Order();
        pendingOrder1.setId(10L);

        Order pendingOrder2 = new Order();
        pendingOrder2.setId(20L);

        when(orderRepository.findByStatus(OrderStatus.PENDING)).thenReturn(List.of(pendingOrder1, pendingOrder2));

        orderStatusJob.processPendingOrders();

        verify(orderService).updateOrderStatus(eq(10L), eq(OrderStatus.PROCESSING), eq("SYSTEM_JOB"));
        verify(orderService).updateOrderStatus(eq(20L), eq(OrderStatus.PROCESSING), eq("SYSTEM_JOB"));
    }

    @Test
    void processPendingOrders_HandlesExceptionsGracefully() {
        Order pendingOrder1 = new Order();
        pendingOrder1.setId(10L);

        Order pendingOrder2 = new Order();
        pendingOrder2.setId(20L);

        when(orderRepository.findByStatus(OrderStatus.PENDING)).thenReturn(List.of(pendingOrder1, pendingOrder2));

        // Let the first one fail
        doThrow(new RuntimeException("Concurrency failure")).when(orderService)
                .updateOrderStatus(eq(10L), eq(OrderStatus.PROCESSING), eq("SYSTEM_JOB"));

        orderStatusJob.processPendingOrders();

        // The second one should still be processed, proving error isolation.
        verify(orderService).updateOrderStatus(eq(10L), eq(OrderStatus.PROCESSING), eq("SYSTEM_JOB"));
        verify(orderService).updateOrderStatus(eq(20L), eq(OrderStatus.PROCESSING), eq("SYSTEM_JOB"));
    }
}
