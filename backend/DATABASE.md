# Base de datos de Kahú (PostgreSQL + Spring Data JPA)

Esta capa deja lista toda la base de datos relacional en **PostgreSQL** (compatible con entorno local y **AWS RDS**) junto con las **entidades JPA** y los **repositorios Spring Data** para construir los servicios y controladores REST de la API.

## Tablas del esquema (`src/main/resources/db/schema.sql`)

| Tabla | Propósito | Reglas clave |
|---|---|---|
| `users` | Cuentas de tutores (`CLIENT`) y administradores (`ADMIN`) | `email` único, preferencias de huella y avisos |
| `pets` | Mascotas registradas por cada tutor | FK `owner_id -> users(id)` con `ON DELETE CASCADE` |
| `appointments` | Citas médicas con estado (`PENDING`, `CONFIRMED`, `CANCELLED`, `ATTENDED`) | **Índice único parcial** `(appointment_date, time_slot)` cuando `status IN ('PENDING', 'CONFIRMED')` para evitar choques de horario desde el motor de BD |
| `medical_records` | Historial clínico (`CONSULTATION`, `VACCINE`, `DEWORMING`) | FK a `pets`, opcional a `appointments` y `users` (veterinario) |
| `clinic_info` | Dirección, horario, teléfono, correo y coordenadas GPS de la clínica | Alimenta la pestaña Clínica y ruta en Google Maps |
| `contact_messages` | Mensajes enviados desde *Contáctanos* | Registro con estado `is_read` |
| `device_tokens` | Tokens FCM por usuario | Listo para enviar notificaciones push con Firebase Cloud Messaging |

## Cómo levantar la base de datos localmente

### Opción A — Con Docker (recomendada)
```bash
cd backend
docker compose up -d
```
Crea `kahu_db`, ejecuta automáticamente `schema.sql` y carga los datos de prueba de `seed.sql`.

### Opción B — PostgreSQL instalado o AWS RDS
1. Crea una base de datos llamada `kahu_db`.
2. Ejecuta `src/main/resources/db/schema.sql` y luego `src/main/resources/db/seed.sql`.
3. Configura las variables de entorno antes de correr Spring Boot:
   - `DB_URL=jdbc:postgresql://<host-rds>:5432/kahu_db`
   - `DB_USER=<usuario>`
   - `DB_PASSWORD=<contraseña>`

## Repositorios disponibles para la API (`com.upchiapas.kahu.domain.repository`)

- `UserRepository`: `findByEmailIgnoreCase`, `existsByEmailIgnoreCase`, `findByRole`
- `PetRepository`: `findByOwnerIdOrderByCreatedAtDesc`, `searchByPetOrOwner`
- `AppointmentRepository`: `findByAppointmentDateOrderByTimeSlotAsc`, `findByTutorIdOrderByAppointmentDateDescTimeSlotAsc`, `findOccupiedTimeSlots`, `existsActiveSlot`
- `MedicalRecordRepository`: `findByPetIdOrderByRecordedAtDesc`, `findByPetIdAndRecordTypeOrderByRecordedAtDesc`
- `ClinicInfoRepository`
- `ContactMessageRepository`: `findByIsReadFalseOrderByCreatedAtDesc`
- `DeviceTokenRepository`: `findByUserId`, `findByFcmToken`, `deleteByFcmToken`
