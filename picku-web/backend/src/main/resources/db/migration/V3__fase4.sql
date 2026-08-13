-- ============================================================
--  PickU — V3 (Fase 4): capacidad de gaveta, empaque, rol EMPACADOR
-- ============================================================

-- Capacidad física: cuántas unidades del producto caben en una gaveta.
ALTER TABLE producto ADD COLUMN unidades_por_gaveta INTEGER;

-- Nuevo perfil
INSERT INTO perfil (id, codigo, nombre) VALUES (4, 'EMPACADOR', 'Empacador');

-- Cierre de empaque a nivel de orden
ALTER TABLE pedido ADD COLUMN peso_kg      NUMERIC(12,3);
ALTER TABLE pedido ADD COLUMN bultos       INTEGER;
ALTER TABLE pedido ADD COLUMN empacador_id BIGINT REFERENCES usuario(id);
ALTER TABLE pedido ADD COLUMN empacado_en  TIMESTAMPTZ;

-- Una orden puede ocupar VARIAS gavetas (posiciones) de su MISMA línea.
-- Se quita el UNIQUE(pedido_id); la regla "no partir entre estaciones" se valida en código.
ALTER TABLE posicion_orden DROP CONSTRAINT posicion_orden_pedido_id_key;
