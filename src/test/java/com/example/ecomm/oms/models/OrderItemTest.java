package com.example.ecomm.oms.models;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class OrderItemTest {

    @Test
    void testOrderItemInitialization() {
        Product product = new Product();
        product.setId(100L);
        
        OrderItem item = new OrderItem(product, 5, new BigDecimal("99.99"));
        assertEquals(product, item.getProduct());
        assertEquals(5, item.getQuantity());
        assertEquals(new BigDecimal("99.99"), item.getPriceAtPurchase());
    }
}
