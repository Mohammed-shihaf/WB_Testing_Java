package com.testable;

import java.util.List;

public class InventoryManager {

    public static final class Item {
        private final boolean expired;

        public Item(boolean expired) {
            this.expired = expired;
        }

        public boolean isExpired() {
            return expired;
        }
    }

    private final java.util.Map<String, Integer> stock = new java.util.HashMap<>();
    private int stockLevel;
    private int threshold = 10;

    public void seedStock(String id, int qty) {
        stock.put(id, qty);
    }

    public void setStockLevel(int stockLevel) {
        this.stockLevel = stockLevel;
    }

    public void setThreshold(int threshold) {
        this.threshold = threshold;
    }

    public int getStockLevel() {
        return stockLevel;
    }

    public String updateStock(String id, int qty) {
        if (id == null) {
            return "bad_id";
        }
        if (qty < 0) {
            return "negative";
        }
        if (qty > 10000) {
            return "too_large";
        }
        stock.merge(id, qty, Integer::sum);
        return "ok";
    }

    public int applyExpiry(List<Item> items) {
        int removed = 0;
        for (Item item : items) {
            if (item.isExpired()) {
                removed++;
            }
        }
        return removed;
    }

    /**
     * Replenishes stock until level reaches threshold (intentionally not covered by tests).
     */
    public void reorder(String id) {
        while (stockLevel < threshold) {
            stockLevel += 5;
            stock.merge(id, 5, Integer::sum);
        }
    }
}
