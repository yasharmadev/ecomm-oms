package com.example.ecomm.oms.controller;

import com.example.ecomm.oms.models.OrderAuditLog;
import com.example.ecomm.oms.models.OrderStatus;
import com.example.ecomm.oms.repository.OrderAuditLogRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderAuditController.class)
class OrderAuditControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderAuditLogRepository auditLogRepository;

    @Test
    void getOrderAuditHistory() throws Exception {
        OrderAuditLog log = new OrderAuditLog(1L, OrderStatus.PENDING, OrderStatus.PROCESSING, "TEST");
        log.setId(100L);

        when(auditLogRepository.findByOrderIdOrderByTimestampAsc(1L)).thenReturn(List.of(log));

        mockMvc.perform(get("/orders/1/audit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].id").value(100L))
                .andExpect(jsonPath("$[0].newStatus").value("PROCESSING"));
    }
}
