package com.picku.service;

import com.picku.domain.Caja;
import com.picku.domain.Pedido;
import com.picku.domain.PedidoDetalle;
import com.picku.repository.CajaRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Cálculo automático de caja por volumen (cm³):
 * volumen_total = Σ(volumen_producto × cantidad); se asigna la caja más pequeña
 * cuyo volumen ≥ volumen_total. (Debe llamarse dentro de una transacción.)
 */
@Service
public class CajaCalculoService {

    private final CajaRepository cajaRepository;

    public CajaCalculoService(CajaRepository cajaRepository) {
        this.cajaRepository = cajaRepository;
    }

    public void calcular(Long empresaId, Pedido pedido) {
        BigDecimal total = BigDecimal.ZERO;
        for (PedidoDetalle d : pedido.getDetalles()) {
            BigDecimal vol = d.getProducto().getVolumenCm3();
            if (vol != null) {
                total = total.add(vol.multiply(d.getCantidad()));
            }
        }
        pedido.setVolumenTotalCm3(total);

        final BigDecimal volumenTotal = total; // copia final: requerida para capturarla en la lambda
        Caja elegida = cajaRepository.findByEmpresaIdOrderByVolumenCm3(empresaId).stream()
                .filter(c -> c.getVolumenCm3().compareTo(volumenTotal) >= 0)
                .findFirst()
                .orElse(null); // null = ninguna caja alcanza (o no hay cajas configuradas)
        pedido.setCaja(elegida);
    }
}
