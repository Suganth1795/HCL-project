package com.hcl.realestate.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EnquiryRequest(
        @NotNull Long seekerId,
        @NotBlank String message
) {
}
