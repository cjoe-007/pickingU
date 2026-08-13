-- ============================================================
--  PickU — Esquema inicial (PostgreSQL)            V1__init.sql
--  Sistema de Picking — método CART PICKING
--  (diseñado para habilitar PICK & PASS / zone picking después)
-- ============================================================

-- =========================================================
--  1. SEGURIDAD / USUARIOS
-- =========================================================
CREATE TABLE perfil (
    id      SMALLINT     PRIMARY KEY,
    codigo  VARCHAR(20)  NOT NULL UNIQUE,      -- ADMIN, MATRICULADOR, PESADOR
    nombre  VARCHAR(60)  NOT NULL
);

CREATE TABLE usuario (
    id              BIGSERIAL    PRIMARY KEY,
    username        VARCHAR(50)  NOT NULL UNIQUE,
    password_hash   VARCHAR(100) NOT NULL,      -- BCrypt
    nombre_completo VARCHAR(120) NOT NULL,
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    tema_pref       VARCHAR(10)  NOT NULL DEFAULT 'SISTEMA'
                    CHECK (tema_pref IN ('CLARO','OSCURO','SISTEMA')),
    creado_en       TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE usuario_perfil (
    usuario_id  BIGINT   NOT NULL REFERENCES usuario(id) ON DELETE CASCADE,
    perfil_id   SMALLINT NOT NULL REFERENCES perfil(id),
    PRIMARY KEY (usuario_id, perfil_id)
);

-- =========================================================
--  2. CATÁLOGOS
-- =========================================================
CREATE TABLE cliente (
    id           BIGSERIAL   PRIMARY KEY,
    codigo       VARCHAR(30) UNIQUE,
    razon_social VARCHAR(150) NOT NULL,
    activo       BOOLEAN     NOT NULL DEFAULT TRUE
);

CREATE TABLE producto (
    id               BIGSERIAL    PRIMARY KEY,
    sku              VARCHAR(40)  NOT NULL UNIQUE,
    codigo_barras    VARCHAR(64)  UNIQUE,
    descripcion      VARCHAR(200) NOT NULL,
    unidad_medida    VARCHAR(15)  NOT NULL DEFAULT 'UND',
    peso_unitario_gr NUMERIC(12,3),
    largo_mm         NUMERIC(10,2),
    ancho_mm         NUMERIC(10,2),
    alto_mm          NUMERIC(10,2),
    activo           BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE ubicacion_producto (
    id          BIGSERIAL   PRIMARY KEY,
    producto_id BIGINT      NOT NULL REFERENCES producto(id),
    estante     VARCHAR(10),
    nivel       VARCHAR(10),
    columna     VARCHAR(10),
    secuencia_u INTEGER,
    UNIQUE (producto_id)
);

-- =========================================================
--  3. ESCÁNERES / DISPOSITIVOS (pocket)
-- =========================================================
CREATE TABLE escaner (
    id           BIGSERIAL   PRIMARY KEY,
    codigo       VARCHAR(40) NOT NULL UNIQUE,
    modelo       VARCHAR(30) NOT NULL,           -- ZEBRA_TC21, ZEBRA_TC26, CAMARA
    tipo_captura VARCHAR(15) NOT NULL
                 CHECK (tipo_captura IN ('CAMARA','DATAWEDGE')),
    activo       BOOLEAN     NOT NULL DEFAULT TRUE
);

-- =========================================================
--  4. ESTADOS (catálogo para reportería)
-- =========================================================
CREATE TABLE estado_producto (
    id       SMALLINT    PRIMARY KEY,
    codigo   VARCHAR(15) NOT NULL UNIQUE,
    nombre   VARCHAR(40) NOT NULL,
    es_final BOOLEAN     NOT NULL DEFAULT FALSE
);

-- =========================================================
--  5. IMPORTACIÓN / PEDIDOS (órdenes)
-- =========================================================
CREATE TABLE importacion_pedido (
    id              BIGSERIAL   PRIMARY KEY,
    fuente          VARCHAR(15) NOT NULL DEFAULT 'EXCEL'
                    CHECK (fuente IN ('EXCEL','SERVICIO','MANUAL')),
    archivo         VARCHAR(255),
    usuario_id      BIGINT      REFERENCES usuario(id),
    total_registros INTEGER     NOT NULL DEFAULT 0,
    total_ok        INTEGER     NOT NULL DEFAULT 0,
    total_error     INTEGER     NOT NULL DEFAULT 0,
    estado          VARCHAR(15) NOT NULL DEFAULT 'PROCESADO'
                    CHECK (estado IN ('PROCESADO','CON_ERRORES','ANULADO')),
    creado_en       TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE pedido (
    id             BIGSERIAL   PRIMARY KEY,
    numero_orden   VARCHAR(40) NOT NULL UNIQUE,
    cliente_id     BIGINT      REFERENCES cliente(id),
    importacion_id BIGINT      REFERENCES importacion_pedido(id),
    ola_id         BIGINT,
    estado         VARCHAR(15) NOT NULL DEFAULT 'PENDIENTE'
                   CHECK (estado IN ('PENDIENTE','EN_PROCESO','PARCIAL','COMPLETADO','ANULADO')),
    creado_en      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE pedido_detalle (
    id                  BIGSERIAL     PRIMARY KEY,
    pedido_id           BIGINT        NOT NULL REFERENCES pedido(id) ON DELETE CASCADE,
    producto_id         BIGINT        NOT NULL REFERENCES producto(id),
    cantidad_solicitada NUMERIC(12,3) NOT NULL,
    cantidad_pickeada   NUMERIC(12,3) NOT NULL DEFAULT 0,
    estado_producto_id  SMALLINT      NOT NULL REFERENCES estado_producto(id),
    UNIQUE (pedido_id, producto_id)
);

-- =========================================================
--  6. OLA / LÍNEAS DE SACADO / POSICIONES (matriculación)
-- =========================================================
CREATE TABLE ola (
    id              BIGSERIAL   PRIMARY KEY,
    codigo          VARCHAR(30) NOT NULL UNIQUE,
    metodo          VARCHAR(20) NOT NULL DEFAULT 'CART'
                    CHECK (metodo IN ('CART','PICK_AND_PASS')),
    estado          VARCHAR(15) NOT NULL DEFAULT 'BORRADOR'
                    CHECK (estado IN ('BORRADOR','EN_PROCESO','COMPLETADA','CERRADA','ANULADA')),
    matriculador_id BIGINT      REFERENCES usuario(id),
    creado_en       TIMESTAMPTZ NOT NULL DEFAULT now()
);

ALTER TABLE pedido
    ADD CONSTRAINT fk_pedido_ola FOREIGN KEY (ola_id) REFERENCES ola(id);

CREATE TABLE linea_sacado (
    id              BIGSERIAL   PRIMARY KEY,
    ola_id          BIGINT      NOT NULL REFERENCES ola(id) ON DELETE CASCADE,
    numero          INTEGER     NOT NULL,
    tipo            VARCHAR(10) NOT NULL DEFAULT 'BASE'
                    CHECK (tipo IN ('BASE','ESPEJO')),
    linea_origen_id BIGINT      REFERENCES linea_sacado(id),
    pesador_id      BIGINT      REFERENCES usuario(id),
    escaner_id      BIGINT      REFERENCES escaner(id),
    estado          VARCHAR(15) NOT NULL DEFAULT 'HABILITADA'
                    CHECK (estado IN ('HABILITADA','DESHABILITADA','EN_PROCESO','COMPLETADA')),
    UNIQUE (ola_id, numero),
    CHECK ( (tipo = 'ESPEJO') = (linea_origen_id IS NOT NULL) )
);

CREATE TABLE posicion_orden (
    id              BIGSERIAL PRIMARY KEY,
    linea_sacado_id BIGINT    NOT NULL REFERENCES linea_sacado(id) ON DELETE CASCADE,
    numero_posicion INTEGER   NOT NULL,
    pedido_id       BIGINT    NOT NULL REFERENCES pedido(id),
    UNIQUE (linea_sacado_id, numero_posicion),
    UNIQUE (pedido_id)
);

-- =========================================================
--  7. TRAZA / MOVIMIENTOS DE PICKING (reportería)
-- =========================================================
CREATE TABLE movimiento_picking (
    id                   BIGSERIAL     PRIMARY KEY,
    pedido_detalle_id    BIGINT        NOT NULL REFERENCES pedido_detalle(id),
    linea_sacado_id      BIGINT        NOT NULL REFERENCES linea_sacado(id),
    posicion_orden_id    BIGINT        REFERENCES posicion_orden(id),
    producto_id          BIGINT        NOT NULL REFERENCES producto(id),
    usuario_id           BIGINT        NOT NULL REFERENCES usuario(id),
    cantidad             NUMERIC(12,3) NOT NULL,
    peso_esperado_gr     NUMERIC(12,3),
    peso_fisico_gr       NUMERIC(12,3),
    resultado_peso       VARCHAR(15)   CHECK (resultado_peso IN ('OK','FUERA_TOLERANCIA','NA')),
    estado_resultante_id SMALLINT      NOT NULL REFERENCES estado_producto(id),
    observacion          VARCHAR(255),
    creado_en            TIMESTAMPTZ   NOT NULL DEFAULT now()
);

-- =========================================================
--  8. CONFIGURACIÓN (clave/valor)
-- =========================================================
CREATE TABLE configuracion (
    clave       VARCHAR(50)  PRIMARY KEY,
    valor       VARCHAR(255) NOT NULL,
    descripcion VARCHAR(255)
);

-- =========================================================
--  9. ÍNDICES
-- =========================================================
CREATE INDEX idx_mov_pedido_detalle ON movimiento_picking(pedido_detalle_id);
CREATE INDEX idx_mov_linea          ON movimiento_picking(linea_sacado_id);
CREATE INDEX idx_mov_fecha          ON movimiento_picking(creado_en);
CREATE INDEX idx_pedido_ola         ON pedido(ola_id);
CREATE INDEX idx_detalle_estado     ON pedido_detalle(estado_producto_id);
CREATE INDEX idx_detalle_pedido     ON pedido_detalle(pedido_id);

-- =========================================================
--  10. SEEDS
-- =========================================================
INSERT INTO perfil (id, codigo, nombre) VALUES
 (1, 'ADMIN',        'Administrador'),
 (2, 'MATRICULADOR', 'Matriculador'),
 (3, 'PESADOR',      'Pesador');

INSERT INTO estado_producto (id, codigo, nombre, es_final) VALUES
 (1, 'PENDIENTE', 'Pendiente', FALSE),
 (2, 'PICKEADO',  'Pickeado',  TRUE),
 (3, 'PARCIAL',   'Parcial',   FALSE),
 (4, 'FALTANTE',  'Faltante',  TRUE),
 (5, 'ANULADO',   'Anulado',   TRUE);

INSERT INTO configuracion (clave, valor, descripcion) VALUES
 ('TEMA_DEFAULT',              'SISTEMA', 'Tema por defecto: CLARO / OSCURO / SISTEMA'),
 ('PESO_HABILITADO',          'false',   'Activa la validación por peso (check-weighing)'),
 ('PESO_TOLERANCIA_PCT',      '2.0',     'Tolerancia permitida (%) del peso físico vs esperado'),
 ('MAX_LINEAS',               '50',      'Máximo de líneas de sacado configurables'),
 ('LINEAS_HABILITADAS_DEFAULT','3',      'Líneas habilitadas por defecto al crear una ola');

-- El usuario admin lo siembra el backend (DataSeeder) con hash BCrypt válido.
