-- PickU v3 — F5: pesaje (por sede).
-- peso_esperado = Σ(peso_producto × cantidad_pickeada) + peso de la caja.

CREATE TABLE pesaje (
    id               BIGSERIAL   PRIMARY KEY,
    sede_id          BIGINT      NOT NULL REFERENCES sede (id),
    pedido_id        BIGINT      NOT NULL UNIQUE REFERENCES pedido (id),
    peso_esperado_gr INTEGER     NOT NULL,
    peso_real_gr     INTEGER     NOT NULL,
    resultado        VARCHAR(12) NOT NULL,                 -- OK | DIFERENCIA
    pesador_id       BIGINT      REFERENCES usuario (id),
    creado_en        TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX ix_pesaje_sede ON pesaje (sede_id);
