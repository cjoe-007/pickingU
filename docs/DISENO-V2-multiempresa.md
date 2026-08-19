# PickU — Diseño v2 (Multiempresa) · Historial de requerimientos

> Origen: `docs/requerimiento.txt` + `bosquejos/bosquejo1.png` (Configuración) y
> `bosquejos/bosquejo2.png` (Carga de pedidos). Fecha: 2026-08-19.
> Este documento amplía `CONSIDERACIONES.md` (v1) y define la **v2**.

---

## 0. Qué cambia respecto a la v1 (resumen)

| Tema | v1 (actual) | v2 (nuevo) |
|---|---|---|
| Alcance | Una sola operación | **Multiempresa** (todo aislado por `empresa`) |
| Orden del proceso | Se cargaba Excel y de ahí salía todo | Primero **Configuración del almacén**, luego pedidos |
| Roles | Admin, Matriculador, Pesador (pickeaba), Empacador | Admin, Matriculador, **Pickeador**, **Pesador** |
| Matriculación | Orden ↔ posición (por ola) | **Producto ↔ posición** (ubicación física fija) |
| Líneas | `linea_sacado` BASE/ESPEJO por ola | `linea` + `posicion` como **configuración fija** |
| Cajas | No existían | **Cajas** con dimensiones + cálculo de caja por pedido |
| Asignación | Matricular órdenes a líneas | **Asignar pedidos a pickeadores** (manual/auto, balanceada) |
| Pocket | Lista simple | **Wizard** guiado (recorrido + escaneo) |
| Pesaje | Peso opcional en el pick | **Módulo de pesaje** (esperado vs real) |
| Auditoría | Traza básica | **Auditoría/trazabilidad** completa |

> El modelo v1 (`linea_sacado`, `posicion_orden` orden↔posición, líneas espejo) queda **obsoleto** y se reemplaza.

---

## 1. Multiempresa
- Tabla **`empresa`** (id, nombre, activo). Primera fila: **"Empresa 1"**.
- Todas las tablas operativas llevan **`empresa_id`**. Un usuario solo ve/gestiona datos de su empresa.
- Se pueden agregar empresas sin tocar la estructura.

## 2. Usuarios y roles
- Módulo de **administración de usuarios** (Admin: crear, editar, activar, desactivar).
- Perfiles: **ADMIN**, **MATRICULADOR**, **PICKEADOR**, **PESADOR**.
- Permisos según rol.

## 3. Configuración (antes de cargar pedidos) — bosquejo1
Módulo **Configuración**, con pantallas CRUD (Admin / Matriculador):
- **3.1 Nro. de líneas:** crear líneas de picking (rango 1..n; ej. 1..100).
- **3.2 Posiciones de líneas:** posiciones físicas por línea (1..n; una línea puede tener 1 sola).
- **3.3 Productos:** carga por **Excel** o **manual**. Campos: código/código de barras, nombre, **peso**, **alto**, **ancho**, **largo** → **volumen (cm³)**.
- **3.4 Matriculación de líneas:** elegir una línea y asignar **producto → posición** (ubicación física fija). Ej. Línea 1: Pos 1→Prod 1234, Pos 2→Prod 4567…
- **3.5 Cajas:** tipos de caja (Caja A/B/C) con **largo, ancho, alto** → **volumen**.

## 4. Carga de pedidos / facturas — bosquejo2
- Tras la configuración, Admin/Matriculador **sube el Excel** de facturas/pedidos.
- **4.1 Cálculo automático de caja:** por pedido, `volumen_total = Σ(volumen_producto × cantidad)`; se asigna la **caja más pequeña cuyo volumen ≥ volumen_total**. La caja queda asociada al pedido.
  - Ej. Factura I: 20·2 + 15·1 + 30·... = **65 cm³** → **Caja A (75 cm³)**.
  - Nota: inicial por volumen; luego se puede mejorar el algoritmo (forma/empaquetado real).

## 5. Ola y pickeadores activos
- Ola (ej. **Ola 001**) define **cuántos pickeadores están activos** (Pickeador 1..n).
- Esa info se usa para distribuir los pedidos.

## 6. Asignación de pedidos a pickeadores
- **6.1 Manual:** elegir pickeador + pedido. El sistema **controla el balance**: margen configurable (**default 10 productos**); alerta si el desequilibrio supera el margen y **sugiere** pickeadores con menos carga.
- **6.2 Automática:** distribuye equilibrando la **cantidad de productos**.
- **Regla dura:** un pedido/factura **no se divide** entre pickeadores (integridad del pedido). El algoritmo busca la mejor combinación respetando esto.

## 7. App del Pickeador (Pocket) — Wizard
- Muestra los pedidos asignados. Por pedido: nº factura, productos, cantidad, **ubicación (línea + posición)**, **caja asignada**.
- **7.1 Recorrido:** indica a dónde ir (Producto, Línea, Posición, Cantidad).
- **7.2 Escaneo:** al llegar, escanea el código de barras → confirma ubicación + producto + ingreso a la caja → avanza al siguiente producto/pedido.

## 8. Productos faltantes
- Opción **Faltante** si no se encuentra el producto. Se puede continuar con el resto.
- El pedido queda **INCOMPLETO**, registrando **qué producto y qué cantidad** faltó.
- Queda disponible para que el **Pesador** lo identifique.

## 9. Módulo de pesaje
- El **Pesador** ingresa en la web el **peso real** del pedido preparado.
- El sistema compara **peso esperado/calculado** vs **peso real** y muestra si coincide o hay diferencia.
- **9.1 Pedidos incompletos:** el pesador ve los pedidos marcados INCOMPLETO (qué falta, cantidad, qué pickeador lo hizo).

## 10. Auditoría y trazabilidad
Registrar por acción: **empresa, usuario, rol, fecha/hora, pedido, acción, estado anterior, estado nuevo, pickeador, pesador, faltantes, peso, resultado de validación**. Objetivo: saber qué pasó con cada pedido y quién hizo cada acción.

---

## 11. Modelo de datos v2 (propuesto)

```
empresa(id, nombre, activo, creado_en)

perfil(id, codigo)                 -- ADMIN, MATRICULADOR, PICKEADOR, PESADOR
usuario(id, empresa_id, username, password_hash, nombre, activo, tema_pref)
usuario_perfil(usuario_id, perfil_id)

-- Configuración
linea(id, empresa_id, numero, activo)
posicion(id, empresa_id, linea_id, numero)
producto(id, empresa_id, codigo_barras, nombre, peso_gr,
         alto_cm, ancho_cm, largo_cm, volumen_cm3, activo)
matricula(id, empresa_id, posicion_id UNIQUE, producto_id)   -- ubicación fija
caja(id, empresa_id, nombre, largo_cm, ancho_cm, alto_cm, volumen_cm3, activo)

-- Pedidos
importacion_pedido(id, empresa_id, archivo, usuario_id, totales..., creado_en)
pedido(id, empresa_id, numero_factura, cliente, caja_id, estado, creado_en)
       -- estado: PENDIENTE, ASIGNADO, EN_PICKING, COMPLETO, INCOMPLETO, PESADO
pedido_detalle(id, pedido_id, producto_id, cantidad, cantidad_pickeada, estado)
estado_producto(id, codigo)        -- PENDIENTE, PICKEADO, FALTANTE, ...

-- Ola / asignación
ola(id, empresa_id, codigo, estado, margen_desequilibrio DEFAULT 10, creado_en)
ola_pickeador(ola_id, usuario_id)                  -- pickeadores activos
asignacion(id, empresa_id, ola_id, pedido_id UNIQUE, pickeador_id)

-- Pesaje
pesaje(id, empresa_id, pedido_id, peso_esperado_gr, peso_real_gr,
       resultado, pesador_id, creado_en)           -- resultado: OK / DIFERENCIA

-- Auditoría
auditoria(id, empresa_id, usuario_id, rol, fecha, pedido_id, accion,
          estado_anterior, estado_nuevo, pickeador_id, pesador_id,
          faltantes, peso, resultado_validacion)
```

Reglas: `matricula.posicion_id` único (una posición, un producto) y `producto` con
ubicación única por empresa; `asignacion.pedido_id` único por ola (integridad del pedido);
volumen = `alto×ancho×largo` (cm³); peso en gramos.

---

## 12. Roadmap v2 por fases

| Fase | Contenido | Estado |
|---|---|---|
| **A** | Multiempresa + usuarios (empresa, perfiles nuevos, login por empresa, CRUD usuarios, seed Empresa 1 + admin) | ⬜ |
| **B** | Configuración: líneas, posiciones, productos (Excel+manual), matriculación producto↔posición, cajas | ⬜ |
| **C** | Carga de pedidos + cálculo automático de caja | ⬜ |
| **D** | Ola + pickeadores activos + asignación manual/automática con balanceo | ⬜ |
| **E** | Pocket del Pickeador: wizard (recorrido + escaneo + faltantes → INCOMPLETO) | ⬜ |
| **F** | Módulo de pesaje (esperado vs real) + pedidos incompletos | ⬜ |
| **G** | Auditoría / trazabilidad completa | ⬜ |

---

## 13. Decisiones (CONFIRMADAS 2026-08-19)
- [x] Roles: **ADMIN, MATRICULADOR, PICKEADOR, PESADOR**. **Empacador eliminado.**
- [x] Matriculación = **producto↔posición**; un producto **puede estar en varias posiciones** (gavetas contiguas). En BD: `matricula.posicion_id` único, `producto_id` NO único.
- [x] Login multiempresa: **un usuario pertenece a una empresa**; `username` **único global** (define la empresa).
- [x] **Reescritura a esquema v2** (no en producción). Migraciones v1 eliminadas; nueva `V1__init_v2.sql`.
- [x] Unidades: dimensiones **cm**, volumen **cm³** (estándar de cartonization; se muestran litros = cm³/1000 donde ayude), peso **gramos**.

## 14. Avance
- **Fase A (backend) — HECHO (scaffolded, sin build-verificar):** esquema v2 completo (Flyway `V1__init_v2.sql`), entidades `Empresa`/`Usuario`/`Perfil`, seed *Empresa 1* + admin, login por empresa (JWT devuelve empresa), **CRUD de usuarios** acotado a la empresa (`/api/usuarios`), gestión de empresas (`/api/empresas`). Se retiró todo el código v1 (olas/ordenes↔posición/empaque/reportes/notificaciones).
- **Fase A (frontend) — HECHO (scaffolded):** Angular reescrito a v2 — login por empresa, **shell** con menú por rol (Usuarios, Empresas, Mi cuenta) y nombre de empresa, **CRUD de Usuarios** (crear/editar/activar/desactivar + roles), **Empresas** (listar/crear), **Mi cuenta** (cambiar contraseña). Se borraron las páginas v1.
- **Contraseñas:** cambio propio `POST /api/auth/cambiar-password` (usuario logueado); **restablecer** = el Admin edita el usuario y pone nueva clave. *Forgot-password por email queda para cuando haya SMTP.*
- **Fase B (backend) — HECHO (scaffolded):** módulo **Configuración** completo en API. Entidades Linea/Posicion/Producto/Matricula/Caja; servicios y controllers CRUD acotados a la empresa (helper `EmpresaActual`):
  - `/api/config/lineas` (listar, crear, **/generar** 1..N, borrar) y `/{lineaId}/posiciones` (+ /generar, borrar en `/posiciones/{id}`).
  - `/api/config/productos` (CRUD + **/importar** Excel: `CodigoBarras|Nombre|Peso|Alto|Ancho|Largo`, calcula `volumen = alto×ancho×largo`).
  - `/api/config/matriculas` (listar por `?lineaId=`, asignar producto↔posición, borrar).
  - `/api/config/cajas` (CRUD; `volumen = largo×ancho×alto`).
- **Fase B (frontend) — HECHO (scaffolded):** sección **Configuración** en el menú (Admin/Matriculador) con sub-nav y 4 pantallas: **Líneas y posiciones** (crear/generar), **Productos** (CRUD + carga Excel + volumen), **Matriculación** (elegir línea → asignar producto↔posición), **Cajas** (CRUD + volumen). ApiService y modelos v2 ampliados.
- **Fase C — HECHO (scaffolded):** carga de **pedidos/facturas** por Excel (`Factura·Cliente·CodProducto·Cantidad`; el producto debe existir) + **cálculo automático de caja** (Σ vol×cant → caja más pequeña que alcanza; si ninguna alcanza, «sin caja»). Backend: entidades Pedido/PedidoDetalle/ImportacionPedido/EstadoProducto, `CajaCalculoService`, `PedidoImportService`, `PedidoService`, `PedidoController` (`/api/pedidos`: listar, detalle, importar, borrar). Frontend: página **Pedidos** (importar + tabla + detalle) en el menú. Ejemplos: `ejemplos/productos-ejemplo.xlsx` y `ejemplos/pedidos-ejemplo.xlsx`.
- **Fase D — HECHO (scaffolded):** olas + pickeadores activos + asignación. Backend: entidades Ola (con `ola_pickeador` ManyToMany) y Asignacion; `OlaService` con **asignación manual** (valida pickeador activo, pedido no asignado; devuelve alerta si el desequilibrio de unidades supera el margen + pickeadores sugeridos) y **automática** (least-loaded / LPT: pendientes ordenados por unidades desc → al pickeador con menos carga; no divide facturas); `OlaController` `/api/olas` (crear, listar, detalle, `/{id}/pickeadores`, `/pendientes`, `/{id}/asignar`, `/{id}/asignar-automatico`, DELETE asignación). Frontend: página **Olas** (crear, elegir pickeadores activos, ver cargas, asignar manual/auto con alerta, quitar) + link/ruta.
- **Aviso de desequilibrio = solo advertencia (no bloquea):** confirmado. `asignarManual` crea la asignación y luego devuelve la alerta como mensaje; la UI la muestra en ámbar con los pickeadores sugeridos. Reasignar siempre funciona.
- **Fase E (backend) — HECHO (scaffolded):** wizard del pickeador. `PickeadorController` `/api/pickeador`: `GET /pedidos` (mis pedidos asignados), `GET /pedidos/{id}/items` (recorrido ordenado por línea/posición con ubicación y estado), `POST /pick` (escaneo confirma: valida código = producto → PICKEADO), `POST /faltante` (marca FALTANTE → pedido **INCOMPLETO**). Deriva estado del pedido (COMPLETO/INCOMPLETO/EN_PICKING). Ubicación desde `matricula` (línea+posición, primera por orden).
- **Fase E (app Android) — HECHO (scaffolded):** pocket rehecho a v2. Se quitaron notificaciones/WorkManager y pantallas v1. Data layer v2 (Models/Api/Repository/Session con empresa). Pantallas: **Login** (Pickeador), **Mis pedidos** (asignados), **Wizard de picking** (guía item por item: producto, **ubicación línea·posición**, cantidad; botón Escanear con cámara+ML Kit → `pick` valida código; botón **Faltante** → `faltante`; avance N/N; al terminar muestra COMPLETO/INCOMPLETO). `API_BASE_URL` sigue en app/build.gradle.kts (emulador 10.0.2.2 / IP LAN dispositivo).
- **Fase F — HECHO (scaffolded):** pesaje. Backend: entidad `Pesaje`, `PesajeService` (peso esperado = Σ peso×cantidad_pickeada; compara vs real con tolerancia 2% → OK/DIFERENCIA; al pesar el pedido pasa a **PESADO**; lista **incompletos** con faltantes + pickeador), `PesajeController` `/api/pesaje` (`/pendientes`, `/incompletos`, POST pesar) rol ADMIN/PESADOR. Frontend: página **Pesaje** (pendientes con peso esperado + ingresar peso real → resultado OK/DIFERENCIA; y lista de pedidos incompletos con sus faltantes) + link (ADMIN/PESADOR) y ruta.
- **Pickeador por navegador (extra para pruebas):** página web **Mi picking** (rol PICKEADOR/ADMIN) con el mismo wizard, campo para teclear/escanear el código y **cámara** (`BarcodeDetector` nativo; requiere localhost/HTTPS). Así cualquiera prueba el flujo desde el browser.
- **Fase G — HECHO (scaffolded):** auditoría/trazabilidad. Entidad `Auditoria` (ids planos), `AuditoriaService.registrar(...)` + `listar(empresa, accion?, pedidoId?)`; instrumentados **ASIGNACION** (OlaService), **PICK/FALTANTE** (PickeadorService), **PESAJE** (PesajeService) con estado anterior/nuevo, pickeador/pesador, faltantes, peso y resultado. `AuditoriaController` `/api/auditoria` + página web **Auditoría** (filtros por acción/pedido).
- **✅ v2 COMPLETA (Fases A–G).** Pendiente transversal: **build-verificar** (Docker + Android Studio) y afinar detalles del primer build.
