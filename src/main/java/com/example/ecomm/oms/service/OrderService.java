package com.example.ecomm.oms.service;

import com.example.ecomm.oms.dto.OrderRequestDTO;
import com.example.ecomm.oms.models.Order;
import com.example.ecomm.oms.models.OrderStatus;

import java.util.List;

public interface OrderService {
    
    Order placeOrder(OrderRequestDTO request);
    
    Order getOrderById(Long id);
    
    List<Order> getAllOrders(OrderStatus status);
    
    Order updateOrderStatus(Long id, OrderStatus newStatus, String changedBy);
    
    Order cancelOrder(Long id);
}
