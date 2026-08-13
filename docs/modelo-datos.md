# Modelo de datos — PickU (Cart Picking)

> DDL ejecutable: [`db/V1__init.sql`](../db/V1__init.sql). Este documento explica el
> *porqué* de cada tabla y las reglas de negocio que el esquema garantiza.

## Diagrama entidad-relación

```mermaid
erDiagram
    perfil ||--o{ usuario_perfil : "define"
    usuario ||--o{ usuario_perfil : "tiene"
    cliente ||--o{ pedido : "coloca"
    importacion_pedido ||--o{ pedido : "genera"
    producto ||--o| ubicacion_producto : "se ubica"
    producto ||--o{ pedido_detalle : "aparece en"
    estado_producto ||--o{ pedido_detalle : "clasifica"
    pedido ||--o{ pedido_detalle : "contiene"
    ola ||--o{ pedido : "agrupa"
    ola ||--o{ linea_sacado : "tiene"
    usuario ||--o{ ola : "matricula"
    linea_sacado ||--o{ posicion_orden : "aloja"
    linea_sacado ||--o{ linea_sacado : "espejo-de"
    escaner ||--o{ linea_sacado : "asignado a"
    usuario ||--o{ linea_sacado : "pesa en"
    pedido ||--|| posicion_orden : "ocupa"
    pedido_detalle ||--o{ movimiento_picking : "registra"
    linea_sacado ||--o{ movimiento_picking : "ocurre en"
    posicion_orden ||--o{ movimiento_picking : "deposita en"
    estado_producto ||--o{ movimiento_picking : "resulta en"
    usuario ||--o{ movimiento_picking : "ejecuta"
```

## Tablas por dominio

### Seguridad
| Tabla | Rol |
|---|---|
| `perfil` | Catálogo fijo: ADMIN, MATRICULADOR, PESADOR. |
| `usuario` | Credenciales (BCrypt), estado y **preferencia de tema** (CLARO/OSCURO/SISTEMA). |
| `usuario_perfil` | N:M — un usuario puede tener más de un perfil. |

### Catálogos
| Tabla | Rol |
|---|---|
| `cliente` | Clientes / empresas dueñas de las órdenes. |
| `producto` | SKU, **código de barras**, unidad, **peso_unitario_gr** y dimensiones (para el check-weighing). |
| `ubicacion_producto` | Dónde vive el producto en la estantería y su **secuencia_u** (orden del recorrido en U). Idéntica para BASE y ESPEJO. |
| `escaner` | Dispositivos pocket. `modelo` (ZEBRA_TC21/TC26/CAMARA) y `tipo_captura` (CAMARA/DATAWEDGE). |

### Estados (reportería)
| Tabla | Rol |
|---|---|
| `estado_producto` | Catálogo: PENDIENTE, PICKEADO, PARCIAL, FALTANTE, ANULADO. Referenciado por `pedido_detalle` y `movimiento_picking` → une fácil para reportes. |

### Pedidos
| Tabla | Rol |
|---|---|
| `importacion_pedido` | Cabecera de cada carga (EXCEL hoy / SERVICIO mañana / MANUAL). Guarda totales y errores. |
| `pedido` | La **orden** (numero_orden único). Se asigna a una `ola` al matricular. |
| `pedido_detalle` | Línea de la orden: producto, cantidad solicitada vs pickeada y **estado_producto**. |

### Picking
| Tabla | Rol |
|---|---|
| `ola` | Lote de picking. `metodo` = CART (hoy) / PICK_AND_PASS (futuro). |
| `linea_sacado` | **Estación física (2 estantes en U)**. `tipo` BASE/ESPEJO; un ESPEJO apunta a su BASE (`linea_origen_id`) y lo trabaja **otro pesador**. Lleva pesador y escáner asignados. |
| `posicion_orden` | **Matriculación**: casillero N ⇒ una orden. |
| `movimiento_picking` | **Traza** de cada saque: quién, cuándo, cuánto, peso esperado/físico y estado resultante. Fuente de toda la reportería. |

### Configuración
| Tabla | Rol |
|---|---|
| `configuracion` | Clave/valor: tema por defecto, peso habilitado, tolerancia %, máx. líneas, etc. |

## Reglas de negocio garantizadas por el esquema

1. **La orden nunca se parte** (regla de cart picking): `posicion_orden.pedido_id` es **único** → una orden vive en exactamente una estación/posición. La escala se logra con **líneas espejo**, cada una con su propio subconjunto de órdenes.
2. **Coherencia BASE/ESPEJO**: `CHECK ((tipo='ESPEJO') = (linea_origen_id IS NOT NULL))` → un espejo siempre referencia su base; una base nunca.
3. **Una posición, una orden por estación**: `UNIQUE (linea_sacado_id, numero_posicion)`.
4. **Estados normalizados**: los estados por producto son FK a `estado_producto`, no texto libre → reportes consistentes.
5. **Peso opcional**: `peso_unitario_gr` y los campos `peso_*` de `movimiento_picking` son nulos si el check-weighing está apagado (`configuracion.PESO_HABILITADO`).

## Derivación de estados (de abajo hacia arriba)

- **`pedido_detalle.estado_producto`** — lo fija el pesador al sacar cada producto:
  - `cantidad_pickeada = solicitada` → **PICKEADO**
  - `0 < pickeada < solicitada` → **PARCIAL**
  - falta stock físico → **FALTANTE**
  - línea cancelada → **ANULADO**
- **`pedido.estado`** — se deriva de sus detalles: todos finales OK → COMPLETADO; algunos pendientes → EN_PROCESO; mezcla con faltantes → PARCIAL.
- **`linea_sacado.estado`** — COMPLETADA cuando todas sus posiciones terminaron.
- **`ola.estado`** — COMPLETADA cuando todas sus líneas terminaron; CERRADA tras revisión.

Cada cambio se registra en `movimiento_picking`, así el estado actual es consultable y auditable sin perder el histórico.
