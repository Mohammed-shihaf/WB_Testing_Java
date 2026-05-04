package com.testable.app.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record PlaceOrderRequest(
        @NotBlank @Email String customerEmail,
        String customerFullName,
        @NotEmpty @Valid List<PlaceOrderLineRequest> lines
) {
}
