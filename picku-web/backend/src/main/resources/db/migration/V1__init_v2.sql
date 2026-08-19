-- ============================================================
--  PickU v2 — Esquema MULTIEMPRESA (PostgreSQL)   V1__init_v2.sql
-- ============================================================
--  Todo lo operativo cuelga de `empresa`. Un usuario ve solo su empresa.
-- ============================================================

-- ---------- EMPRESA ----------
CREATE TABLE empresa (
    id        BIGSERIAL   PRIMARY KEY,
    nombre    VARCHAR(150) NOT NULL,
    activo    BOOLEAN      NOT NULL DEFAULT TRUE,
    creado_en TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- ---------- SEGURIDAD / USUARIOS ----------
CREATE TABLE perfil (
    id     SMALLINT    PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL UNIQUE,   -- ADMIN, MATRICULADOR, PICKEADOR, PESADOR
    nombre VARCHAR(60) NOT NULL
);

CREATE TABLE usuario (
    id              BIGSERIAL    PRIMARY KEY,
    empresa_id      BIGINT       NOT NULL REFERENCES empresa(id),
    username        VARCHAR(50)  NOT NULL UNIQUE,   -- único global (define la empresa)
    password_hash   VARCHAR(100) NOT NULL,
    nombre_completo VARCHAR(120) NOT NULL,
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    tema_pref       VARCHAR(10)  NOT NULL DEFAULT 'SISTEMA'
                    CHECK (tema_pref IN ('CLARO','OSCURO','SISTEMA')),
    creado_en       TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE usuario_perfil (
    usuario_id BIGINT   NOT NULL REFERENCES usuario(id) ON DELETE CASCADE,
    perfil_id  SMALLINT NOT NULL REFERENCES perfil(id),
    PRIMARY KEY (usuario_id, perfil_id)
);

-- ---------- CONFIGURACIÓN: LÍNEAS Y POSICIONES ----------
CREATE TABLE linea (
    id         BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT    NOT NULL REFERENCES empresa(id),
    numero     INTEGER   NOT NULL,
    activo     BOOLEAN   NOT NULL DEFAULT TRUE,
    UNIQUE (empresa_id, numero)
);

CREATE TABLE posicion (
    id         BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT    NOT NULL REFERENCES empresa(id),
    linea_id   BIGINT    NOT NULL REFERENCES linea(id) ON DELETE CASCADE,
    numero     INTEGER   NOT NULL,
    UNIQUE (linea_id, numero)
);

-- ---------- PRODUCTOS ----------
CREATE TABLE producto (
    id            BIGSERIAL    PRIMARY KEY,
    empresa_id    BIGINT       NOT NULL REFERENCES empresa(id),
    codigo_barras VARCHAR(64)  NOT NULL,
    nombre        VARCHAR(200) NOT NULL,
    peso_gr       NUMERIC(12,3),
    alto_cm       NUMERIC(10,2),
    ancho_cm      NUMERIC(10,2),
    largo_cm      NUMERIC(10,2),
    volumen_cm3   NUMERIC(14,3),
    activo        BOOLEAN      NOT NULL DEFAULT TRUE,
    UNIQUE (empresa_id, codigo_barras)
);

-- Matrícula: una posición tiene UN producto; un producto puede estar en VARIAS posiciones.
CREATE TABLE matricula (
    id          BIGSERIAL PRIMARY KEY,
    empresa_id  BIGINT    NOT NULL REFERENCES empresa(id),
    posicion_id BIGINT    NOT NULL UNIQUE REFERENCES posicion(id) ON DELETE CASCADE,
    producto_id BIGINT    NOT NULL REFERENCES producto(id)
);

-- ---------- CAJAS ----------
CREATE TABLE caja (
    id          BIGSERIAL   PRIMARY KEY,
    empresa_id  BIGINT      NOT NULL REFERENCES empresa(id),
    nombre      VARCHAR(60) NOT NULL,
    largo_cm    NUMERIC(10,2) NOT NULL,
    ancho_cm    NUMERIC(10,2) NOT NULL,
    alto_cm     NUMERIC(10,2) NOT NULL,
    volumen_cm3 NUMERIC(14,3) NOT NULL,
    activo      BOOLEAN     NOT NULL DEFAULT TRUE,
    UNIQUE (empresa_id, nombre)
);

-- ---------- ESTADOS (catálogo) ----------
CREATE TABLE estado_producto (
    id     SMALLINT    PRIMARY KEY,
    codigo VARCHAR(15) NOT NULL UNIQUE,
    nombre VARCHAR(40) NOT NULL
);

-- ---------- PEDIDOS / FACTURAS ----------
CREATE TABLE importacion_pedido (
    id              BIGSERIAL   PRIMARY KEY,
    empresa_id      BIGINT      NOT NULL REFERENCES empresa(id),
    archivo         VARCHAR(255),
    usuario_id      BIGINT      REFERENCES usuario(id),
    total_registros INTEGER     NOT NULL DEFAULT 0,
    total_ok        INTEGER     NOT NULL DEFAULT 0,
    total_error     INTEGER     NOT NULL DEFAULT 0,
    estado          VARCHAR(15) NOT NULL DEFAULT 'PROCESADO',
    creado_en       TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE pedido (
    id                BIGSERIAL   PRIMARY KEY,
    empresa_id        BIGINT      NOT NULL REFERENCES empresa(id),
    numero_factura    VARCHAR(40) NOT NULL,
    cliente           VARCHAR(150),
    caja_id           BIGINT      REFERENCES caja(id),
    volumen_total_cm3 NUMERIC(14,3),
    estado            VARCHAR(15) NOT NULL DEFAULT 'PENDIENTE'
                      CHECK (estado IN ('PENDIENTE','ASIGNADO','EN_PICKING','COMPLETO','INCOMPLETO','PESADO','ANULADO')),
    importacion_id    BIGINT      REFERENCES importacion_pedido(id),
    creado_en         TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (empresa_id, numero_factura)
);

CREATE TABLE pedido_detalle (
    id                 BIGSERIAL     PRIMARY KEY,
    pedido_id          BIGINT        NOT NULL REFERENCES pedido(id) ON DELETE CASCADE,
    producto_id        BIGINT        NOT NULL REFERENCES producto(id),
    cantidad           NUMERIC(12,3) NOT NULL,
    cantidad_pickeada  NUMERIC(12,3) NOT NULL DEFAULT 0,
    estado_producto_id SMALLINT      NOT NULL REFERENCES estado_producto(id),
    UNIQUE (pedido_id, producto_id)
);

-- ---------- OLA / ASIGNACIÓN ----------
CREATE TABLE ola (
    id                   BIGSERIAL   PRIMARY KEY,
    empresa_id           BIGINT      NOT NULL REFERENCES empresa(id),
    codigo               VARCHAR(30) NOT NULL,
    estado               VARCHAR(15) NOT NULL DEFAULT 'BORRADOR'
                         CHECK (estado IN ('BORRADOR','EN_PROCESO','COMPLETADA','CERRADA','ANULADA')),
    margen_desequilibrio INTEGER     NOT NULL DEFAULT 10,
    matriculador_id      BIGINT      REFERENCES usuario(id),
    creado_en            TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (empresa_id, codigo)
);

CREATE TABLE ola_pickeador (
    ola_id     BIGINT NOT NULL REFERENCES ola(id) ON DELETE CASCADE,
    usuario_id BIGINT NOT NULL REFERENCES usuario(id),
    PRIMARY KEY (ola_id, usuario_id)
);

-- Un pedido pertenece a un solo pickeador (integridad del pedido).
CREATE TABLE asignacion (
    id           BIGSERIAL   PRIMARY KEY,
    empresa_id   BIGINT      NOT NULL REFERENCES empresa(id),
    ola_id       BIGINT      NOT NULL REFERENCES ola(id) ON DELETE CASCADE,
    pedido_id    BIGINT      NOT NULL UNIQUE REFERENCES pedido(id),
    pickeador_id BIGINT      NOT NULL REFERENCES usuario(id),
    creado_en    TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- ---------- PESAJE ----------
CREATE TABLE pesaje (
    id               BIGSERIAL   PRIMARY KEY,
    empresa_id       BIGINT      NOT NULL REFERENCES empresa(id),
    pedido_id        BIGINT      NOT NULL REFERENCES pedido(id),
    peso_esperado_gr NUMERIC(12,3),
    peso_real_gr     NUMERIC(12,3),
    resultado        VARCHAR(15) CHECK (resultado IN ('OK','DIFERENCIA')),
    pesador_id       BIGINT      REFERENCES usuario(id),
    creado_en        TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- ---------- AUDITORÍA / TRAZABILIDAD ----------
CREATE TABLE auditoria (
    id                   BIGSERIAL   PRIMARY KEY,
    empresa_id           BIGINT      NOT NULL REFERENCES empresa(id),
    usuario_id           BIGINT      REFERENCES usuario(id),
    rol                  VARCHAR(20),
    fecha                TIMESTAMPTZ NOT NULL DEFAULT now(),
    pedido_id            BIGINT,
    accion               VARCHAR(60) NOT NULL,
    estado_anterior      VARCHAR(20),
    estado_nuevo         VARCHAR(20),
    pickeador_id         BIGINT,
    pesador_id           BIGINT,
    faltantes            TEXT,
    peso                 NUMERIC(12,3),
    resultado_validacion VARCHAR(20)
);

-- ---------- ÍNDICES ----------
CREATE INDEX idx_usuario_empresa   ON usuario(empresa_id);
CREATE INDEX idx_producto_empresa  ON producto(empresa_id);
CREATE INDEX idx_pedido_empresa    ON pedido(empresa_id);
CREATE INDEX idx_pedido_estado     ON pedido(estado);
CREATE INDEX idx_detalle_pedido    ON pedido_detalle(pedido_id);
CREATE INDEX idx_asignacion_ola    ON asignacion(ola_id);
CREATE INDEX idx_asignacion_pick   ON asignacion(pickeador_id);
CREATE INDEX idx_auditoria_empresa ON auditoria(empresa_id);
CREATE INDEX idx_auditoria_pedido  ON auditoria(pedido_id);

-- ---------- SEEDS ----------
INSERT INTO empresa (id, nombre) VALUES (1, 'Empresa 1');
SELECT setval(pg_get_serial_sequence('empresa', 'id'), 1, true);

INSERT INTO perfil (id, codigo, nombre) VALUES
 (1, 'ADMIN',        'Administrador'),
 (2, 'MATRICULADOR', 'Matriculador'),
 (3, 'PICKEADOR',    'Pickeador'),
 (4, 'PESADOR',      'Pesador');

INSERT INTO estado_producto (id, codigo, nombre) VALUES
 (1, 'PENDIENTE', 'Pendiente'),
 (2, 'PICKEADO',  'Pickeado'),
 (3, 'PARCIAL',   'Parcial'),
 (4, 'FALTANTE',  'Faltante'),
 (5, 'ANULADO',   'Anulado');

-- El usuario admin lo siembra el backend (DataSeeder) en Empresa 1 con hash BCrypt.
