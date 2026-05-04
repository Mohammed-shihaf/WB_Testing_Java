package com.testable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderServiceTest {

    private OrderService orders;

    @BeforeEach
    void setUp() {
        orders = new OrderService();
    }

    @Test
    void placeOrderNull() {
        assertThrows(IllegalArgumentException.class, () -> orders.placeOrder(null));
    }

    @Test
    void placeOrderPaymentFailure() {
        orders.setPaymentFails(true);
        OrderService.Order o = new OrderService.Order("o1", 2, 50);
        assertEquals(-1, orders.placeOrder(o));
    }

    @Test
    void placeOrderStockFailure() {
        orders.setStockInsufficient(true);
        OrderService.Order o = new OrderService.Order("o1", 2, 50);
        assertEquals(-1, orders.placeOrder(o));
    }

    @Test
    void placeOrderSuccess() {
        orders.setPaymentFails(false);
        orders.setStockInsufficient(false);
        OrderService.Order o = new OrderService.Order("o1", 3, 40);
        assertEquals(120, orders.placeOrder(o));
        assertEquals(OrderService.Status.PAID, o.getStatus());
    }

    @Test
    void cancelOrderAlreadyCancelled() {
        OrderService.Order o = new OrderService.Order("o1", 1, 1);
        o.setStatus(OrderService.Status.CANCELLED);
        assertEquals("already_cancelled", orders.cancelOrder(o));
    }

    @Test
    void cancelOrderHappyPath() {
        OrderService.Order o = new OrderService.Order("o1", 1, 1);
        assertEquals("cancelled", orders.cancelOrder(o));
        assertEquals(OrderService.Status.CANCELLED, o.getStatus());
    }
}
