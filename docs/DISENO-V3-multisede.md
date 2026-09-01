# PickU — Diseño v3 (Multiempresa + Multisede)

> Origen: `docs/requerimiento II.txt` + `docs/respuestas.txt` (2026-08-26).
> **La v2 se descarta.** Este documento reemplaza a `DISENO-V2-multiempresa.md`.

---

## 0. Cambios respecto a la v2

| Tema | v2 | v3 |
|---|---|---|
| Niveles | Empresa | **Empresa → Sede** (multisede) |
| Admin | 1 por empresa | **SUPER_ADMIN** (sin empresa, crea empresas) + **ADMIN** por empresa |
| Config (líneas/pos/matrícula) | por empresa | **por SEDE** |
| Productos / Cajas / Usuarios | por empresa | **por EMPRESA** (igual) |
| Líneas | base/espejo por ola | **base + espejos idénticos** (config fija por sede, herencia) |
| Cajas | tabla propia | **producto tipo EMPAQUE** (con peso) |
| Asignación de pedidos | manual/automática con balanceo | **eliminada** — picking por escaneo de línea/factura |
| Ola | lote + pickeadores activos | **lote por sede, ABIERTA/CERRADA, admite anexos** |
| Picking | "mis pedidos asignados" | **escanear LÍNEA → FACTURA → PRODUCTOS** (con gating) |
| Pesaje | Σ pesos productos | **+ peso de la caja** |

---

## 1. Roles y alcance
- **SUPER_ADMIN:** no pertenece a ninguna empresa (sembrado en BD). CRUD de **empresas** y crea el **admin** de cada empresa. No opera.
- **ADMIN (empresa):** todo dentro de su empresa — sedes, usuarios, configuración, operación.
- **MATRICULADOR (opcional):** puede hacer configuración/matriculación (no obligatorio; lo puede hacer Admin/Pesador).
- **PICKEADOR:** hace el picking (app/web) escaneando línea → factura → productos.
- **PESADOR:** también hace **configuración** y **sube facturas**; y pesa/valida.

**Aislamiento:** cada usuario solo ve datos de su empresa. Dentro, lo operativo es por **sede** (Admin/Pesador **eligen sede**; el Pickeador la determina al **escanear la línea**).

---

## 2. Multisede
- **Por SEDE:** líneas, posiciones, matriculación, importaciones, **pedidos/facturas, olas, pesaje, auditoría**.
- **Por EMPRESA:** productos, cajas (producto EMPAQUE), usuarios.
- **Sesión:** Admin/Pesador seleccionan la **sede actual** (se envía en cada request, p. ej. header `X-Sede-Id`, validando que la sede pertenezca a su empresa).

---

## 3. Líneas base + espejo (herencia)
- Pantalla: un solo campo numérico **"¿cuántas líneas?"** → crea de la **1 a la n**.
- **Línea 1 = BASE**; las demás **ESPEJO** (`linea_base_id`).
- **Posiciones y matriculación** se guardan **solo en la base**; las espejo **heredan** por referencia → un cambio en la base **se replica automáticamente**.
- Cada línea (base y espejo) tiene su **código de barras** que codifica **empresa + sede + línea** (para el escaneo del pickeador).

---

## 4. Cajas = producto tipo EMPAQUE
- Se elimina la tabla `caja`. `producto` tiene `tipo` (**PRODUCTO** | **EMPAQUE**) y **peso**.
- Las cajas son productos `tipo=EMPAQUE`; el cálculo de caja elige entre ellas por volumen.

---

## 5. Carga de facturas + ola
- Admin/Pesador (en la sede actual) suben el **Excel** de facturas → se **genera la ola** (estado **ABIERTA**) y se calcula la **caja** de cada pedido.
- Se **imprime la picking list** de cada factura con un **código de barras** del número de factura.
- La ola **admite anexar** más facturas mientras esté **ABIERTA**; luego se puede **CERRAR** (corte de auditoría del día).

### 5.1 Cálculo de caja
`volumen_total = Σ(volumen_producto × cantidad)` → caja (producto EMPAQUE) más pequeña cuyo volumen ≥ total. Si ninguna alcanza: "sin caja".

---

## 6. Picking por escaneo (gating + anti-doble-pickeo)
Orden obligatorio en la app/web del pickeador:
1. 🔒 **Bloqueado** al iniciar.
2. Escanea **LÍNEA** → 🔓 se desbloquea; el sistema resuelve **empresa + sede + línea** (queda registrado que ese pickeador trabaja esa línea).
3. Escanea **FACTURA** → si **otro pickeador ya la tomó, se rechaza** (una factura = un pickeador, la completa entera; no se divide).
4. El wizard muestra **solo los productos matriculados** de esa factura con su **posición** en esa línea (interpretación A: líneas idénticas; los espejos permiten **trabajar en paralelo**).
5. Escanea cada **producto** para confirmar; **faltante** si aplica → pedido **INCOMPLETO**.

---

## 7. Pesaje
- `peso_esperado = Σ(peso_producto × cantidad_pickeada) + peso_caja`.
- Se compara con el **peso real** ingresado por el pesador → **OK / DIFERENCIA** (tolerancia %).
- Vista de **incompletos** (qué producto/cantidad falta y qué pickeador lo hizo).

---

## 8. Auditoría
Registra por acción: **empresa, sede, línea, usuario, rol, fecha/hora, pedido/factura, acción, estado anterior→nuevo, pickeador, pesador, faltantes, peso, resultado**.

---

## 9. Modelo de datos v3
```
empresa(id, nombre, activo)
sede(id, empresa_id, nombre, activo)

perfil(id, codigo)            -- SUPER_ADMIN, ADMIN, MATRICULADOR, PICKEADOR, PESADOR
usuario(id, empresa_id NULLABLE, username UNIQUE, password_hash, nombre, activo, tema_pref)
usuario_perfil(usuario_id, perfil_id)

producto(id, empresa_id, codigo_barras, nombre, tipo[PRODUCTO|EMPAQUE],
         peso_gr, alto_cm, ancho_cm, largo_cm, volumen_cm3, activo)     -- caja = tipo EMPAQUE

linea(id, sede_id, numero, tipo[BASE|ESPEJO], linea_base_id NULL,
      codigo_barras UNIQUE, activo)
posicion(id, linea_id, numero)                                          -- linea_id = BASE
matricula(id, posicion_id UNIQUE, producto_id)                          -- en la base; espejos heredan

estado_producto(id, codigo)   -- PENDIENTE, PICKEADO, FALTANTE, ...

importacion(id, sede_id, archivo, usuario_id, totales..., creado_en)
ola(id, sede_id, codigo, estado[ABIERTA|CERRADA], creado_en)
pedido(id, sede_id, ola_id, numero_factura, cliente, caja_producto_id NULL,
       volumen_total_cm3, estado, pickeador_id NULL, creado_en)         -- pickeador se fija al escanear
pedido_detalle(id, pedido_id, producto_id, cantidad, cantidad_pickeada, estado_producto_id)

pesaje(id, sede_id, pedido_id, peso_esperado_gr, peso_real_gr, resultado, pesador_id, creado_en)

auditoria(id, empresa_id, sede_id, linea_id, usuario_id, rol, fecha, pedido_id,
          accion, estado_anterior, estado_nuevo, pickeador_id, pesador_id,
          faltantes, peso, resultado_validacion)
```
Reglas: `usuario.empresa_id` nulo solo para SUPER_ADMIN. Config/operación acotada por **sede**. Espejos comparten el layout de la base (posiciones+matrícula).

---

## 10. Roadmap v3
| Fase | Contenido | Estado |
|---|---|---|
| **F1** | Super Admin + Empresas + **Sedes** + usuarios + roles + selector de sede | ✅ |
| **F2** | Config por sede: líneas **base/espejo (herencia)**, posiciones, matrícula; productos/cajas (EMPAQUE) por empresa | ✅ |
| **F3** | Carga de facturas por sede + ola (ABIERTA/anexos) + cálculo de caja + **picking list con barcode** | ✅ |
| **F4** | Picking por **escaneo** (línea → factura → productos) + gating + anti-doble-pickeo + faltantes | ✅ |
| **F5** | Pesaje (con peso de caja) + incompletos | ✅ |
| **F6** | Auditoría (empresa/sede/línea) | ✅ |

> Esquema **v3 reescrito** (no en producción). La **app Android** se rehace para el flujo de escaneo.

### Estado F1 (hecho)
- **Backend:** limpieza del código operativo v2; migración `V1__init_v3.sql` (perfil, empresa, sede, usuario nullable, usuario_perfil); entidad `Sede`; `EmpresaActual` null-safe + `SedeActual` (header `X-Sede-Id`); `DataSeeder` siembra SUPER_ADMIN + empresa demo (sede + admin); `EmpresaService`/`EmpresaController` (super admin), `SedeService`/`SedeController` (por empresa), usuarios null-safe. Compila (verificado con JDK 18, release 17).
- **Frontend:** `SedeService` + header `X-Sede-Id` en el interceptor; `empresas` (super admin: crea empresa+admin+sede), `sedes` (CRUD admin), selector de sede en el shell, nav por rol. Rutas operativas aparcadas para F2+. `ng build` de producción OK.
- **Credenciales por defecto (dev):** `superadmin`/`Super123*` (crea empresas) y `admin`/`Admin123*` (empresa demo "Empresa Demo", sede "Sede Central").

### Estado F2 (hecho)
- **Backend:** migración `V2__config_sede.sql` (producto, linea, posicion, matricula); entidades + enums `TipoProducto`/`TipoLinea`; `ProductoService` (CRUD + import Excel por empresa), `LineaService` (genera 1 base + espejos, código `LIN-{empresa}-{sede}-{numero}`, ajusta cantidad), `PosicionService` (posiciones de la base, bloquea reducir con matrícula), `MatriculaService` (producto↔posición de la base, hereda en espejos). Controllers `/api/config/{productos,lineas,posiciones,matriculas}` — líneas/posiciones/matrículas por **sede** (`X-Sede-Id`), productos por **empresa**. Compila (JDK 18/release 17).
- **Frontend:** tabs de Configuración reactivados; `lineas` (¿cuántas líneas? + ¿cuántas posiciones?), `productos` (CRUD + import Excel), `cajas` (productos EMPAQUE), `matriculacion` (asigna productos a posiciones de la base). Nav "Configuración" para ADMIN/MATRICULADOR/PESADOR. `ng build` OK.
- **Import Excel de productos:** columnas `codigo_barras, nombre, tipo, peso_gr, alto_cm, ancho_cm, largo_cm` (encabezados flexibles; upsert por código dentro de la empresa).

### Estado F3 (hecho)
- **Backend:** migración `V3__olas_pedidos.sql` (ola, pedido, pedido_detalle); enums de estado; `CajaCalculoService` (empaque más pequeño con volumen ≥ total), `FacturaImportService` (Excel→pedidos agrupados por factura + detalles + caja; rechaza factura con producto inexistente o duplicada por sede), `OlaService` (crear/listar/detalle/**cerrar**/importar; código auto `OLA-yyyyMMdd-HHmm`), `PedidoService` (listar/detalle con **posición** por matrícula/eliminar), `PickingListPdfService` (OpenPDF + **Code128** de la factura). Controllers `/api/olas` y `/api/pedidos` por **sede** (roles ADMIN/PESADOR). Compila.
- **Frontend:** página **Olas** (crear, cerrar, listar), importar facturas a ola ABIERTA, ver pedidos con caja/estado, detalle con posiciones, **imprimir picking list** (PDF en pestaña nueva), eliminar pedido PENDIENTE. Nav "Olas" para ADMIN/PESADOR. `ng build` OK.
- **Excel de facturas:** columnas `numero_factura, cliente, codigo_barras, cantidad` (encabezados flexibles; agrupa por factura).

### Estado F4 (hecho)
- **Backend:** `PickeadorService` + `/api/pickeador` (sin `X-Sede-Id`; la sede sale de la línea). Escanear **línea** (valida que pertenezca a la empresa del pickeador), escanear **factura** (anti-doble-pickeo: si otro la tomó se rechaza; si libre se asigna y pasa a EN_PROCESO), **wizard** con solo productos matriculados + posición (ordenados), **pick** por código de producto (incrementa, PICKEADO al completar), **faltante** → pedido INCOMPLETO. Estado del pedido recomputado sobre los ítems matriculados. Compila.
- **Frontend:** página **Mi picking** con pasos 1·Línea → 2·Factura → 3·Productos; escaneo por **cámara (ZXing)** o campo manual; tabla de avance con faltantes; banner de completo/incompleto; "siguiente factura" / "cambiar línea". Nav "Mi picking" para PICKEADOR/ADMIN; el selector de sede se oculta para pickeadores puros. `ng build` OK.

### Estado F5 (hecho)
- **Backend:** migración `V4__pesaje.sql`; entidad `Pesaje`; estado `PESADO`. `PesajeService`: pendientes = pedidos `PICKEADO` con **peso esperado = Σ(peso×cantidadPickeada) + peso de la caja**; `pesar` compara con el real → `OK`/`DIFERENCIA` según **tolerancia %** (`picku.pesaje.tolerancia-pct`, def. 2), crea el pesaje y deja el pedido `PESADO`; `incompletos` = pedidos `INCOMPLETO` con faltantes por producto (solicitada/pickeada/faltan) + pickeador. Controller `/api/pesaje` (por sede, roles ADMIN/PESADOR). Compila.
- **Frontend:** página **Pesaje** con pestañas **Pendientes** (peso esperado, ingresar real, resultado OK/DIFERENCIA con Δ) e **Incompletos** (faltantes + pickeador). Nav "Pesaje" para ADMIN/PESADOR. `ng build` OK.

### Estado F6 (hecho)
- **Backend:** migración `V5__auditoria.sql`; entidad `Auditoria` (columnas planas: empresa/sede/línea/usuario/rol/fecha/pedido/factura/acción/estados/pickeador/pesador/faltantes/peso/resultado). `AuditoriaService` (registrar + listar top 500 por empresa, filtro acción/sede). **Instrumentado:** `OlaService`→IMPORTACION, `PickeadorService`→TOMA_FACTURA/PICK(al completar producto)/FALTANTE, `PesajeService`→PESAJE. Controller `/api/auditoria` (rol ADMIN, por empresa). Compila.
- **Frontend:** página **Auditoría** (tabla fecha/usuario/rol/acción/factura/estado/detalle/peso, filtro por acción). Nav "Auditoría" solo ADMIN. `ng build` OK.

### 🎉 Web v3 completa (F1–F6).

### App Android (picku-pocket) — rehecha para v3
- **Flujo de escaneo** con Jetpack Compose + Navigation: `login → linea → factura → wizard/{id} → scan`.
- **Datos:** `Models` (LoginResponse con empresa nullable + perfiles, LineaScan, WizardResponse/WizardItem, PickRequest{pedidoId,codigo}, FaltanteRequest, PickResultado), `Api` (`/api/auth/login`, `/api/pickeador/{linea,factura,pedido/{id},pick,faltante}`), `Repository` (guarda `lineaActual`; login persiste sesión+perfiles), `Session` (empresa nullable + perfiles). Escáner **CameraX + ML Kit** (`ScanScreen`) sin cambios; devuelve el código por `savedStateHandle["barcode"]`.
- **Pantallas:** `LineaScreen` (🔒 bloqueado → escanear/teclear línea → desbloquea, con logout y toggle de tema), `FacturaScreen` (muestra empresa/sede/línea, escanear factura → wizard), `WizardScreen` (productos matriculados con posición, botón global "Escanear producto" que hace pick, "Faltante" por ítem, banner completa/incompleta, "siguiente factura"/"cambiar línea"). `PedidosScreen` (v2, "mis asignados") eliminada.
- **No build-verificada aquí** (el proyecto no trae `gradlew`/wrapper jar; se compila en **Android Studio**). `API_BASE_URL` = `http://10.0.2.2:8080/` (emulador → localhost del PC; dispositivo físico → IP LAN).

### ✅ PickU v3 COMPLETO (web F1–F6 + app Android).

### Ajustes posteriores (2026-08-31)
1. **Imprimir códigos de línea:** `LineaCodigosPdfService` + `GET /api/config/lineas/codigos.pdf` (Code128 por línea); botón **🖨️ Imprimir códigos** en Configuración → Líneas. En la app el pickeador escanea esa etiqueta (o teclea `LIN-<empresa>-<sede>-<n>`).
2. **Productos no matriculados sí aparecen** en el wizard con posición **s/p** (antes se ocultaban); el pick y el estado del pedido se calculan sobre **todas** las líneas.
3. **Deshacer pickeo:** `POST /api/pickeador/deshacer` (vuelve la línea a PENDIENTE) — disponible en cualquier momento salvo si el pedido ya está PESADO; botón **Deshacer** en web y app. Auditoría `DESHACER`.
4. **Cierre automático de ola:** cuando todas las facturas de la ola quedan pickeadas (ninguna PENDIENTE/EN_PROCESO), la ola pasa a CERRADA sola. Auditoría `OLA_CERRADA`.

### Ajustes posteriores (2, 2026-08-31)
5. **Ola cerrada = bloqueada:** con la ola CERRADA el pickeador no puede escanear factura, pickear, marcar faltante ni deshacer (`PickeadorService.validarOlaAbierta`). Solo el admin la reabre.
6. **Reabrir ola (ADMIN):** `POST /api/olas/{id}/reabrir` `{password, pedidoIds[]}` — re-confirma la **contraseña** del admin (`passwordEncoder.matches`), pone la ola ABIERTA y **reinicia a PENDIENTE** los pedidos elegidos (pickeador null, detalles en 0). Modal en la web con checkboxes + contraseña. Auditoría `OLA_REABIERTA`.
7. **Imprimir códigos de factura:** `GET /api/olas/{id}/facturas.pdf?cantidad=N` (`FacturaBarcodesPdfService`, Code128 del nº de factura, primeras N); en la web, campo "¿cuántas?" + botón 🖨️ Facturas.
8. **Un producto en una sola posición:** `MatriculaService` rechaza matricular un producto ya matriculado en otra posición; en la web el desplegable oculta los productos ya usados.

### Ajustes posteriores (3, 2026-08-31)
9. **Estado de pickeo del producto (`pickeable`):** migración `V6__producto_pickeable.sql` (`producto.pickeable` bool, def TRUE); checkbox "Se puede pickear" en Productos (+ columna en la tabla, + import Excel opcional). Un producto no pickeable: el pick lo rechaza, aparece atenuado como **NO PICKEABLE** en el wizard y **no cuenta** para completar el pedido (`PickeadorService.recomputarEstado` sobre los pickeables). WizardItem lleva `pickeable`.
10. **App Android verificada:** se **regeneró el wrapper de Gradle** que faltaba (`gradlew`/`gradlew.bat`/`gradle-wrapper.jar`, Gradle 8.9) y la app **compila** (`./gradlew :app:assembleDebug` → `app-debug.apk`, ~43 MB). Aplicado el flag `pickeable` en la app (WizardItem + WizardScreen muestra "no pickeable").

---

## 11. Decisiones confirmadas (respuestas.txt, 2026-08-26)
- [x] Interpretación **A** (líneas idénticas; espejos = paralelismo).
- [x] Código de línea **generado por el sistema** (codifica empresa+sede+línea).
- [x] Factura **anti-doble-pickeo**; un pickeador la completa entera.
- [x] "Bloqueo" = **gating** del pickeador hasta escanear la línea.
- [x] **Super Admin** por el mismo login (rol especial, sembrado).
- [x] Espejo por **herencia** (cambio en base se replica).
- [x] Ola **ABIERTA** admite **anexar** facturas; luego se **cierra**.
