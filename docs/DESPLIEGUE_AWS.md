# Guía rápida de despliegue en AWS (EC2 + PostgreSQL + HTTPS automático)

Esta guía despliega la API Spring Boot, PostgreSQL 16 y un certificado **HTTPS real (Let's Encrypt con Caddy)** en menos de 10 minutos en una instancia **AWS EC2 Ubuntu**.

---

## 1. Crear la instancia EC2 en la consola de AWS
1. Ve a **EC2 → Launch instance**.
2. **Name:** `kahu-backend`
3. **AMI:** Ubuntu Server 24.04 LTS (Free Tier eligible).
4. **Instance type:** `t3.small` (o `t2.micro`/`t3.micro` + swap de 2 GB si usas capa gratuita).
5. **Key pair:** crea o elige tu `.pem` (guárdalo bien).
6. **Network settings (Security Group):** abre estos 3 puertos entrantes:
   * `SSH (22)` — Tu IP
   * `HTTP (80)` — `0.0.0.0/0` *(requerido por Let's Encrypt)*
   * `HTTPS (443)` — `0.0.0.0/0` *(tráfico seguro para Android y Swagger)*
7. Lanza la instancia y copia su **Public IPv4 address** (ej. `3.145.22.10`).

---

## 2. Conectarte por SSH e instalar Docker
En tu PowerShell local:
```powershell
ssh -i "C:\ruta\a\tu-llave.pem" ubuntu@TU_IP_PUBLICA
```

Ya dentro del servidor Ubuntu, ejecuta todo este bloque:
```bash
sudo apt-get update && sudo apt-get install -y ca-certificates curl git
curl -fsSL https://get.docker.com | sudo sh
sudo usermod -aG docker $USER
newgrp docker
```

*(Si usas `t2.micro` o `t3.micro` de 1 GB RAM, agrega 2 GB de swap antes de compilar):*
```bash
sudo fallocate -l 2G /swapfile && sudo chmod 600 /swapfile && sudo mkswap /swapfile && sudo swapon /swapfile
```

---

## 3. Clonar el proyecto y configurar variables `.env`
```bash
git clone https://github.com/253408-yess/CV_Kahu.git
cd CV_Kahu/backend
cp .env.example .env
nano .env
```
Dentro de `.env`, cambia:
* `DB_PASSWORD` por una contraseña segura.
* `JWT_SECRET` por una cadena larga aleatoria (32+ caracteres).
* `DOMAIN` por tu dominio o tu IP pública con `nip.io` (si tu IP es `3.145.22.10`, pon `3-145-22-10.nip.io`).

Guarda con `Ctrl+O`, `Enter`, `Ctrl+X`.

---

## 4. Levantar PostgreSQL + API + HTTPS
```bash
docker compose -f docker-compose.prod.yml up -d --build
```
Verifica que los 3 contenedores estén arriba y revisa los logs:
```bash
docker compose -f docker-compose.prod.yml ps
docker compose -f docker-compose.prod.yml logs -f api
```

---

## 5. Comprobar que el HTTPS funciona
Abre en tu navegador o con `curl`:
* Health check: `https://TU_DOMINIO/api/v1/health` → debe responder `{"status":"ok"}`
* Swagger UI: `https://TU_DOMINIO/swagger-ui.html`
* Login de prueba: `POST https://TU_DOMINIO/api/v1/auth/login` con `admin@kahu.com` / `123456`

---

## 6. Conectar la app Android a tu URL HTTPS de AWS
En tu máquina local, agrega esta línea en `C:\Users\TU_USUARIO\.gradle\gradle.properties` (o en `android/gradle.properties` si quieres compartirla):
```properties
kahu.apiBaseUrl=https://TU_DOMINIO/
```
Recompila el APK en Android Studio y ¡listo! Todo el tráfico irá cifrado por HTTPS hacia tu AWS EC2.

### Actualizar después de nuevos commits
```bash
cd ~/CV_Kahu
git pull origin main
cd backend
docker compose -f docker-compose.prod.yml up -d --build api
```
