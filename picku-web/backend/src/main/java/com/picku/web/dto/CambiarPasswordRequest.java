package com.picku.web.dto;

import jakarta.validation.constraints.NotBlank;

public record CambiarPasswordRequest(
        @NotBlank String actual,
        @NotBlank String nueva) {
}
