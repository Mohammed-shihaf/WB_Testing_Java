package com.testable;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

class InventoryManagerTest {

    private final InventoryManager inventory = new InventoryManager();

    @Test
    void updateStockBranches() {
        inventory.seedStock("a", 0);
        assertEquals("bad_id", inventory.updateStock(null, 1));
        assertEquals("negative", inventory.updateStock("a", -1));
        assertEquals("too_large", inventory.updateStock("a", 10001));
        assertEquals("ok", inventory.updateStock("a", 10));
    }

    @Test
    void applyExpiryCountsRemoved() {
        List<InventoryManager.Item> items = List.of(
                new InventoryManager.Item(false),
                new InventoryManager.Item(true),
                new InventoryManager.Item(false));
        assertEquals(1, inventory.applyExpiry(items));
    }
}
