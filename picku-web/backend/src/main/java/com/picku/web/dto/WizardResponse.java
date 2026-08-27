package com.picku.web.dto;

import java.util.List;

/** Wizard del pickeador: solo los productos matriculados de la factura, con su posición. */
public record WizardResponse(
        Long pedidoId,
        String numeroFactura,
        String cliente,
        String estado,
        String cajaNombre,
        int noMatriculados,
        List<WizardItem> items) {
}
