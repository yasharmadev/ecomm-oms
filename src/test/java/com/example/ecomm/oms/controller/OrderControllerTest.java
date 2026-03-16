package com.example.ecomm.oms.controller;

import com.example.ecomm.oms.dto.OrderItemRequestDTO;
import com.example.ecomm.oms.dto.OrderRequestDTO;
import com.example.ecomm.oms.dto.OrderStatusUpdateDTO;
import com.example.ecomm.oms.models.Order;
import com.example.ecomm.oms.models.OrderStatus;
import com.example.ecomm.oms.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void placeOrder() throws Exception {
        OrderRequestDTO request = new OrderRequestDTO();
        request.setCustomerId(1L);
        OrderItemRequestDTO item = new OrderItemRequestDTO();
        item.setProductId(1L);
        item.setQuantity(2);
        request.setItems(List.of(item));

        Order order = new Order();
        order.setId(10L);
        order.setStatus(OrderStatus.PENDING);

        when(orderService.placeOrder(any())).thenReturn(order);

        mockMvc.perform(post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10L))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void getOrderById() throws Exception {
        Order order = new Order();
        order.setId(10L);
        
        when(orderService.getOrderById(10L)).thenReturn(order);

        mockMvc.perform(get("/orders/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10L));
    }

    @Test
    void updateOrderStatus() throws Exception {
        OrderStatusUpdateDTO dto = new OrderStatusUpdateDTO();
        dto.setStatus(OrderStatus.PROCESSING);

        Order order = new Order();
        order.setId(10L);
        order.setStatus(OrderStatus.PROCESSING);

        when(orderService.updateOrderStatus(eq(10L), eq(OrderStatus.PROCESSING), any()))
                .thenReturn(order);

        mockMvc.perform(patch("/orders/10/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PROCESSING"));
    }

    @Test
    void getAllOrders() throws Exception {
        Order order = new Order();
        order.setId(10L);

        when(orderService.getAllOrders(null)).thenReturn(List.of(order));

        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1));
    }

    @Test
    void cancelOrder() throws Exception {
        Order order = new Order();
        order.setId(10L);
        order.setStatus(OrderStatus.CANCELLED);

        when(orderService.cancelOrder(10L)).thenReturn(order);

        mockMvc.perform(delete("/orders/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }
}
