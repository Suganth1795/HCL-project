package com.hcl.realestate.api.dto;

public record PropertyResponse(
        Long id,
        Long ownerId,
        String title,
        String description,
        String propertyType,
        String city,
        String locality,
        int bhk,
        double monthlyRent,
        double depositAmount,
        String status
) {
}
