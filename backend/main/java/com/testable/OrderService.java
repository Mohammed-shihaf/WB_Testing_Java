package com.testable;

public class OrderService {

    public enum Status {
        NEW, PAID, SHIPPED, CANCELLED
    }

    public static final class Order {
        private final String id;
        private final int qty;
        private final int unitPrice;
        private Status status = Status.NEW;

        public Order(String id, int qty, int unitPrice) {
            this.id = id;
            this.qty = qty;
            this.unitPrice = unitPrice;
        }

        public String getId() {
            return id;
        }

        public int getQty() {
            return qty;
        }

        public int getUnitPrice() {
            return unitPrice;
        }

        public Status getStatus() {
            return status;
        }

        public void setStatus(Status status) {
            this.status = status;
        }
    }

    private boolean paymentFails;
    private boolean stockInsufficient;

    public void setPaymentFails(boolean paymentFails) {
        this.paymentFails = paymentFails;
    }

    public void setStockInsufficient(boolean stockInsufficient) {
        this.stockInsufficient = stockInsufficient;
    }

    private boolean chargePayment(Order order) {
        if (paymentFails) {
            throw new IllegalStateException("payment declined");
        }
        return true;
    }

    private boolean reserveStock(Order order) {
        if (stockInsufficient) {
            throw new IllegalStateException("out of stock");
        }
        return true;
    }

    /**
     * Bug: multiplication in {@code int} can overflow (no widening before multiply).
     */
    public int placeOrder(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("order required");
        }
        try {
            chargePayment(order);
            reserveStock(order);
        } catch (IllegalStateException e) {
            return -1;
        }
        int total = order.getQty() * order.getUnitPrice();
        order.setStatus(Status.PAID);
        return total;
    }

    public String cancelOrder(Order order) {
        if (order.getStatus() == Status.SHIPPED) {
            return "cannot_cancel_shipped";
        }
        if (order.getStatus() == Status.CANCELLED) {
            return "already_cancelled";
        }
        order.setStatus(Status.CANCELLED);
        return "cancelled";
    }
}
