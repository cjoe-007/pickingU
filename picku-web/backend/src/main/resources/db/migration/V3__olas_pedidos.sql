-- PickU v3 — F3: carga de facturas + olas (por sede).
--  * ola: lote por sede, ABIERTA admite anexar facturas; luego se CIERRA.
--  * pedido: una factura = un pedido (única por sede); caja calculada por volumen.
--  * pedido_detalle: líneas del pedido con avance de picking.

CREATE TABLE ola (
    id         BIGSERIAL   PRIMARY KEY,
    sede_id    BIGINT      NOT NULL REFERENCES sede (id),
    codigo     VARCHAR(40) NOT NULL,
    estado     VARCHAR(10) NOT NULL DEFAULT 'ABIERTA',   -- ABIERTA | CERRADA
    creado_en  TIMESTAMPTZ NOT NULL DEFAULT now(),
    cerrado_en TIMESTAMPTZ,
    CONSTRAINT uk_ola_sede_codigo UNIQUE (sede_id, codigo)
);
CREATE INDEX ix_ola_sede ON ola (sede_id);

CREATE TABLE pedido (
    id                BIGSERIAL     PRIMARY KEY,
    sede_id           BIGINT        NOT NULL REFERENCES sede (id),
    ola_id            BIGINT        NOT NULL REFERENCES ola (id),
    numero_factura    VARCHAR(60)   NOT NULL,
    cliente           VARCHAR(150),
    caja_producto_id  BIGINT        REFERENCES producto (id),
    volumen_total_cm3 NUMERIC(14,2),
    estado            VARCHAR(12)   NOT NULL DEFAULT 'PENDIENTE',  -- PENDIENTE|EN_PROCESO|PICKEADO|INCOMPLETO
    pickeador_id      BIGINT        REFERENCES usuario (id),
    creado_en         TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT uk_pedido_sede_factura UNIQUE (sede_id, numero_factura)
);
CREATE INDEX ix_pedido_ola ON pedido (ola_id);
CREATE INDEX ix_pedido_sede ON pedido (sede_id);

CREATE TABLE pedido_detalle (
    id                BIGSERIAL   PRIMARY KEY,
    pedido_id         BIGINT      NOT NULL REFERENCES pedido (id) ON DELETE CASCADE,
    producto_id       BIGINT      NOT NULL REFERENCES producto (id),
    cantidad          INTEGER     NOT NULL,
    cantidad_pickeada INTEGER     NOT NULL DEFAULT 0,
    estado            VARCHAR(10) NOT NULL DEFAULT 'PENDIENTE'     -- PENDIENTE|PICKEADO|FALTANTE
);
CREATE INDEX ix_detalle_pedido ON pedido_detalle (pedido_id);
