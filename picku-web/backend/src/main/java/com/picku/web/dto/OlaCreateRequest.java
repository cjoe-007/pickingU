package com.picku.web.dto;

import jakarta.validation.constraints.NotBlank;

public record OlaCreateRequest(
        @NotBlank String codigo,
        Integer margenDesequilibrio) {
}
