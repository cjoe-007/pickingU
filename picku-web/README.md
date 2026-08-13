# PickU Web

Backend (Spring Boot 3 · Java 21 · PostgreSQL) + Frontend (**Angular 18**) del
sistema de picking **PickU**.

Con `docker compose up --build` se levantan **db + api + web**:
- **db** — PostgreSQL `localhost:5432`
- **api** — backend `http://localhost:8080`
- **web** — consola Angular `http://localhost:4200` (nginx; proxya `/api` → api)

## Frontend solo (dev)
```bash
cd frontend
npm install
npm start        # ng serve en http://localhost:4200, proxy /api → localhost:8080
```
Funcionalidad Fase 2 (perfil Matriculador): login, importar pedidos (Excel),
crear olas, agregar órdenes, crear líneas base/espejo, matricular y liberar.
Tema claro/oscuro con toggle en la barra superior.

## Requisitos
- Docker + Docker Compose, **o** JDK 21 + Maven + un PostgreSQL local.

## Levantar todo con Docker (recomendado)
```bash
cd picku-web
docker compose up --build
```
Esto levanta:
- **db** — PostgreSQL en `localhost:5432` (db/user/pass: `picku`).
- **api** — backend en `http://localhost:8080`. Flyway crea el esquema y el
  `DataSeeder` crea el usuario admin.

## Correr solo el backend (sin Docker)
```bash
cd picku-web/backend
# requiere un Postgres con db "picku" (user/pass picku) en localhost:5432
mvn spring-boot:run
```
Variables configurables (con sus valores por defecto): `DB_URL`, `DB_USER`,
`DB_PASSWORD`, `JWT_SECRET`, `JWT_EXPIRATION_MS`, `ADMIN_USERNAME`,
`ADMIN_PASSWORD`, `CORS_ORIGINS`.

## Probar la autenticación
```bash
# Login (usuario admin sembrado)
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"Admin123*"}'

# Usar el accessToken devuelto:
curl http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer <ACCESS_TOKEN>"
```

## Estado (Fase 1)
✅ Esquema completo vía Flyway (`V1__init.sql`) · seguridad JWT · seed de perfiles
y admin · Docker.
Mapeadas como entidades JPA por ahora: `Usuario`, `Perfil` (auth). El resto de
entidades se agregan al construir sus endpoints (Fase 2+); `ddl-auto=validate`
solo valida lo mapeado, así que el arranque no falla por las tablas aún sin entidad.

## Credenciales por defecto
`admin / Admin123*` — **cámbialas tras el primer login.**
```
