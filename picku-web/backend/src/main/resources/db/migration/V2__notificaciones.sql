-- ============================================================
--  PickU — V2: Notificaciones (asignación de línea al pesador)
-- ============================================================
CREATE TABLE notificacion (
    id            BIGSERIAL   PRIMARY KEY,
    usuario_id    BIGINT      NOT NULL REFERENCES usuario(id) ON DELETE CASCADE,
    tipo          VARCHAR(30) NOT NULL,            -- ASIGNACION, INFO, ...
    titulo        VARCHAR(120) NOT NULL,
    mensaje       VARCHAR(255) NOT NULL,
    referencia_id BIGINT,                          -- id de la línea de sacado, etc.
    leida         BOOLEAN     NOT NULL DEFAULT FALSE,
    creado_en     TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_notif_usuario ON notificacion(usuario_id, leida);
