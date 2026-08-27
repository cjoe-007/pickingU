-- PickU v3 — Cimientos (F1): multiempresa + multisede + roles.
-- Las tablas operativas (líneas, productos, pedidos, olas, pesaje, auditoría)
-- se agregan en migraciones posteriores (F2+).

-- ---------------------------------------------------------------------------
-- Perfiles / roles del sistema (ids fijos).
-- ---------------------------------------------------------------------------
CREATE TABLE perfil (
    id     SMALLINT     PRIMARY KEY,
    codigo VARCHAR(20)  NOT NULL UNIQUE,
    nombre VARCHAR(60)  NOT NULL
);

INSERT INTO perfil (id, codigo, nombre) VALUES
    (1, 'SUPER_ADMIN',   'Super administrador'),
    (2, 'ADMIN',         'Administrador de empresa'),
    (3, 'MATRICULADOR',  'Matriculador'),
    (4, 'PICKEADOR',     'Pickeador'),
    (5, 'PESADOR',       'Pesador');

-- ---------------------------------------------------------------------------
-- Empresa.
-- ---------------------------------------------------------------------------
CREATE TABLE empresa (
    id        BIGSERIAL    PRIMARY KEY,
    nombre    VARCHAR(150) NOT NULL,
    activo    BOOLEAN      NOT NULL DEFAULT TRUE,
    creado_en TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- ---------------------------------------------------------------------------
-- Sede (nivel entre empresa y operación). Lo operativo se acota por sede.
-- ---------------------------------------------------------------------------
CREATE TABLE sede (
    id         BIGSERIAL    PRIMARY KEY,
    empresa_id BIGINT       NOT NULL REFERENCES empresa (id),
    nombre     VARCHAR(150) NOT NULL,
    activo     BOOLEAN      NOT NULL DEFAULT TRUE,
    creado_en  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uk_sede_empresa_nombre UNIQUE (empresa_id, nombre)
);
CREATE INDEX ix_sede_empresa ON sede (empresa_id);

-- ---------------------------------------------------------------------------
-- Usuario. empresa_id NULO solo para SUPER_ADMIN.
-- ---------------------------------------------------------------------------
CREATE TABLE usuario (
    id              BIGSERIAL    PRIMARY KEY,
    empresa_id      BIGINT       REFERENCES empresa (id),   -- NULL para SUPER_ADMIN
    username        VARCHAR(50)  NOT NULL UNIQUE,
    password_hash   VARCHAR(100) NOT NULL,
    nombre_completo VARCHAR(120) NOT NULL,
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    tema_pref       VARCHAR(10)  NOT NULL DEFAULT 'SISTEMA',
    creado_en       TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX ix_usuario_empresa ON usuario (empresa_id);

CREATE TABLE usuario_perfil (
    usuario_id BIGINT   NOT NULL REFERENCES usuario (id) ON DELETE CASCADE,
    perfil_id  SMALLINT NOT NULL REFERENCES perfil (id),
    PRIMARY KEY (usuario_id, perfil_id)
);
