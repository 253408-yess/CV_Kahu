# Conexión de Android con la API

Estado de cada módulo después de este cambio.

| Módulo | Estado | Qué falta |
| --- | --- | --- |
| Contáctame (datos de la clínica y formulario) | Conectado a la API | Nada |
| Dispositivos (registro de token) | Casos de uso y API listos | Firebase (ver `docs/FCM.md`) y llamarlos al iniciar y cerrar sesión |
| Citas | Contrato REST listo (`AppointmentApi`), sin conectar | Ver la sección de citas |
| Login, Registro, Mascotas, Expedientes | Siguen en memoria (trabajo de Lali) | La API de auth y de mascotas |

## Cómo probar contra tu computadora

1. Corre el backend (`BackendApplication`) con PostgreSQL encendido.
2. **Emulador:** no hay que configurar nada. La app usa `http://10.0.2.2:8080/`, que es tu computadora vista desde el emulador.
3. **Teléfono real:** el teléfono y la computadora deben estar en la misma red Wi-Fi.
   - Averigua la IP de tu computadora (`ipconfig`, línea "Dirección IPv4").
   - Agrega esta línea en `C:\Users\TU_USUARIO\.gradle\gradle.properties` (ese archivo no se sube a git):
     `kahu.apiBaseUrl=http://192.168.1.50:8080/`
   - Permite el puerto 8080 en el firewall de Windows si el teléfono no conecta.
4. Inicia sesión con `tutor@kahu.com` o `admin@kahu.com` (contraseña `123456`). Mientras no exista el JWT, la app le dice a la API quién eres con el encabezado `X-Debug-User-Id`, traducido desde el correo (`TemporaryIdentityInterceptor`). Una cuenta nueva creada en Registro no existe en la API y recibirá un 401.
5. Abre la pestaña **Clínica**: los datos salen de `GET /api/v1/contact`. Con el backend apagado se ven los últimos datos conocidos.
6. **Contáctame**: envía el formulario y revisa en psql: `SELECT id, user_id, sender_name, subject FROM contact_messages;`

En debug se permite `http://` (archivo `app/src/debug/AndroidManifest.xml`). Al desplegar con HTTPS, cambia la URL y borra ese archivo.

## Cuando llegue el JWT de auth

1. Borra `TemporaryIdentityInterceptor` y crea un interceptor que agregue `Authorization: Bearer <token>`.
2. Guarda el token en `SessionPreferences` al hacer login.
3. Si la API responde 401, limpia la sesión y vuelve al Login.

## Cómo conectar las citas

La API ya está probada. Lo que impide enchufarla hoy son tres diferencias con las pantallas actuales:

1. **Mascotas.** La API pide `petId` numérico. Las mascotas de Android tienen ids como `pet_luna`. Hay que traerlas de la API de mascotas (tarea de Lali) o `Pet.id` seguirá siendo texto inútil para la API.
2. **Fechas.** `Appointment.dateLabel` es texto ("Hoy, 15 Nov") y la pantalla de nueva cita tiene cuatro fechas fijas de noviembre. La API usa `yyyy-MM-dd`. Hay que cambiar el modelo a `LocalDate` (o a texto ISO) y que la pantalla genere los próximos días reales.
3. **Horas.** La API usa `"10:00"`, la app usa `"10:00 AM"`. Se puede mostrar en 12 horas, pero hay que convertir al enviar y al recibir.

Con eso resuelto:

1. Crea `ApiAppointmentRepository` (mismo patrón que `ApiContactRepository`: `ApiCallExecutor.execute { api... }` y mappers a `Appointment`).
2. Agrega `provideAppointmentApi` en `NetworkModule`.
3. En `AppointmentsModule`, cambia `InMemoryAppointmentRepository` por `ApiAppointmentRepository`.
4. Haz que los casos de uso devuelvan `Result` y capturen las excepciones, como `SendContactMessageUseCase`.
5. `observeAppointments()` pasa a ser una consulta: recarga al abrir la pantalla y después de crear o cambiar una cita.
6. Los horarios libres ya no se calculan en la app: salen de `GET /appointments/availability`.
