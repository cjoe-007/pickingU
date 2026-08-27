package com.picku.web.dto;

/** codigo opcional: si viene vacío, el sistema genera uno. */
public record OlaCreateRequest(
        String codigo) {
}
