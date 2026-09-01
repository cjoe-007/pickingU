-- PickU v3 — Estado de pickeo del producto.
-- pickeable = TRUE: el pickeador puede pickearlo; FALSE: no se pickea.
ALTER TABLE producto ADD COLUMN pickeable BOOLEAN NOT NULL DEFAULT TRUE;
