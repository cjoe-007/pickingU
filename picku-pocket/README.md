# PickU Pocket

App Android (**Kotlin + Jetpack Compose**) para el **Pesador**.

## Qué hace (Fase 3)
- **Login** contra el backend (JWT).
- **Mis líneas**: lista las líneas de sacado asignadas al pesador.
- **Picking**: por cada línea, muestra los productos a sacar con su reparto por
  orden (base + espejos). Botón **Escanear** (cámara + ML Kit) que ubica el
  producto por código de barras; se marca **Pickeado completo** o **Faltante**.
- **Notificaciones**: cuando el matriculador asigna una línea, el backend crea una
  notificación; la app la consulta periódicamente (WorkManager) y lanza una
  **notificación local** en el teléfono. También se ven en la pantalla principal.
- **Tema claro/oscuro** con toggle (sigue el sistema por defecto).

## Requisitos
- **Android Studio** (Ladybug o superior). Abre la carpeta `picku-pocket`; Android
  Studio descarga el Gradle wrapper y las dependencias.
- El **backend** corriendo (ver `picku-web`).

## Configurar la URL del backend
En `app/build.gradle.kts` → `API_BASE_URL`:
- **Emulador**: `http://10.0.2.2:8080/` (ya configurado; `10.0.2.2` = localhost del PC).
- **Dispositivo físico**: la IP LAN del PC, p.ej. `http://192.168.1.50:8080/`
  (PC y teléfono en la misma red).

## Probar el flujo completo
1. Levanta el backend (`cd picku-web && docker compose up --build`).
2. En la web (admin), crea un usuario **PESADOR** y una ola con una línea.
   - Crear pesador (si no hay UI aún):
     ```bash
     # 1) login admin -> token ; 2) crear usuario:
     curl -X POST http://localhost:8080/api/usuarios -H "Authorization: Bearer <TOKEN>" \
       -H "Content-Type: application/json" \
       -d '{"username":"pesador1","password":"Pesa123*","nombreCompleto":"Pesador Uno","perfiles":["PESADOR"]}'
     ```
3. En la web, entra a **Matricular** → asigna el pesador a la línea (**Asignar + notificar**).
4. En la app, inicia sesión con `pesador1 / Pesa123*` → verás la línea y la notificación.

## Pendiente (fases siguientes)
- **FCM** (push instantáneo con app cerrada) en lugar del polling.
- **DataWedge** (escáner físico Zebra TC21/TC26) detrás del mismo `ScannerProvider`.
- **Offline** (Room) con cola de sincronización.
- Captura de **peso** (balanza) en la pantalla de picking.
