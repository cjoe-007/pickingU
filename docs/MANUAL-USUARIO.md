# Manual de Usuario — PickU

Sistema de **picking** (método *Cart Picking*). Consta de dos aplicaciones:

- **PickU Console** — aplicación **web** (administración, matriculación, empaque y reportes).
- **PickU Go** — aplicación **móvil** (Android) para el **pesador** (sacar productos).

> Este manual cubre la versión actual del sistema. Al final encontrarás la lista de
> **funciones en desarrollo**. Los nombres de botones y pantallas coinciden con los de la aplicación.

---

## Índice
1. [Roles y quién hace qué](#1-roles-y-quién-hace-qué)
2. [Conceptos clave](#2-conceptos-clave)
3. [El proceso completo de un vistazo](#3-el-proceso-completo-de-un-vistazo)
4. [Aplicación WEB — PickU Console](#4-aplicación-web--picku-console)
   - 4.1 Acceso / inicio de sesión
   - 4.2 Barra superior, tema claro/oscuro y salir
   - 4.3 Dashboard
   - 4.4 Importar pedidos (Excel)
   - 4.5 Olas
   - 4.6 Matriculación (paso a paso)
   - 4.7 Empaque y lista de empaque (PDF)
   - 4.8 Reportes
   - 4.9 Administración de usuarios
5. [Aplicación MÓVIL — PickU Go (Pesador)](#5-aplicación-móvil--picku-go-pesador)
   - 5.1 Acceso / inicio de sesión
   - 5.2 Pantalla principal: Mis líneas y notificaciones
   - 5.3 Picking: sacar productos y escanear
   - 5.4 Tema y cierre de sesión
6. [Ejemplo completo de principio a fin](#6-ejemplo-completo-de-principio-a-fin)
7. [Estados y qué significan](#7-estados-y-qué-significan)
8. [Solución de problemas](#8-solución-de-problemas)
9. [Funciones en desarrollo](#9-funciones-en-desarrollo)

---

## 1. Roles y quién hace qué

| Rol | Dónde trabaja | Qué hace |
|---|---|---|
| **Administrador (ADMIN)** | Web | Crea usuarios, ve todo, configura y accede a todas las pantallas. |
| **Matriculador (MATRICULADOR)** | Web | Importa pedidos, crea olas, arma líneas, matricula, asigna pesadores y libera la ola. |
| **Pesador (PESADOR)** | Móvil | Recibe su línea, camina el recorrido, escanea y saca los productos. |
| **Empacador (EMPACADOR)** | Web | Pesa/cuenta bultos, cierra la orden e imprime la lista de empaque. |

Cada usuario ve solo lo que su rol permite.

---

## 2. Conceptos clave

- **Pedido / Orden:** lo que se debe armar para un cliente (una cabecera + varias líneas de producto).
- **Ola:** un lote de órdenes que se trabajan juntas.
- **Línea de sacado:** una **estación física** (estantes con gavetas) donde un pesador saca los productos recorriendo una **U**.
- **Línea espejo:** una **copia** de una línea de sacado, que se habilita cuando hay mucho volumen para que **otro pesador** trabaje en paralelo.
- **Matriculación:** asignar cada **posición/casillero (gaveta)** de una estación a una **orden**.
- **Estado del producto:** PENDIENTE, PICKEADO, PARCIAL, FALTANTE o ANULADO. De ahí salen los reportes.

---

## 3. El proceso completo de un vistazo

```
ADMIN            MATRICULADOR (web)                         PESADOR (móvil)        EMPACADOR (web)
  │                    │                                          │                     │
  ├─ crea usuarios     ├─ 1. Importa pedidos (Excel)              │                     │
  │                    ├─ 2. Crea la ola                          │                     │
  │                    ├─ 3. Agrega órdenes a la ola              │                     │
  │                    ├─ 4. Crea líneas (base/espejo)            │                     │
  │                    ├─ 5. Matricula (posiciones/gavetas)       │                     │
  │                    ├─ 6. Asigna pesador  ──── notificación ──▶├─ 7. Abre su línea   │
  │                    └─ 8. Libera la ola                        ├─ 9. Escanea y saca  │
  │                                                               └─ (Pickeado/Faltante)│
  │                                                                                     │
  │                                          El sistema calcula el estado de la orden ──┤
  │                                                                                     ├─ 10. Pesa/cuenta bultos
  │                                                                                     ├─ 11. Cierra la orden
  │                                                                                     └─ 12. Imprime lista de empaque (PDF)
  │
  └─ En cualquier momento: Reportes (estados, faltantes, productividad, Excel)
```

---

## 4. Aplicación WEB — PickU Console

### 4.1 Acceso / inicio de sesión
1. Abre el navegador en la dirección del sistema (por ejemplo `http://localhost:4200`).
2. Verás la pantalla **PickU / Consola de picking** con dos campos:
   - **Usuario**
   - **Contraseña**
3. Escribe tus credenciales y pulsa **Ingresar**.
   - Usuario administrador inicial: **`admin`** / **`Admin123*`**.
4. Si los datos son incorrectos, aparece el mensaje *"Usuario o contraseña incorrectos"*.

### 4.2 Barra superior, tema claro/oscuro y salir
En la parte superior siempre tienes:
- El **logo PickU** y el menú: **Dashboard · Importar · Olas · Empaque · Reportes**.
- Botón de **tema** (**☾ Oscuro** / **☀︎ Claro**): cambia entre modo claro y oscuro; tu preferencia se recuerda.
- Tu **nombre** y el botón **Salir** (cierra la sesión).

### 4.3 Dashboard
Es la pantalla de inicio. Muestra tarjetas con:
- **Olas**: cantidad de olas creadas (enlace *Ver olas*).
- **Pedidos sin asignar**: órdenes importadas que aún no están en ninguna ola (enlace *Importar más*).

### 4.4 Importar pedidos (Excel)
Menú **Importar**.
1. El archivo debe ser **`.xlsx`** con estas columnas (la fila 1 es el encabezado):
   `Orden · CodProducto · Nombre · Cantidad`.
2. Pulsa **Seleccionar archivo** y elige tu Excel.
3. Pulsa **Importar**.
4. Al terminar aparece el **Resultado** con:
   - **Registros** procesados, **OK**, **Errores** y **Estado**.
   - Si hubo errores, se listan indicando la **fila** y el motivo.

> El sistema crea automáticamente los **productos** (por código de barras) y las **órdenes** con sus líneas. Si una orden ya existía, se le suman las líneas.

### 4.5 Olas
Menú **Olas**.
- **Crear una ola nueva** (recuadro *Nueva ola*):
  1. **Código** (ej. `OLA-001`).
  2. **Método**: *Cart Picking* (predeterminado).
  3. Pulsa **Crear**.
- **Lista de olas**: muestra Código, Método, Estado y número de Líneas.
- Botón **Matricular** en cada fila: abre la pantalla de matriculación de esa ola.

### 4.6 Matriculación (paso a paso)
Se abre desde **Olas → Matricular**. La pantalla tiene 3 pasos y una barra de acciones.

**Paso 1 · Agregar órdenes a la ola**
- Se muestran los **pedidos sin asignar** con una casilla de selección.
- Marca las órdenes que quieres incluir y pulsa **Agregar seleccionadas**.

**Paso 2 · Líneas de sacado (estaciones)**
- Para crear una línea:
  - **Número** de la línea.
  - **Tipo**: **Base** (estación normal) o **Espejo** (réplica de una base).
  - Si es **Espejo**, elige la **Línea base (origen)**.
  - Pulsa **Agregar línea**.
- Debajo se listan las líneas con su tipo y las **posiciones** ya matriculadas.
- En cada línea puedes **asignar un pesador**: elige uno en el desplegable y pulsa
  **Asignar + notificar** (esto le **envía la notificación** al pesador en su móvil).

**Paso 3 · Matricular (asignar órdenes a posiciones)**
1. Elige la **Estación destino** (la línea).
2. En la tabla de órdenes de la ola, escribe el **número de posición** (gaveta) para cada orden.
   - La columna **Actual** te muestra dónde está ubicada ya cada orden.
   - Una orden puede ocupar **varias gavetas de la misma línea**, pero **no se parte entre estaciones**.
3. Pulsa **Guardar matriculación**.

**Liberar la ola**
- Al final, pulsa **Liberar ola (a EN_PROCESO)** para habilitarla para el trabajo del pesador.

### 4.7 Empaque y lista de empaque (PDF)
Menú **Empaque** (rol EMPACADOR o ADMIN).
- Se listan las órdenes **completadas o parciales** que aún no se han empacado, con: Orden, Cliente, Estado, Ítems.
- Por cada orden:
  1. Escribe el **Peso (kg)** y el número de **Bultos**.
  2. Pulsa **Cerrar** para registrar el empaque (la orden queda cerrada y sale de la lista).
  3. Pulsa **Lista de empaque** para abrir/imprimir el **PDF** (4×6") con el detalle de la orden y su **código de barras**. Se imprime con el driver de cualquier impresora.

### 4.8 Reportes
Menú **Reportes**.
- **Productos por estado**: conteo de líneas en cada estado (PICKEADO, FALTANTE, etc.).
- **Productividad por pesador**: movimientos y unidades sacadas por cada pesador.
- **Faltantes**: órdenes/productos que quedaron faltantes.
- Botón **Descargar Excel**: exporta el detalle del picking a `.xlsx`.

### 4.9 Administración de usuarios
La creación de usuarios (matriculadores, pesadores, empacadores) la hace el **ADMIN**.
> En esta versión se realiza mediante el servicio del sistema (endpoint `POST /api/usuarios`
> con perfiles `MATRICULADOR`, `PESADOR` o `EMPACADOR`). La pantalla de usuarios está en desarrollo.

---

## 5. Aplicación MÓVIL — PickU Go (Pesador)

### 5.1 Acceso / inicio de sesión
1. Abre la app **PickU** en el dispositivo.
2. Verás **PickU / Pesador** con **Usuario** y **Contraseña**.
3. Escribe tus credenciales y pulsa **Ingresar**.
4. La primera vez, el móvil pedirá permiso de **notificaciones**; acéptalo para recibir los avisos de asignación.

### 5.2 Pantalla principal: Mis líneas y notificaciones
Título **Mis líneas**. Contiene:
- **Notificaciones**: avisos recientes (ej. *"Se te asignó la Línea 2 de la ola OLA-001"*).
  - Cuando el matriculador te asigna una línea, además llega una **notificación al teléfono** (aunque no tengas la app abierta).
- **Líneas asignadas**: tarjetas con **Línea N · TIPO** y **Ola · nº de órdenes · estado**.
- Botón **Actualizar** para recargar.
- Toca una línea para abrir su **picking**.

### 5.3 Picking: sacar productos y escanear
Al abrir una línea (título **Picking · Línea N**):
- Se listan los **productos a sacar**, cada uno con su **descripción**, SKU/código de barras y la **cantidad pendiente / total**.
- **Para sacar un producto:**
  1. Pulsa el botón **Escanear** (abajo) y **apunta la cámara** al código de barras del producto.
     - La primera vez pedirá permiso de **cámara**; acéptalo.
     - También puedes tocar directamente la tarjeta del producto en la lista.
  2. Se abre un cuadro con el producto y su **reparto por orden** (cuántas unidades van a cada orden/casillero).
  3. Elige:
     - **Pickear completo**: registra como sacado el pendiente de cada orden de ese producto.
     - **Faltante**: marca el producto como faltante (no había stock suficiente).
     - **Cancelar**: cierra sin registrar.
- La lista se actualiza sola tras cada acción. Repite hasta terminar la línea.

> A medida que sacas productos, el sistema calcula automáticamente el estado de cada orden.

### 5.4 Tema y cierre de sesión
En la barra superior:
- Icono de **tema** (sol/luna): alterna claro/oscuro.
- Icono de **salir**: cierra la sesión.

---

## 6. Ejemplo completo de principio a fin

1. **ADMIN** crea los usuarios: un matriculador, uno o varios pesadores y un empacador.
2. **MATRICULADOR** entra a la web → **Importar** y sube el Excel de pedidos.
3. Va a **Olas** → **Crear** `OLA-001` (Cart Picking).
4. Pulsa **Matricular** en `OLA-001`:
   - **Paso 1**: marca las órdenes y **Agregar seleccionadas**.
   - **Paso 2**: crea la **Línea 1 (Base)**. Si hay mucho volumen, crea una **Línea 2 (Espejo)** de la 1.
   - Asigna un **pesador** a cada línea con **Asignar + notificar**.
   - **Paso 3**: elige la estación, pone el **número de posición** a cada orden y **Guarda**.
   - Pulsa **Liberar ola**.
5. **PESADOR** recibe la **notificación** en el móvil, abre **PickU Go** → ve la **Línea** asignada.
6. Abre la línea, pulsa **Escanear**, lee el código del producto y elige **Pickear completo** (o **Faltante**). Repite hasta terminar.
7. El sistema marca las órdenes como **COMPLETADO** o **PARCIAL**.
8. **EMPACADOR** entra a **Empaque**, ve la orden lista, escribe **peso** y **bultos**, pulsa **Cerrar** y luego **Lista de empaque** para **imprimir el PDF**.
9. **ADMIN / MATRICULADOR** revisa en **Reportes** los estados, faltantes y productividad, y descarga el **Excel** si lo necesita.

---

## 7. Estados y qué significan

| Estado (producto) | Significado |
|---|---|
| **PENDIENTE** | Aún no se ha trabajado. |
| **PICKEADO** | Se sacó la cantidad completa. |
| **PARCIAL** | Se sacó menos de lo solicitado. |
| **FALTANTE** | No había cantidad suficiente. |
| **ANULADO** | La línea fue cancelada. |

| Estado (orden) | Significado |
|---|---|
| **PENDIENTE / EN_PROCESO** | Sin empezar / en trabajo. |
| **PARCIAL** | Terminó con algún faltante. |
| **COMPLETADO** | Todo sacado. |

| Estado (ola) | Significado |
|---|---|
| **BORRADOR** | En armado por el matriculador. |
| **EN_PROCESO** | Liberada, en trabajo. |
| **COMPLETADA** | Todas sus órdenes cerradas. |

---

## 8. Solución de problemas

| Situación | Qué hacer |
|---|---|
| No puedo iniciar sesión | Verifica usuario/contraseña. Si persiste, pide al ADMIN que revise tu usuario. |
| El Excel no importa | Revisa que sea `.xlsx` y que las columnas sean `Orden · CodProducto · Nombre · Cantidad`. Mira los errores por fila en el resultado. |
| No me llega la notificación en el móvil | Acepta el permiso de **notificaciones**; abre la app y pulsa **Actualizar**. El aviso puede tardar unos minutos (revisión periódica). |
| La cámara no lee | Acepta el permiso de **cámara**; mejora la iluminación y centra el código. |
| El código escaneado "no está en esta línea" | Ese producto no pertenece a las órdenes de tu línea. Verifica el producto. |
| No aparece la orden en Empaque | La orden debe estar **COMPLETADA** o **PARCIAL** y no haber sido empacada aún. |

---

## 9. Funciones en desarrollo
Estas funciones están planificadas y aún **no** disponibles en esta versión:
- **Pantalla de administración de usuarios** en la web (hoy se crean por servicio).
- **Cambio de contraseña** desde la aplicación.
- **Aviso visual de capacidad de gaveta** en la matriculación (el cálculo ya existe en el sistema).
- **Validación por peso (balanza)** en el móvil.
- **Trabajo sin conexión (offline)** y sincronización en el móvil.
- **Notificaciones push instantáneas (FCM)** — hoy el móvil revisa periódicamente.
- **Lector físico Zebra (DataWedge)** — hoy se usa la cámara.

---

*PickU — Manual de usuario. Versión del documento: 1.0 (2026-08-13).*
