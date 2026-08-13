# PickU — Documento de consideraciones

> **Propósito:** memoria viva del proyecto. Si cierro y retomo, aquí está *qué se
> decidió, por qué y en qué punto vamos*. Se actualiza en cada avance.
>
> **Última actualización:** 2026-08-13 · **Fase actual:** 4 (derivación de estados, reportería, capacidad de gaveta, EMPACADOR + lista de empaque PDF — scaffolded).

---

## 1. Qué es PickU

Sistema de **Picking de bodega** con método **Cart Picking**, diseñado desde la BD
para habilitar **Pick & Pass / Zone Picking** más adelante sin rehacer el modelo.

Consta de **dos aplicaciones**:
- **PickU Console** — web de administración y matriculación (Java + Spring + front SPA).
- **PickU Go** — app pocket Android para el pesador (escaneo y saque de productos).

### Marca (propuesta, por confirmar)
- Nombre de la suite: **PickU** (juega con la **U** del recorrido y con "pick you").
- Logo: una **U** estilizada que también es la silueta de un carro/canasta, con punto de escaneo. *(SVG claro/oscuro pendiente de generar.)*

---

## 2. Glosario de dominio (¡clave para no confundirse!)

| Término | Significado en PickU |
|---|---|
| **Pedido / Orden** | Lo que pide un cliente (cabecera + líneas de producto). Se importa. |
| **Ola** | Lote de órdenes que se pickean juntas. |
| **Línea de sacado** | **Estación física = 2 estantes** con todos los productos de las órdenes, dispuestos para recorrer una **U**. La trabaja **un** pesador. |
| **Línea espejo** | **Réplica idéntica** de una línea de sacado (mismos productos, misma ubicación). El matriculador la **habilita cuando hay mucho volumen** y entra **otro** pesador en paralelo. |
| **Matriculación** | Asignar cada **posición/casillero** de una estación a una **orden** (posición 1 = orden X, 2 = orden Y…). |
| **Pesador** | Quien **pickea** (saca) los productos con la pocket. Opcionalmente valida por peso. |
| **Matriculador** | Arma la ola, decide cuántas líneas se trabajan, matricula y habilita espejos. |
| **Check-weighing** | Validación de calidad por peso (esperado vs balanza). **No es parte de cart picking**, es un añadido opcional. |

---

## 3. Decisiones tomadas (bitácora)

| # | Decisión | Motivo |
|---|---|---|
| D1 | **Método = Cart Picking** ahora; BD lista para Pick & Pass después. | Requerimiento del cliente. |
| D2 | **La orden nunca se parte** entre estaciones. La escala se hace con **líneas espejo** (cada estación toma un subconjunto **distinto** de órdenes) — opción **A**. | Es la forma canónica de cart picking; partir la orden obligaría a un paso de consolidación (propio de zone picking). |
| D3 | Asignación de órdenes a líneas: **manual por el matriculador** en la v1. | Simple y suficiente; luego se puede automatizar el *batching* sin tocar el modelo. |
| D4 | **Pesaje = opcional y configurable**, por fases. Fase 1: escanear + confirmar cantidad. Fase 2: check-weighing (primero peso tecleado, luego balanza conectada), con **tolerancia %**. | El pesaje no es parte del método cart picking; es control de calidad acoplable. No debe bloquear el MVP. |
| D5 | **Carga de pedidos: Excel** al inicio, **servicio/integración** después. Se crea abstracción `FuentePedidos`. | Requerimiento; evita reescritura futura. |
| D6 | **Estados por producto** en tabla catálogo `estado_producto` (FK), no texto libre. | Reportería consistente. |
| D7 | **Seed inicial**: perfiles (ADMIN/MATRICULADOR/PESADOR) + usuario **admin** con acceso total. | Requerimiento. |
| D8 | **Tema claro/oscuro** en web y app, con preferencia por usuario. | Requerimiento. |
| D9 | **Escaneo**: cámara (CameraX + ML Kit) ahora; **DataWedge** (Zebra TC21/TC26) después, tras una interfaz `ScannerProvider`. | No hay equipos Zebra aún. |

| D10 | **Solo Cart Picking**; Pick & Pass **descartado** (no se construye). | Confirmado por el cliente + video Yanbal Ecuador (2026-08-13). |
| D11 | **Proceso 100% manual**: sin bandas transportadoras, sin escaneo automático (túneles), sin poly-pack. El pesador escanea a mano. | Requerimiento del cliente. |
| D12 | **Gavetas** en flow racks con **capacidad física** (ej. no caben 40 perfumes) → se registrará capacidad y se avisará al matricular; una orden puede ocupar varias gavetas de su misma línea. | Realidad del dominio (Yanbal: perfumes/cosméticos). |
| D13 | **Stock** lo maneja otro sistema (ERP); PickU NO controla inventario por ahora, con gancho en `movimiento_picking` para el futuro. | El cliente ya tiene sistema de stock. |
| D14 | **Estación de empaque separada**: se prevé un rol/perfil **EMPACADOR** (persona distinta del pesador) que verifica/pesa y **cierra** la orden. (Tentativo: el cliente aún no lo tiene 100% definido.) | Respuesta del cliente sobre el video. |
| D15 | **Lista de empaque en PDF** (no ZPL), tamaño **4x6"** — se imprime con el driver de **cualquier** impresora (Zebra ZD421D u otra) sin atarse a un modelo. Genera el backend (lib Java, p.ej. **OpenPDF** con barcode Code128). Contenido: orden, cliente, fecha, ola/línea, bulto X de Y, peso, código de barras de la orden y detalle SKU/desc/cant. | El cliente prefiere PDF para no depender de la impresora. |

> **Dominio real:** Yanbal Ecuador — cosméticos/perfumes/bisutería, ítems pequeños en gavetas. El pesador **camina con un carro** con las cajas de orden, saca de gavetas con lector de mano, y al final **pesa/verifica/rotula**.

*(Dudas abiertas al final del documento.)*

---

## 4. Roles y permisos

| Acción | Admin | Matriculador | Pesador |
|---|:--:|:--:|:--:|
| Gestionar usuarios / perfiles | ✅ | ❌ | ❌ |
| Configurar líneas (máx 50), habilitar, asignar escáneres | ✅ | ❌ | ❌ |
| Importar pedidos (Excel) | ✅ | ✅ | ❌ |
| Crear ola, matricular, habilitar espejos | ✅ | ✅ | ❌ |
| Pickear/escanear en pocket, marcar estados | ✅ | ❌ | ✅ |
| Reportes | ✅ | ✅ | ❌ |
| Configuración general (tema, tolerancia peso) | ✅ | ❌ | ❌ |

**Admin sembrado al inicio** → `admin / Admin123*` (forzar cambio al primer login).

---

## 5. Arquitectura

```
┌──────────────┐  REST/JSON + JWT   ┌───────────────┐
│ PickU Console│ ─────────────────▶ │  Spring Boot  │ ─▶ PostgreSQL
│  (SPA web)   │                    │   (API REST)  │
└──────────────┘                    └───────────────┘
        ▲                                   ▲
        │  PickU Go (Android)  REST + offline│
        └────────────────────────────────────┘
      docker-compose:  postgres + api + web (Nginx)
```

- **Backend:** Spring Boot 3 · Java 21 · Spring Web · Spring Security + **JWT** · Spring Data JPA · **Flyway** (migraciones + seed) · Postgres.
- **Web (SPA):** **Angular** (recomendado; TypeScript/DI afín al perfil Java). *Pendiente confirmar vs React.*
- **Pocket:** Android **Kotlin** · CameraX + ML Kit (hoy) / DataWedge (después) tras `ScannerProvider` · Room (offline) · DataStore (tema).
- **Infra:** `docker-compose` (postgres, api, web). La APK se compila aparte.

### Estructura de repos
```
picku-web/      backend (Spring+Flyway) + frontend (Angular) + docker-compose.yml
picku-pocket/   app Android (Kotlin)
```
> Estado actual del disco: en `picking/` están `db/V1__init.sql`, `docs/modelo-datos.md`,
> `CONSIDERACIONES.md` y `bosquejos/`. Al iniciar la Fase 1 se crea el árbol de repos.

---

## 6. Modelo de datos

Detalle completo y diagrama ER: [`docs/modelo-datos.md`](docs/modelo-datos.md).
DDL ejecutable: [`db/V1__init.sql`](db/V1__init.sql).

Tablas núcleo: `usuario`, `perfil`, `usuario_perfil`, `cliente`, `producto`,
`ubicacion_producto`, `escaner`, `estado_producto`, `importacion_pedido`, `pedido`,
`pedido_detalle`, `ola`, `linea_sacado`, `posicion_orden`, `movimiento_picking`,
`configuracion`.

Reglas garantizadas por el esquema: orden no partida (`posicion_orden.pedido_id` único),
coherencia BASE/ESPEJO (CHECK), estados normalizados por FK, peso opcional.

---

## 7. Estados y su derivación

Estados por producto: **PENDIENTE · PICKEADO · PARCIAL · FALTANTE · ANULADO**.

- El pesador fija el estado del `pedido_detalle` al sacar cada producto.
- El estado del **pedido**, la **línea** y la **ola** se **derivan** hacia arriba.
- Cada saque queda registrado en `movimiento_picking` (traza para reportes).

---

## 8. Flujos operativos

### Matriculador (web)
1. Importa pedidos (Excel).
2. Crea una **ola** y selecciona las órdenes.
3. Define **cuántas líneas** se trabajan y **matricula** (posición ⇒ orden).
4. Si hay mucho volumen, **habilita líneas espejo** (otro pesador en paralelo).
5. Asigna pesador/escáner a cada línea y libera la ola.

### Pesador (pocket)
1. Login → recibe su(s) línea(s) asignada(s).
2. Recorre la **U**; por cada producto: **escanea código de barras**.
3. El sistema muestra cantidad a sacar (y, si aplica, peso esperado).
4. Saca la cantidad → confirma. (Opcional: **balanza** valida el peso con tolerancia.)
5. Marca **PICKEADO / PARCIAL / FALTANTE** según corresponda.
6. Trabaja offline si no hay red; sincroniza al reconectar.

---

## 9. Escaneo — cámara ahora, Zebra después

Interfaz común para no acoplar la app al hardware:
```
interface ScannerProvider {
    fun start(onBarcode: (String) -> Unit)
    fun stop()
}
```
- **CameraScannerProvider** — CameraX + ML Kit (funciona sin equipo Zebra).
- **DataWedgeScannerProvider** — recibe el scan de la TC21/TC26 vía *intents*.

Se elige la implementación por configuración del dispositivo (`escaner.tipo_captura`).

---

## 10. Tema claro / oscuro
- **Web:** CSS variables + toggle; preferencia guardada en `usuario.tema_pref`.
- **Pocket:** tema **DayNight** (Material 3) + DataStore.
- Valor por defecto global en `configuracion.TEMA_DEFAULT`.

---

## 11. Importación de pedidos
- **Hoy (Excel):** `ExcelFuentePedidos` parsea columnas `Cod / Orden / Cod producto / Nombre / Cantidad`, valida y registra en `importacion_pedido` (+ errores por fila).
- **Mañana (servicio):** `ServicioFuentePedidos` implementa la misma interfaz `FuentePedidos`; el resto del flujo no cambia.

---

## 12. Reportería
Fuente: `movimiento_picking` + `pedido_detalle` + `estado_producto`. Reportes previstos:
- Productos por estado (PICKEADO/FALTANTE/…), por ola / línea / pesador.
- Productividad por pesador (unidades/hora).
- Faltantes por producto y por orden.
- Órdenes completas vs parciales.
- Discrepancias de peso (cuando el check-weighing esté activo).

Exportables a **PDF/Excel** (JasperReports / Apache POI) — Fase 4.

---

## 13. Seguridad
- **JWT** (access + refresh). Passwords con **BCrypt**.
- Autorización por perfil (roles Spring Security).
- Admin sembrado por el backend en el primer arranque (hash BCrypt válido).

---

## 14. Roadmap por fases

| Fase | Contenido | Estado |
|---|---|---|
| 0 | Análisis, glosario, decisiones, modelo de datos, marca | ✅ **Hecho** |
| 1 | Backend base: entidades JPA, Flyway (V1), seguridad JWT, seed admin, Docker | ✅ **Hecho** |
| 2 | Web Matriculador: importar Excel, crear ola, matricular, habilitar espejos | 🟡 **Scaffolded** (falta build-verificar) |
| 3 | Pocket Pesador: login, recibir línea, escanear (cámara), estados, **notificación al asignar** | 🟡 **Scaffolded** (offline y FCM pendientes) |
| 4 | Derivación de estados + reportería PDF/Excel + capacidad de gaveta + EMPACADOR + lista de empaque PDF | 🟡 **Scaffolded** (falta build-verificar) |
| 5 | Pick & Pass + DataWedge (Zebra) + check-weighing con balanza + **FCM push** | ⬜ |

**Notificaciones (Fase 3):** al asignar un pesador a una línea (`POST /api/olas/{id}/lineas/{lineaId}/pesador`) el backend crea una `notificacion` en BD. La pocket la consulta con WorkManager (polling cada 15 min) y lanza notificación local. El **push real (FCM)** se enchufa después en `NotificacionService.crear` sin tocar a los llamadores. Tablas nuevas: `notificacion` (Flyway **V2**).

---

## 15. Dudas / pendientes abiertos
- [x] Nombre/logo **PickU** + SVG claro/oscuro → hechos (`brand/`).
- [x] **Framework web** → **Angular** (decidido).
- [ ] **Build-verificar** Fase 2 (backend + Angular) — requiere Docker corriendo.
- [ ] Formato exacto del **Excel** de pedidos. Asunción actual: fila 1 cabecera; columnas `Orden · CodProducto · Nombre · Cantidad`. Confirmar/ajustar.
- [ ] ¿La ola agrupa varias **facturas/clientes**? Hoy `pedido` no exige cliente; el importador no lee cliente aún.
- [ ] ¿La **balanza** será real (integración) o peso tecleado en Fase 2?
- [ ] Definir **códigos de ola** y numeración de líneas/posiciones (¿reinician por ola?).
- [ ] Reglas finas de **derivación** de estado de `ola`/`pedido` (cierre y revisión).

---

## 16. Cómo retomar el proyecto
1. Leer este archivo (secciones 2, 3 y 15).
2. Revisar `docs/modelo-datos.md` y `db/V1__init.sql`.
3. Continuar por la **fase marcada como "Siguiente"** en la sección 14.
