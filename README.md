# Kahú — Aplicación Móvil de Gestión Veterinaria

**Universidad Politécnica de Chiapas** · Ingeniería en Tecnologías de la Información e Innovación Digital  
**Integrantes:** Citlali Montserrat Alvarado Pérez (253394) · Yesenia Guillen Moreno (253408)

Aplicación Android (**Jetpack Compose + Clean Architecture + MVVM + Hilt**) con backend REST (**Spring Boot 4.2 + Kotlin + PostgreSQL 16 + JWT**) para la gestión integral de una clínica veterinaria: mascotas, citas sin choques de horario, expediente médico y ubicación de la clínica.

---

## Arquitectura del proyecto

```text
CV_Kahu/
├── android/         # App Android (Compose, Navigation Compose, Hilt, Retrofit 3, Hardware: Huella, Cámara, GPS)
├── backend/         # API REST (Spring Boot 4.2, Kotlin, Spring Security JWT, JPA/PostgreSQL, Swagger/OpenAPI)
├── docs/            # Guías de integración Android ↔ API y Firebase Cloud Messaging (FCM)
└── scripts/         # Script de pruebas automáticas de la API (test-api.ps1)
```

---

## Levantar el backend y la base de datos

### 1. Base de datos PostgreSQL 16
```bash
cd backend
docker compose up -d
```
Crea `kahu_db`, ejecuta `src/main/resources/db/schema.sql` y carga datos iniciales de `src/main/resources/db/seed.sql` (ver [backend/DATABASE.md](backend/DATABASE.md)).

### 2. Ejecutar la API Spring Boot
```bash
cd backend
./gradlew bootRun
```
* **Swagger UI (documentación interactiva):** `http://localhost:8080/swagger-ui.html`
* **Health check:** `GET http://localhost:8080/api/v1/health`

### Variables de entorno para despliegue (AWS / HTTPS)
| Variable | Descripción | Valor local por defecto |
|---|---|---|
| `DB_URL` | URL JDBC de PostgreSQL / AWS RDS | `jdbc:postgresql://localhost:5432/kahu_db` |
| `DB_USER` | Usuario de PostgreSQL | `kahu_user` |
| `DB_PASSWORD` | Contraseña de PostgreSQL | `kahu_pass` |
| `JWT_SECRET` | Clave secreta HS256 para firmar tokens JWT | *(solo desarrollo)* |
| `KAHU_ALLOW_DEBUG_HEADER` | `false` en producción (desactiva `X-Debug-User-Id`) | `true` |

---

## Endpoints principales de la API (`/api/v1`)

| Módulo | Endpoints | Acceso |
|---|---|---|
| **Auth y Perfil** | `POST /auth/register`, `POST /auth/login`, `GET /users/me`, `PATCH /users/me` | Público (login/registro) · Bearer JWT (`/users/me`) |
| **Mascotas** | `GET /pets`, `GET /pets/{id}`, `POST /pets`, `PUT /pets/{id}`, `DELETE /pets/{id}` | Bearer JWT (`CLIENT` propias / `ADMIN` todas + `?query=`) |
| **Expediente médico** | `GET /pets/{petId}/medical-records`, `POST /pets/{petId}/medical-records` | Bearer JWT (crear solo `ADMIN`, actualiza peso y marca cita `ATTENDED`) |
| **Citas** | `GET /appointments`, `GET /appointments/availability?date=`, `POST /appointments`, `PUT /appointments/{id}`, `PATCH /appointments/{id}/status` | Bearer JWT (índice único parcial en BD evita choques de horario) |
| **Clínica y Contacto** | `GET /contact`, `POST /contact`, `GET /contact/messages`, `PATCH /contact/messages/{id}/read` | Público (`GET /contact`) · Bearer JWT |
| **Dispositivos (FCM)** | `POST /devices`, `DELETE /devices?token=` | Bearer JWT |

### Cuentas de prueba del seed (`seed.sql`)
* **Administrador:** `admin@kahu.com` / `123456`
* **Tutor:** `tutor@kahu.com` / `123456`

---

## Compilar y probar Android
```bash
cd android
./gradlew :app:assembleDebug :app:testDebugUnitTest
```
Consulta [docs/INTEGRACION_ANDROID.md](docs/INTEGRACION_ANDROID.md) para configurar la IP local/HTTPS y [docs/FCM.md](docs/FCM.md) para agregar `google-services.json` de Firebase.
