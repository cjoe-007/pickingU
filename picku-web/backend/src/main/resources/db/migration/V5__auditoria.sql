-- PickU v3 — F6: auditoría/trazabilidad (por empresa; acota por sede/línea).

CREATE TABLE auditoria (
    id              BIGSERIAL   PRIMARY KEY,
    empresa_id      BIGINT      NOT NULL,
    sede_id         BIGINT,
    linea_id        BIGINT,
    usuario_id      BIGINT,
    usuario_nombre  VARCHAR(120),
    rol             VARCHAR(20),
    fecha           TIMESTAMPTZ NOT NULL DEFAULT now(),
    pedido_id       BIGINT,
    numero_factura  VARCHAR(60),
    accion          VARCHAR(30) NOT NULL,   -- IMPORTACION|TOMA_FACTURA|PICK|FALTANTE|PESAJE
    estado_anterior VARCHAR(12),
    estado_nuevo    VARCHAR(12),
    pickeador       VARCHAR(120),
    pesador         VARCHAR(120),
    faltantes       TEXT,
    peso            INTEGER,
    resultado       VARCHAR(40)
);
CREATE INDEX ix_auditoria_empresa_fecha ON auditoria (empresa_id, fecha DESC);
CREATE INDEX ix_auditoria_sede ON auditoria (sede_id);
