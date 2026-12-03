package com.example.luggar.location.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UpdateStorageLocationRequest(

        @NotBlank(message = "Name is required.")
        @Size(max = 100)
        String name,

        @NotBlank(message = "Address is required.")
        @Size(max = 255)
        String address,

        @NotNull(message = "Base price is required.")
        @Positive
        BigDecimal basePrice
) {
}
