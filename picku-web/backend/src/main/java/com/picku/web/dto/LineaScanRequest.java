package com.picku.web.dto;

import jakarta.validation.constraints.NotBlank;

public record LineaScanRequest(
        @NotBlank String codigo) {
}
