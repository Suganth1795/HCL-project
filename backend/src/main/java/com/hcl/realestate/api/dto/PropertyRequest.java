package com.hcl.realestate.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PropertyRequest(
        @NotNull Long ownerId,
        @NotBlank String title,
        String description,
        @NotBlank String propertyType,
        @NotBlank String city,
        @NotBlank String locality,
        @Min(1) @Max(10) int bhk,
        @Positive double monthlyRent,
        @Positive double depositAmount
) {
}
