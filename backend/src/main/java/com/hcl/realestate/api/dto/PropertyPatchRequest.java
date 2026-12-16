package com.hcl.realestate.api.dto;

public record PropertyPatchRequest(
        String title,
        String description,
        Double monthlyRent,
        Double depositAmount,
        String status
) {
}
