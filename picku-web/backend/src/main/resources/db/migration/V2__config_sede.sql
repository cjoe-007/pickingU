-- PickU v3 — F2: configuración.
--  * Productos y cajas (producto tipo EMPAQUE) por EMPRESA.
--  * Líneas base/espejo, posiciones y matrícula por SEDE (matrícula sobre la base;
--    los espejos heredan por referencia).

-- ---------------------------------------------------------------------------
-- Producto (incluye cajas: tipo = EMPAQUE). Por empresa.
-- ---------------------------------------------------------------------------
CREATE TABLE producto (
    id            BIGSERIAL     PRIMARY KEY,
    empresa_id    BIGINT        NOT NULL REFERENCES empresa (id),
    codigo_barras VARCHAR(60)   NOT NULL,
    nombre        VARCHAR(150)  NOT NULL,
    tipo          VARCHAR(10)   NOT NULL DEFAULT 'PRODUCTO',   -- PRODUCTO | EMPAQUE
    peso_gr       INTEGER,
    alto_cm       NUMERIC(10,2),
    ancho_cm      NUMERIC(10,2),
    largo_cm      NUMERIC(10,2),
    volumen_cm3   NUMERIC(14,2),
    activo        BOOLEAN       NOT NULL DEFAULT TRUE,
    creado_en     TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT uk_producto_empresa_codigo UNIQUE (empresa_id, codigo_barras)
);
CREATE INDEX ix_producto_empresa ON producto (empresa_id);
CREATE INDEX ix_producto_empresa_tipo ON producto (empresa_id, tipo);

-- ---------------------------------------------------------------------------
-- Línea (base/espejo). Por sede. El código de barras codifica empresa+sede+número.
-- ---------------------------------------------------------------------------
CREATE TABLE linea (
    id            BIGSERIAL    PRIMARY KEY,
    sede_id       BIGINT       NOT NULL REFERENCES sede (id),
    numero        INTEGER      NOT NULL,
    tipo          VARCHAR(10)  NOT NULL,                       -- BASE | ESPEJO
    linea_base_id BIGINT       REFERENCES linea (id),          -- NULL en la base
    codigo_barras VARCHAR(60)  NOT NULL UNIQUE,
    activo        BOOLEAN      NOT NULL DEFAULT TRUE,
    creado_en     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uk_linea_sede_numero UNIQUE (sede_id, numero)
);
CREATE INDEX ix_linea_sede ON linea (sede_id);
CREATE INDEX ix_linea_base ON linea (linea_base_id);

-- ---------------------------------------------------------------------------
-- Posición (solo en la línea base; los espejos heredan).
-- ---------------------------------------------------------------------------
CREATE TABLE posicion (
    id       BIGSERIAL PRIMARY KEY,
    linea_id BIGINT    NOT NULL REFERENCES linea (id) ON DELETE CASCADE,
    numero   INTEGER   NOT NULL,
    CONSTRAINT uk_posicion_linea_numero UNIQUE (linea_id, numero)
);
CREATE INDEX ix_posicion_linea ON posicion (linea_id);

-- ---------------------------------------------------------------------------
-- Matrícula: un producto por posición (de la base).
-- ---------------------------------------------------------------------------
CREATE TABLE matricula (
    id          BIGSERIAL   PRIMARY KEY,
    posicion_id BIGINT      NOT NULL UNIQUE REFERENCES posicion (id) ON DELETE CASCADE,
    producto_id BIGINT      NOT NULL REFERENCES producto (id),
    creado_en   TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX ix_matricula_producto ON matricula (producto_id);
