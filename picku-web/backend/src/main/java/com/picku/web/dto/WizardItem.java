package com.picku.web.dto;

public record WizardItem(
        Long pedidoDetalleId,
        Long productoId,
        String codigoBarras,
        String nombre,
        int cantidad,
        int cantidadPickeada,
        String estado,
        Integer posicionNumero,
        boolean pickeable) {
}
