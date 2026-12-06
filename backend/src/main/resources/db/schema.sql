-- ============================================================================
-- Kahú — Esquema de base de datos relacional (PostgreSQL 15+ / AWS RDS)
-- Proyecto móvil: Gestión veterinaria (mascotas, citas y expediente médico)
-- ============================================================================

-- 1. Usuarios (Tutores CLIENT y Médicos veterinarios ADMIN)
CREATE TABLE IF NOT EXISTS users (
    id                    BIGSERIAL PRIMARY KEY,
    full_name             VARCHAR(120) NOT NULL,
    email                 VARCHAR(160) NOT NULL UNIQUE,
    phone                 VARCHAR(30)  NOT NULL,
    password_hash         VARCHAR(255) NOT NULL,
    role                  VARCHAR(20)  NOT NULL DEFAULT 'CLIENT'
                          CHECK (role IN ('CLIENT', 'ADMIN')),
    notifications_enabled BOOLEAN      NOT NULL DEFAULT TRUE,
    biometric_enabled     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at            TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at            TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- 2. Mascotas registradas por cada tutor
CREATE TABLE IF NOT EXISTS pets (
    id                BIGSERIAL PRIMARY KEY,
    owner_id          BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name              VARCHAR(80)  NOT NULL,
    species           VARCHAR(50)  NOT NULL,
    breed             VARCHAR(80)  NOT NULL,
    birth_date_approx VARCHAR(40)  NOT NULL DEFAULT 'Aproximada',
    weight_kg         VARCHAR(30)  NOT NULL DEFAULT 'Sin registrar',
    care_notes        TEXT         NOT NULL DEFAULT 'Dieta balanceada · Sin alergias',
    photo_url         TEXT,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_pets_owner_id ON pets(owner_id);

-- 3. Citas médicas
CREATE TABLE IF NOT EXISTS appointments (
    id               BIGSERIAL PRIMARY KEY,
    pet_id           BIGINT       NOT NULL REFERENCES pets(id)  ON DELETE CASCADE,
    tutor_id         BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    appointment_date DATE         NOT NULL,
    time_slot        VARCHAR(20)  NOT NULL,
    reason           TEXT         NOT NULL,
    status           VARCHAR(20)  NOT NULL DEFAULT 'PENDING'
                     CHECK (status IN ('PENDING', 'CONFIRMED', 'CANCELLED', 'ATTENDED')),
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- Regla de negocio a nivel de BD: impide choques de horario en citas activas
CREATE UNIQUE INDEX IF NOT EXISTS uq_appointments_active_slot
    ON appointments (appointment_date, time_slot)
    WHERE status IN ('PENDING', 'CONFIRMED');

CREATE INDEX IF NOT EXISTS idx_appointments_date_status ON appointments(appointment_date, status);
CREATE INDEX IF NOT EXISTS idx_appointments_tutor_id    ON appointments(tutor_id);
CREATE INDEX IF NOT EXISTS idx_appointments_pet_id      ON appointments(pet_id);

-- 4. Expediente médico (consultas, vacunas y desparasitaciones)
CREATE TABLE IF NOT EXISTS medical_records (
    id                BIGSERIAL PRIMARY KEY,
    pet_id            BIGINT      NOT NULL REFERENCES pets(id)         ON DELETE CASCADE,
    appointment_id    BIGINT      REFERENCES appointments(id)          ON DELETE SET NULL,
    vet_id            BIGINT      REFERENCES users(id)                 ON DELETE SET NULL,
    record_type       VARCHAR(20) NOT NULL DEFAULT 'CONSULTATION'
                      CHECK (record_type IN ('CONSULTATION', 'VACCINE', 'DEWORMING')),
    reason            VARCHAR(160) NOT NULL,
    diagnosis         TEXT         NOT NULL,
    treatment         TEXT         NOT NULL,
    weight_kg         VARCHAR(30)  NOT NULL DEFAULT '--',
    next_checkup_note VARCHAR(80),
    recorded_at       TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_medical_records_pet_id ON medical_records(pet_id, recorded_at DESC);

-- 5. Información de la clínica veterinaria (pestaña Clínica y ruta GPS)
CREATE TABLE IF NOT EXISTS clinic_info (
    id         BIGSERIAL PRIMARY KEY,
    name       VARCHAR(120)     NOT NULL,
    address    TEXT             NOT NULL,
    schedule   VARCHAR(120)     NOT NULL,
    phone      VARCHAR(30)      NOT NULL,
    email      VARCHAR(160)     NOT NULL,
    latitude   DOUBLE PRECISION NOT NULL,
    longitude  DOUBLE PRECISION NOT NULL,
    updated_at TIMESTAMPTZ      NOT NULL DEFAULT NOW()
);

-- 6. Mensajes enviados desde la pantalla Contáctanos
CREATE TABLE IF NOT EXISTS contact_messages (
    id           BIGSERIAL PRIMARY KEY,
    user_id      BIGINT       REFERENCES users(id) ON DELETE SET NULL,
    sender_name  VARCHAR(120) NOT NULL,
    sender_email VARCHAR(160) NOT NULL,
    subject      VARCHAR(160) NOT NULL,
    body         TEXT         NOT NULL,
    is_read      BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_contact_messages_unread ON contact_messages(is_read, created_at DESC);

-- 7. Tokens de dispositivos para notificaciones push (Firebase Cloud Messaging)
CREATE TABLE IF NOT EXISTS device_tokens (
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    fcm_token  VARCHAR(512) NOT NULL UNIQUE,
    platform   VARCHAR(20)  NOT NULL DEFAULT 'ANDROID',
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_device_tokens_user_id ON device_tokens(user_id);
