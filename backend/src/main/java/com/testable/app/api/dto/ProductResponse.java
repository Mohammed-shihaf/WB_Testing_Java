package com.testable.app.api.dto;

import java.util.UUID;

public record ProductResponse(
        UUID id,
        String sku,
        String name,
        String description,
        long priceCents,
        int stockQty
) {
}
