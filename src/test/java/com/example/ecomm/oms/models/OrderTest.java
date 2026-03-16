package com.example.ecomm.oms.models;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    @Test
    void testOrderInitialization() {
        Customer customer = new Customer();
        customer.setId(1L);
        Order order = new Order(customer);
        
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertEquals(BigDecimal.ZERO, order.getTotalAmount());
        assertNotNull(order.getItems());
        assertTrue(order.getItems().isEmpty());
        assertEquals(customer, order.getCustomer());
    }

    @Test
    void testAddAndRemoveItemsWithTotalRecalculation() {
        Order order = new Order();
        Product p1 = new Product();
        p1.setPrice(new BigDecimal("10.00"));
        
        OrderItem item1 = new OrderItem(p1, 2, new BigDecimal("10.00"));
        order.addItem(item1);
        
        assertEquals(1, order.getItems().size());
        assertEquals(order, item1.getOrder());
        assertEquals(new BigDecimal("20.00"), order.getTotalAmount());

        Product p2 = new Product();
        p2.setPrice(new BigDecimal("15.50"));
        OrderItem item2 = new OrderItem(p2, 1, new BigDecimal("15.50"));
        order.addItem(item2);

        assertEquals(2, order.getItems().size());
        assertEquals(new BigDecimal("35.50"), order.getTotalAmount());

        order.removeItem(item1);
        assertEquals(1, order.getItems().size());
        assertNull(item1.getOrder());
        assertEquals(new BigDecimal("15.50"), order.getTotalAmount());
    }
}
