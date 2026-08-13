package com.picku.web.dto;

import java.math.BigDecimal;

public record EmpaqueCerrarRequest(
        BigDecimal pesoKg,
        Integer bultos) {
}
