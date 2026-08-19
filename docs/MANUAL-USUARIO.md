# Manual de Usuario — PickU (v2)

Sistema de **picking multiempresa**. Consta de dos aplicaciones:

- **PickU Console** — aplicación **web**: configuración del almacén, pedidos, olas, picking, pesaje y auditoría.
- **PickU Go** — aplicación **móvil** (Android) para el **pickeador**. *(El picking también puede hacerse desde el navegador.)*

> Cada empresa ve y gestiona **solo su propia información**. Este manual describe la versión actual;
> al final están las notas y limitaciones. Los nombres de menús y botones coinciden con la aplicación.

---

## Índice
1. [Roles](#1-roles)
2. [Conceptos clave](#2-conceptos-clave)
3. [El proceso completo de un vistazo](#3-el-proceso-completo-de-un-vistazo)
4. [Acceso y cuenta](#4-acceso-y-cuenta)
5. [Configuración del almacén](#5-configuración-del-almacén)
6. [Pedidos / facturas](#6-pedidos--facturas)
7. [Olas y asignación](#7-olas-y-asignación)
8. [Picking (web y móvil)](#8-picking-web-y-móvil)
9. [Pesaje](#9-pesaje)
10. [Auditoría](#10-auditoría)
11. [Usuarios y empresas](#11-usuarios-y-empresas)
12. [Estados](#12-estados)
13. [Ejemplo completo de principio a fin](#13-ejemplo-completo-de-principio-a-fin)
14. [Formato de los Excel](#14-formato-de-los-excel)
15. [Solución de problemas](#15-solución-de-problemas)
16. [Notas y limitaciones](#16-notas-y-limitaciones)

---

## 1. Roles

| Rol | Dónde | Qué hace |
|---|---|---|
| **Administrador (ADMIN)** | Web | Acceso total. Gestiona usuarios y empresas, y todas las pantallas. |
| **Matriculador** | Web | Configura el almacén, carga pedidos, crea olas y asigna pedidos a pickeadores. |
| **Pickeador** | Móvil / Web | Recoge (pickea) los productos de los pedidos que le asignaron. |
| **Pesador** | Web | Pesa los pedidos preparados y revisa los incompletos. |

Cada usuario ve solo las opciones de su rol.

---

## 2. Conceptos clave

- **Empresa:** cada cliente/operación tiene su espacio aislado.
- **Línea:** un pasillo/estantería de picking (Línea 1, 2, 3…).
- **Posición:** una ubicación física (gaveta) dentro de una línea (Posición 1, 2, 3…).
- **Producto:** artículo con código de barras, **peso** y **dimensiones** (alto, ancho, largo → **volumen**).
- **Matriculación:** asignar **producto → posición** (dónde vive físicamente cada producto). Un producto puede estar en varias posiciones.
- **Caja:** tipo de caja con dimensiones (largo, ancho, alto → **volumen**). Ej. Caja A/B/C.
- **Pedido / Factura:** lo que se debe preparar para un cliente (varios productos con cantidades).
- **Ola:** un lote de trabajo donde se definen los **pickeadores activos** y se **reparten** los pedidos.
- **Asignación:** un pedido asignado a un pickeador (una factura no se divide entre varios).

---

## 3. El proceso completo de un vistazo

```
ADMIN            MATRICULADOR (web)                          PICKEADOR (móvil/web)     PESADOR (web)
 │                    │                                             │                      │
 ├─ crea usuarios     ├─ 1. Configura: líneas, posiciones,          │                      │
 │                    │      productos, matriculación, cajas        │                      │
 │                    ├─ 2. Carga pedidos (Excel) → caja calculada  │                      │
 │                    ├─ 3. Crea la ola y elige pickeadores         │                      │
 │                    ├─ 4. Asigna pedidos (manual o automático) ──▶├─ 5. Ve sus pedidos   │
 │                    │                                             ├─ 6. Recorre y escanea│
 │                    │                                             └─ (faltante si aplica)│
 │                    │                                                                    │
 │                    │                          El pedido queda COMPLETO o INCOMPLETO ────┤
 │                    │                                                                    ├─ 7. Pesa (real vs esperado)
 │                    │                                                                    └─ 8. Revisa incompletos
 │
 └─ Auditoría: quién hizo qué, cuándo y con qué resultado
```

---

## 4. Acceso y cuenta

### Iniciar sesión
1. Abre la web (por ejemplo `http://localhost:4200`).
2. Escribe **Usuario** y **Contraseña** y pulsa **Ingresar**.
   - Administrador inicial: **`admin` / `Admin123*`** (Empresa 1).
3. Arriba verás el **nombre de tu empresa**, el menú según tu rol, el botón de **tema** (claro/oscuro) y **Salir**.

### Mi cuenta (cambiar contraseña)
- Menú **Mi cuenta** → sección *Cambiar contraseña*: ingresa la actual y la nueva.

### Olvidé mi contraseña
- Pídele al **Administrador** que la restablezca desde **Usuarios → Editar** (le pone una nueva).

---

## 5. Configuración del almacén

Menú **Configuración** (Admin/Matriculador). Se hace **antes** de cargar pedidos. Tiene 4 pasos:

### 5.1 Líneas y posiciones
- **Líneas:** escribe un número y **Agregar**, o usa **Generar 1..N** para crear varias de golpe. Cada línea muestra cuántas posiciones tiene.
- **Posiciones:** pulsa **Posiciones** en una línea → agrega una posición o **Genera 1..N**. Puedes eliminarlas.

### 5.2 Productos
Dos formas:
- **Manual:** completa Código de barras, Nombre, Peso (g), Alto, Ancho, Largo (cm) y **Crear**. El **volumen** se calcula solo.
- **Excel:** sube un `.xlsx` con columnas `CodigoBarras · Nombre · Peso · Alto · Ancho · Largo`. Crea o actualiza por código; muestra cuántos se importaron/actualizaron y los errores.
- Puedes **Editar** o **Eliminar** (no se puede eliminar un producto matriculado).

### 5.3 Matriculación
- Elige una **Línea** → selecciona **Posición** y **Producto** y pulsa **Asignar**.
- La tabla muestra qué producto hay en cada posición; puedes **Quitar**.

### 5.4 Cajas
- Crea cajas con **Nombre, Largo, Ancho, Alto** (el **volumen** se calcula solo). Ej. Caja A, B, C.
- Estas cajas son las que el sistema asignará automáticamente a cada pedido.

---

## 6. Pedidos / facturas

Menú **Pedidos** (Admin/Matriculador).
1. Sube el **Excel** de facturas con columnas `Factura · Cliente · CodProducto · Cantidad` (los productos deben existir).
2. Al cargar, el sistema **calcula la caja** de cada pedido: suma el volumen de sus productos y asigna la **caja más pequeña que alcanza** (si ninguna alcanza, aparece **"sin caja"**).
3. La tabla muestra Factura, Cliente, Ítems, **Volumen**, **Caja**, Estado. Con **Ver** revisas el detalle de productos.

---

## 7. Olas y asignación

Menú **Olas** (Admin/Matriculador).
1. **Crear ola:** Código (ej. OLA-001) y **margen de desequilibrio** (por defecto 10).
2. **Abrir** la ola:
   - **Pickeadores activos:** marca los pickeadores que trabajarán la ola y **Guardar**.
   - **Carga por pickeador:** tabla con pedidos y unidades de cada uno.
   - **Asignar pedidos:**
     - **Automático:** reparte todos los pendientes de forma equilibrada (respeta que una factura no se parte).
     - **Manual:** elige pedido + pickeador y **Asignar**. Si el reparto queda desbalanceado más allá del margen, aparece una **advertencia ámbar** con los pickeadores con menos carga. *(Es solo un aviso: la asignación se aplica igual.)*
   - **Asignaciones:** qué factura tiene cada pickeador; puedes **Quitar** (vuelve a pendientes).

---

## 8. Picking (web y móvil)

El pickeador ve sus pedidos y los prepara con un **asistente (wizard)** que lo guía producto por producto.

### 8.1 Desde el móvil (app PickU Go)
1. Inicia sesión (usuario pickeador).
2. **Mis pedidos:** toca un pedido.
3. **Recorrido:** por cada producto muestra **Ubicación (Línea · Posición)**, **Cantidad** y el nombre/código.
4. Pulsa **Escanear** y apunta la cámara al código → confirma (el sistema valida que sea el producto correcto) y avanza al siguiente.
5. **Marcar faltante** si no lo encuentras: el pedido quedará **INCOMPLETO**.
6. Indicador de **avance N/N**; al terminar muestra **COMPLETO** o **INCOMPLETO**.

### 8.2 Desde el navegador (menú "Mi picking")
Igual que el móvil, pero puedes **teclear/escanear el código en un campo** (sirve con lector Bluetooth/USB) o usar la **cámara** con el botón *Cámara*.
> La cámara del navegador requiere **HTTPS o localhost** (ver Notas). El campo de código funciona siempre.

---

## 9. Pesaje

Menú **Pesaje** (Admin/Pesador).
- **Pendientes de pesaje:** pedidos ya pickeados (COMPLETO/INCOMPLETO). Muestra el **peso esperado** (suma de pesos × cantidad pickeada). Ingresa el **peso real** y pulsa **Pesar**:
  - El sistema compara y muestra **OK** o **DIFERENCIA** (con el desvío Δ), usando una tolerancia del 2%.
  - El pedido pasa a **PESADO**.
- **Pedidos incompletos:** lista qué **producto** falta, cuánto se **solicitó/encontró/faltó** y qué **pickeador** lo preparó.

---

## 10. Auditoría

Menú **Auditoría** (Admin/Matriculador).
- Registra cada acción clave: **Asignación, Pick, Faltante, Pesaje**, con fecha, usuario, rol, pedido, **estado anterior→nuevo**, faltantes, peso y resultado.
- Filtra por **acción** y por **pedido**. Muestra los últimos 500 eventos de la empresa.

---

## 11. Usuarios y empresas

### Usuarios (Admin)
Menú **Usuarios**:
- **Crear** usuario: usuario, nombre, contraseña y **roles** (Admin, Matriculador, Pickeador, Pesador).
- **Editar** (incluye poner una **nueva contraseña** = restablecer), **Activar/Desactivar**.

### Empresas (Admin)
Menú **Empresas**: listar y **crear** nuevas empresas. Cada empresa es independiente.

---

## 12. Estados

| Estado del **producto** en un pedido | Significado |
|---|---|
| PENDIENTE | Aún no recogido. |
| PICKEADO | Recogido completo. |
| FALTANTE | No se encontró. |

| Estado del **pedido** | Significado |
|---|---|
| PENDIENTE | Cargado, sin asignar. |
| ASIGNADO | Asignado a un pickeador. |
| EN_PICKING | En preparación. |
| COMPLETO | Todo recogido. |
| INCOMPLETO | Terminó con faltantes. |
| PESADO | Ya pesado. |

| Estado de la **ola** | Significado |
|---|---|
| BORRADOR | En armado. |
| EN_PROCESO / COMPLETADA | En trabajo / finalizada. |

---

## 13. Ejemplo completo de principio a fin

1. **ADMIN** crea usuarios (matriculador, pickeadores, pesador).
2. **MATRICULADOR** en **Configuración**: crea líneas y posiciones, importa **Productos** (Excel), **matricula** producto↔posición y crea **Cajas**.
3. En **Pedidos** sube el Excel de facturas → cada pedido recibe su **caja** calculada.
4. En **Olas** crea `OLA-001`, marca los **pickeadores activos** y **asigna** (automático o manual).
5. **PICKEADOR** abre la app (o *Mi picking* en la web), sigue el **recorrido**, **escanea** cada producto y marca **faltante** si aplica.
6. El pedido queda **COMPLETO** o **INCOMPLETO**.
7. **PESADOR** en **Pesaje** ingresa el **peso real** → **OK/DIFERENCIA**; revisa los **incompletos**.
8. **ADMIN/MATRICULADOR** consulta **Auditoría** para ver qué pasó con cada pedido y quién lo hizo.

---

## 14. Formato de los Excel

**Productos** (`productos-ejemplo.xlsx`) — fila 1 = cabecera:

| CodigoBarras | Nombre | Peso | Alto | Ancho | Largo |
|---|---|---|---|---|---|

**Pedidos** (`pedidos-ejemplo.xlsx`) — fila 1 = cabecera; el `CodProducto` debe existir:

| Factura | Cliente | CodProducto | Cantidad |
|---|---|---|---|

*(Hay ejemplos en la carpeta `ejemplos/` del proyecto. Carga primero productos y luego pedidos.)*

---

## 15. Solución de problemas

| Situación | Qué hacer |
|---|---|
| No puedo iniciar sesión | Verifica usuario/contraseña. Si persiste, que el Admin revise/active tu usuario. |
| El Excel de pedidos falla | El **producto** debe existir (cargarlo primero en Configuración → Productos). Revisa columnas y errores por fila. |
| Un pedido sale "sin caja" | Crea cajas más grandes en **Configuración → Cajas** (o revisa las dimensiones de los productos). |
| "El código no corresponde" al escanear | Estás escaneando otro producto; verifica la ubicación indicada. |
| La cámara no lee en el teléfono | Requiere **HTTPS** (o localhost). Usa el **campo de código** o un lector Bluetooth. |
| No aparece un pedido en Pesaje | Debe estar **COMPLETO/INCOMPLETO** (ya pickeado) y no haber sido pesado. |

---

## 16. Notas y limitaciones
- **Cámara en el navegador:** funciona en Chrome (Android) y Safari (iPhone) **solo por HTTPS o en localhost**. Por IP local en `http` el navegador bloquea la cámara; usa el **campo de código**.
- La **app Android** es la vía nativa para escanear con cámara en el almacén.
- El sistema es **multiempresa**: cada usuario opera únicamente dentro de su empresa.

---

*PickU — Manual de usuario v2. Documento 2.0.*
