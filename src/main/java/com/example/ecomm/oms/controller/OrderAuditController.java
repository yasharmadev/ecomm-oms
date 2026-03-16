package com.example.ecomm.oms.controller;

import com.example.ecomm.oms.models.OrderAuditLog;
import com.example.ecomm.oms.repository.OrderAuditLogRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders/{id}/audit")
@Tag(name = "Order Audit API", description = "Endpoints for retrieving strict state transition logs")
public class OrderAuditController {

    private final OrderAuditLogRepository auditLogRepository;

    public OrderAuditController(OrderAuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @GetMapping
    @Operation(summary = "Get order audit history", description = "Retrieves the complete status change history for an order.")
    public ResponseEntity<List<OrderAuditLog>> getOrderAuditHistory(@PathVariable Long id) {
        List<OrderAuditLog> history = auditLogRepository.findByOrderIdOrderByTimestampAsc(id);
        return ResponseEntity.ok(history);
    }
}
