-- ============================================================================
-- Kahú — Datos iniciales de prueba (PostgreSQL)
-- Nota: los hashes BCrypt de ejemplo corresponden a la contraseña "123456"
-- ============================================================================

INSERT INTO users (full_name, email, phone, password_hash, role)
VALUES
    ('Dra. Veterinaria', 'admin@kahu.com', '961 111 2233',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN'),
    ('Yesenia Guillen', 'tutor@kahu.com', '961 234 5678',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CLIENT'),
    ('Ana Torres', 'ana.torres@correo.com', '961 000 0000',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CLIENT')
ON CONFLICT (email) DO NOTHING;

INSERT INTO clinic_info (name, address, schedule, phone, email, latitude, longitude)
SELECT
    'Veterinaria Kahú',
    'Blvd. Belisario Domínguez 1420, Tuxtla Gutiérrez, Chis.',
    'Lun a Sáb · 9:00 a 18:00',
    '961 000 0000',
    'contacto@kahu.vet',
    16.7569,
    -93.1292
WHERE NOT EXISTS (SELECT 1 FROM clinic_info);

-- Mascotas iniciales para pruebas
INSERT INTO pets (owner_id, name, species, breed, birth_date_approx, weight_kg, care_notes)
SELECT u.id, 'Luna', 'Perra', 'Golden Retriever', '3 años', '25 kg', 'Dieta balanceada · Sin alergias'
FROM users u
WHERE u.email = 'tutor@kahu.com'
  AND NOT EXISTS (SELECT 1 FROM pets p WHERE p.owner_id = u.id AND p.name = 'Luna');

INSERT INTO pets (owner_id, name, species, breed, birth_date_approx, weight_kg, care_notes)
SELECT u.id, 'Kira', 'Perra', 'Husky Siberiano', '2 años', '21 kg', 'Cepillado semanal · Activa'
FROM users u
WHERE u.email = 'tutor@kahu.com'
  AND NOT EXISTS (SELECT 1 FROM pets p WHERE p.owner_id = u.id AND p.name = 'Kira');

-- Cita inicial de ejemplo
INSERT INTO appointments (pet_id, tutor_id, appointment_date, time_slot, reason, status)
SELECT p.id, u.id, CURRENT_DATE, '10:00 AM', 'Vacunación Anual', 'PENDING'
FROM pets p
JOIN users u ON u.id = p.owner_id
WHERE u.email = 'tutor@kahu.com' AND p.name = 'Luna'
  AND NOT EXISTS (
      SELECT 1 FROM appointments a
      WHERE a.appointment_date = CURRENT_DATE AND a.time_slot = '10:00 AM'
        AND a.status IN ('PENDING', 'CONFIRMED')
  );

-- Registro inicial en expediente médico
INSERT INTO medical_records (pet_id, vet_id, record_type, reason, diagnosis, treatment, weight_kg, next_checkup_note)
SELECT p.id, vet.id, 'VACCINE', 'Vacuna polivalente',
       'Refuerzo anual aplicado correctamente',
       'Reposo 24 h y vigilar zona de aplicación',
       '25 kg', 'En 6 meses'
FROM pets p
JOIN users vet ON vet.email = 'admin@kahu.com'
WHERE p.name = 'Luna'
  AND NOT EXISTS (SELECT 1 FROM medical_records mr WHERE mr.pet_id = p.id);
