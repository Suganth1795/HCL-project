package com.hcl.realestate.api.dto;

import java.time.LocalDateTime;

public record EnquiryResponse(
        Long id,
        Long propertyId,
        Long seekerId,
        String message,
        LocalDateTime createdAt
) {
}
