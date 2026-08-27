package com.picku.security;

import com.picku.domain.Sede;
import com.picku.repository.SedeRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * Resuelve la sede actual del request. Admin/Pesador la seleccionan y la envían
 * en el header {@code X-Sede-Id}; se valida que pertenezca a la empresa del
 * usuario autenticado (aislamiento multisede).
 */
@Component
public class SedeActual {

    public static final String HEADER = "X-Sede-Id";

    private final EmpresaActual empresaActual;
    private final SedeRepository sedeRepository;

    public SedeActual(EmpresaActual empresaActual, SedeRepository sedeRepository) {
        this.empresaActual = empresaActual;
        this.sedeRepository = sedeRepository;
    }

    /** Sede validada contra la empresa del solicitante. 400/403 si falta o no corresponde. */
    public Sede requerida(Authentication auth, HttpServletRequest request) {
        Long empresaId = empresaActual.id(auth);
        String raw = request.getHeader(HEADER);
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Falta la sede actual (header " + HEADER + ").");
        }
        Long sedeId;
        try {
            sedeId = Long.valueOf(raw.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Sede inválida en el header " + HEADER + ".");
        }
        return sedeRepository.findByIdAndEmpresaId(sedeId, empresaId)
                .orElseThrow(() -> new AccessDeniedException("La sede no pertenece a su empresa."));
    }

    public Long idRequerida(Authentication auth, HttpServletRequest request) {
        return requerida(auth, request).getId();
    }
}
