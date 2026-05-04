package com.testable.app.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record PlaceOrderLineRequest(@NotBlank String sku, @Min(1) int qty) {
}
