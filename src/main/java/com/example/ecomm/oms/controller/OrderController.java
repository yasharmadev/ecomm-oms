package com.example.ecomm.oms.controller;

import com.example.ecomm.oms.dto.OrderRequestDTO;
import com.example.ecomm.oms.dto.OrderStatusUpdateDTO;
import com.example.ecomm.oms.models.Order;
import com.example.ecomm.oms.models.OrderStatus;
import com.example.ecomm.oms.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@Tag(name = "Orders API", description = "Endpoints for managing e-commerce orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @Operation(summary = "Place a new order", description = "Creates a new order with items, tracking stock strictly.")
    public ResponseEntity<Order> placeOrder(@Valid @RequestBody OrderRequestDTO request) {
        Order newOrder = orderService.placeOrder(request);
        return new ResponseEntity<>(newOrder, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order details", description = "Fetches the full details of an order by ID.")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        Order order = orderService.getOrderById(id);
        return ResponseEntity.ok(order);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update order status", description = "Transitions an order to a new state if strictly valid.")
    public ResponseEntity<Order> updateOrderStatus(@PathVariable Long id, 
                                                   @Valid @RequestBody OrderStatusUpdateDTO request) {
        Order updatedOrder = orderService.updateOrderStatus(id, request.getStatus(), "INTERNAL_API_USER");
        return ResponseEntity.ok(updatedOrder);
    }

    @GetMapping
    @Operation(summary = "List orders", description = "Retrieves all orders, optionally filtered by status.")
    public ResponseEntity<List<Order>> getAllOrders(@RequestParam(required = false) OrderStatus status) {
        List<Order> orders = orderService.getAllOrders(status);
        return ResponseEntity.ok(orders);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancel an order", description = "Cancels an order strictly if it is in the PENDING state.")
    public ResponseEntity<Order> cancelOrder(@PathVariable Long id) {
        Order cancelledOrder = orderService.cancelOrder(id);
        return ResponseEntity.ok(cancelledOrder);
    }
}
