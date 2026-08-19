package com.picku.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record NumeroRequest(
        @NotNull @Min(1) Integer numero) {
}
