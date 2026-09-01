# PickU — Manual de usuario (v3)

Sistema de **Picking** multiempresa y multisede. Consta de una **aplicación web**
(administración y operación) y una **app Android** (pickeador en piso).

> Versión del documento: v3 · Basado en el diseño `docs/DISENO-V3-multisede.md`.

---

## 1. ¿Qué es PickU y cómo se usa?

PickU organiza la preparación de pedidos de un almacén:

1. Se **configura** el almacén (sedes, líneas, posiciones, productos y cajas).
2. Se **matriculan** los productos (cada producto tiene una posición fija en la línea).
3. Se **cargan las facturas** del día (Excel) → se agrupan en una **ola** y se calcula la **caja** de cada pedido.
4. El **pickeador** recoge los productos guiándose por **escaneo** (línea → factura → productos).
5. El **pesador** verifica cada pedido comparando el **peso real** con el **peso esperado**.
6. Todo queda registrado en la **auditoría**.

### Acceso
| Qué | URL / dato |
|---|---|
| Aplicación web | `http://localhost:4200` |
| API (backend) | `http://localhost:8080` |
| App Android (emulador) | apunta a `http://10.0.2.2:8080` |
| App Android (celular físico) | usar la IP LAN del PC, p. ej. `http://192.168.1.x:8080` |

### Usuarios por defecto (ambiente de prueba)
| Usuario | Contraseña | Rol |
|---|---|---|
| `superadmin` | `Super123*` | Super Administrador (crea empresas) |
| `admin` | `Admin123*` | Administrador de la "Empresa Demo" (sede "Sede Central") |

> **Cambia estas contraseñas** después del primer ingreso (menú **Mi cuenta**).

---

## 2. Conceptos clave

- **Empresa:** cada cliente del sistema. Sus datos están aislados de otras empresas.
- **Sede:** un almacén de la empresa. **Lo operativo es por sede**: líneas, posiciones, matrícula, facturas, olas, pesaje y auditoría. Los **productos, cajas y usuarios** son **por empresa** (compartidos entre sedes).
- **Línea de sacado:** pasillo de recogida. La **primera es la BASE** y las demás son **ESPEJO**: son idénticas (heredan las posiciones y la matrícula de la base). Sirven para trabajar **en paralelo** (varios pickeadores, misma configuración). Cada línea tiene su **código de barras**.
- **Posición:** ubicación numerada dentro de la línea (se definen sobre la base).
- **Producto:** artículo con código de barras, peso y dimensiones.
- **Caja = producto tipo EMPAQUE:** las cajas son productos especiales (tipo *EMPAQUE*) con peso y volumen; definen la capacidad para empacar.
- **Matrícula:** asignación **producto → posición** (dónde vive físicamente cada producto).
- **Factura / Pedido:** una factura es un pedido a preparar. **Una factura = un pickeador** (la completa entera).
- **Ola:** lote de facturas de una sede. Mientras está **ABIERTA** admite anexar más facturas; luego se **CIERRA** (corte del día).

### Estados de un pedido
`PENDIENTE` → `EN_PROCESO` (alguien lo tomó) → `PICKEADO` (recogido completo) o `INCOMPLETO` (con faltantes) → `PESADO` (verificado en balanza).

---

## 3. Roles y qué puede hacer cada uno

| Rol | Qué hace |
|---|---|
| **SUPER_ADMIN** | No pertenece a ninguna empresa. **Crea empresas** y el administrador de cada una. No opera. |
| **ADMIN** | Todo dentro de su empresa: sedes, usuarios, configuración, carga de facturas, pesaje, auditoría. |
| **MATRICULADOR** | Configuración y matriculación (opcional; también lo puede hacer el Admin o el Pesador). |
| **PICKEADOR** | Hace el **picking** por escaneo (web o app). |
| **PESADOR** | Configura, **sube facturas**, y **pesa/valida** los pedidos. |

### Menú visible según el rol (web)
- **SUPER_ADMIN:** Empresas · Mi cuenta.
- **ADMIN:** Sedes · Configuración · Olas · Mi picking · Pesaje · Usuarios · Auditoría · Mi cuenta (+ selector de sede).
- **MATRICULADOR:** Configuración · Usuarios · Mi cuenta (+ selector de sede).
- **PESADOR:** Configuración · Olas · Pesaje · Mi cuenta (+ selector de sede).
- **PICKEADOR:** Mi picking · Mi cuenta.

---

## 4. Ingreso, cuenta y sede actual

### Iniciar sesión
1. Abre `http://localhost:4200`.
2. Ingresa usuario y contraseña.

### Mi cuenta
- Cambiar la propia contraseña.
- Cambiar el **tema** (claro / oscuro) con el botón de la barra superior.

### Selector de sede (Admin / Pesador / Matriculador)
En la barra superior hay un **desplegable de sede**. **Todo lo operativo se aplica a la sede elegida.** Si no ves líneas, facturas o pesajes, revisa que tengas seleccionada la sede correcta.

> El **PICKEADOR no elige sede**: la determina automáticamente al **escanear la línea**.

---

## 5. Super Administrador — crear empresas

Menú **Empresas** (solo `superadmin`).

1. Completa **Nombre de la empresa**, **usuario admin**, **nombre del admin** y **contraseña del admin**. Opcional: **sede inicial**.
2. Pulsa **Crear empresa**. Se crea la empresa y su primer administrador (y la sede, si la indicaste).
3. En la tabla puedes **activar / desactivar** empresas.

Entrega al administrador de la empresa su usuario y contraseña para que continúe.

---

## 6. Administrador — sedes y usuarios

### Sedes (menú **Sedes**)
- Crear sedes (nombre) y activarlas/desactivarlas.
- Cada sede tendrá su propia configuración de líneas, olas y pesaje.

### Usuarios (menú **Usuarios**)
- Crear usuarios de la empresa con uno o más roles (ADMIN, MATRICULADOR, PICKEADOR, PESADOR).
- Editar, cambiar contraseña, activar/desactivar.
- *No* se puede asignar el rol SUPER_ADMIN desde aquí.

---

## 7. Configuración del almacén (menú **Configuración**)

> Recuerda elegir la **sede** en la barra superior antes de configurar líneas/posiciones/matrícula.

La configuración tiene 4 pestañas:

### 7.1 Líneas y posiciones
- **¿Cuántas líneas tiene la sede?** Escribe el número y pulsa **Aplicar**:
  - Crea **1 línea BASE + (n−1) espejos** idénticos.
  - Si aumentas el número, agrega espejos; si lo reduces, quita los espejos sobrantes (nunca toca la base).
  - Cada línea recibe un **código de barras** con el formato `LIN-<empresa>-<sede>-<número>`.
  - Con el botón **🖨️ Imprimir códigos** generas un **PDF** con el barcode (Code128) de cada línea; imprímelo y **pega cada etiqueta en su pasillo** para que el pickeador la escanee.
- **¿Cuántas posiciones tiene la línea?** Define las posiciones sobre la **base**; valen para todas las líneas de la sede.
  - No se puede reducir por debajo de posiciones que ya tengan matrícula (quita la matrícula primero).

### 7.2 Productos
Productos de la empresa (compartidos por todas las sedes).
- Alta/edición manual: **código de barras, nombre, peso (g), alto/ancho/largo (cm)**. El **volumen** se calcula solo.
- **Se puede pickear** (checkbox): si está marcado, el producto se puede pickear; si lo desmarcas, el pickeador **no** podrá escanearlo y ese producto **no cuenta** para completar la factura. Por defecto viene marcado.
- **Importar Excel** (botón *Importar Excel*). Columnas admitidas (encabezados flexibles):
  `codigo_barras, nombre, tipo, peso_gr, alto_cm, ancho_cm, largo_cm` y, opcional, `pickeable` (sí/no).
  El `tipo` puede ser `PRODUCTO` o `EMPAQUE`. Se hace *upsert* por código dentro de la empresa.

### 7.3 Matriculación
- Asigna un **producto a cada posición** de la línea base.
- **Un producto vive en una sola posición:** si ya está matriculado, no aparece en la lista para elegir en otra posición. Para moverlo, primero **quítalo** de su posición actual.
- Los **espejos heredan** automáticamente estas matrículas.
- Puedes quitar una matrícula para liberar la posición.

### 7.4 Cajas (empaques)
- Las cajas son productos **tipo EMPAQUE**: su **peso** suma al pesaje y su **volumen** define la capacidad.
- Alta/edición igual que un producto (código, nombre, peso, dimensiones).

**Orden recomendado de configuración:** Líneas → Posiciones → Productos → Cajas → Matriculación.

---

## 8. Cargar facturas y olas (menú **Olas** — Admin / Pesador)

> Elige primero la **sede** en la barra superior.

1. Pulsa **+ Nueva** para crear una **ola** (queda **ABIERTA**; el código se genera solo, tipo `OLA-20260828-1030`).
2. Con la ola seleccionada, pulsa **Importar facturas** y elige el Excel. Columnas admitidas:
   `numero_factura, cliente, codigo_barras, cantidad` (encabezados flexibles; se agrupan las líneas por factura).
   - Cada factura se convierte en un **pedido** con sus productos.
   - Se calcula la **caja** de cada pedido: la caja (EMPAQUE) más pequeña cuyo volumen alcance el total. Si ninguna alcanza, se marca *sin caja*.
   - Facturas repetidas o con productos inexistentes se **rechazan** y se listan en el resultado.
3. Puedes **anexar más facturas** mientras la ola esté ABIERTA (repite el paso 2).
4. Por cada pedido puedes:
   - **Ver** el detalle (productos y su posición).
   - **Imprimir** la *picking list* (PDF con **código de barras Code128** del número de factura).
   - **Eliminar** el pedido (solo si está PENDIENTE y la ola ABIERTA).
5. **Imprimir códigos de factura para los pickeadores:** en la barra de la ola, escribe **cuántas** facturas quieres y pulsa **🖨️ Facturas** → genera un PDF con ese número de **códigos de barras de factura** (Code128), para recortar y entregar.
6. Cuando termina el día, pulsa **Cerrar ola** (corte para auditoría). Una ola cerrada ya no admite anexos **y el picking queda bloqueado**.
7. **Reabrir una ola (solo ADMIN):** si faltó pickear o hay que repetir ciertas facturas, con la ola cerrada pulsa **Reabrir ola** → marca **qué facturas** se vuelven a pickear (esas vuelven a PENDIENTE) y **confirma tu contraseña**. La ola vuelve a ABIERTA.

---

## 9. Picking por escaneo (PICKEADOR)

Disponible en la **web** (menú *Mi picking*) y en la **app Android**. El flujo es el mismo:

1. 🔒 **Bloqueado.** Al iniciar, el pickeador está bloqueado.
2. **Escanea la LÍNEA** (código pegado en el pasillo). Se desbloquea y el sistema reconoce **empresa, sede y línea**.
   - Si la línea no es de tu empresa, se rechaza.
3. **Escanea la FACTURA.**
   - **Anti-doble-pickeo:** si otro pickeador ya la tomó, se rechaza con su nombre. Una factura la completa **un solo** pickeador.
   - Si está libre, se te asigna y pasa a `EN_PROCESO`.
4. **Recoge los productos.** Se muestran **todos los productos** de la factura con su **posición**. Los que no estén matriculados aparecen como **s/p** (sin posición), pero **igual se pueden pickear**. Los marcados como **NO PICKEABLE** aparecen atenuados y **no se escanean** (no cuentan para completar la factura).
   - **Escanea cada producto** para confirmarlo. Al completar la cantidad, queda en verde (PICKEADO).
   - Si algo no hay, pulsa **Faltante** en ese producto → el pedido queda **INCOMPLETO**.
   - **Deshacer:** puedes pulsar **Deshacer** en cualquier producto ya confirmado o marcado faltante para revertirlo (en cualquier momento, mientras el pedido no esté pesado).
5. Al terminar verás **✅ completa** o **⚠️ incompleta**. Puedes ir a **Siguiente factura** (misma línea) o **Cambiar línea**.
6. **Cierre automático de la ola:** cuando **todas** las facturas de la ola quedan pickeadas (por todos los pickeadores), la **ola se cierra sola** y queda lista para revisar en la auditoría.

### Escaneo
- **Web:** botón **📷 Cámara** (usa ZXing; requiere **HTTPS o localhost**) o teclear el código.
- **App:** botón **Escanear** (cámara CameraX + ML Kit) o teclear el código.

---

## 10. Pesaje (menú **Pesaje** — Admin / Pesador)

> Elige la **sede** en la barra superior.

Dos pestañas:

### Pendientes
- Lista los pedidos con **picking completo** (`PICKEADO`).
- Muestra el **peso esperado** = Σ(peso del producto × cantidad recogida) **+ peso de la caja**.
- Ingresa el **peso real** (en gramos) y pulsa **Pesar**:
  - **OK** si la diferencia está dentro de la **tolerancia** (2 % por defecto).
  - **DIFERENCIA** si se pasa (muestra el Δ en gramos).
- El pedido pasa a `PESADO`.

### Incompletos
- Lista los pedidos `INCOMPLETO` con el detalle de faltantes por producto (solicitada / recogida / faltan) y el **pickeador** responsable.

---

## 11. Auditoría (menú **Auditoría** — Admin)

Muestra las **últimas 500 acciones** de la empresa, con **filtro por acción**:

| Acción | Cuándo se registra |
|---|---|
| `IMPORTACION` | Al subir facturas a una ola |
| `TOMA_FACTURA` | Cuando un pickeador toma una factura |
| `PICK` | Al completar un producto |
| `FALTANTE` | Al marcar un faltante |
| `DESHACER` | Al deshacer un pickeo |
| `PESAJE` | Al pesar un pedido (con peso y resultado) |
| `OLA_CERRADA` | Cuando la ola se cierra automáticamente al terminar el picking |
| `OLA_REABIERTA` | Cuando el admin reabre una ola (con las facturas a repickear) |

Cada fila registra fecha, usuario, rol, factura, estado, detalle y peso.

---

## 12. Un día típico (flujo completo)

1. **Admin** (una vez): crea sedes, usuarios; configura líneas, posiciones, productos, cajas y matrícula.
2. **Pesador/Admin:** crea la ola del día e **importa las facturas**; imprime las *picking lists*.
3. **Pickeadores:** en cada línea, escanean línea → factura → productos; marcan faltantes si aplica.
4. **Pesador:** pesa los pedidos completados; revisa incompletos.
5. **Pesador/Admin:** **cierra la ola**.
6. **Admin:** revisa la **auditoría** del día.

---

## 13. Problemas frecuentes

- **"No veo líneas / facturas / pesajes".** Falta elegir la **sede** en la barra superior (o esa sede no tiene datos aún).
- **"La cámara no abre" (web).** El escáner requiere **HTTPS o `localhost`**. Usa `http://localhost:4200` o el campo de código manual.
- **"La factura ya la está pickeando otra persona".** Es el anti-doble-pickeo: esa factura ya tiene dueño.
- **"Ese producto no está matriculado en la línea".** Falta matricular ese producto (Configuración → Matriculación).
- **"sin caja" en un pedido.** Ninguna caja (EMPAQUE) tiene volumen suficiente; crea/ajusta cajas.
- **La app no conecta.** Revisa `API_BASE_URL`: emulador → `10.0.2.2:8080`; celular físico → IP LAN del PC. El backend debe estar corriendo.

---

## 14. Apéndice — formatos y datos

### Excel de productos
Columnas (encabezados flexibles, sin importar acentos/mayúsculas):
`codigo_barras, nombre, tipo, peso_gr, alto_cm, ancho_cm, largo_cm` y opcional `pickeable`.
(`tipo` = `PRODUCTO` | `EMPAQUE`; `pickeable` = sí/no, por defecto sí).

### Excel de facturas
Columnas: `numero_factura, cliente, codigo_barras, cantidad`.
Varias filas con el mismo `numero_factura` forman un pedido con varias líneas.

### Cálculo de la caja
`volumen_total = Σ(volumen_producto × cantidad)` → caja EMPAQUE más pequeña con volumen ≥ total.

### Peso esperado (pesaje)
`peso_esperado = Σ(peso_producto × cantidad_recogida) + peso_de_la_caja`. Tolerancia por defecto **2 %**.

### Código de barras de línea
Formato `LIN-<empresaId>-<sedeId>-<número>` (lo genera el sistema al crear las líneas).
