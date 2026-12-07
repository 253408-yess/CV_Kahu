<#
 Pruebas automaticas de la API de Kahu (citas, contacto y dispositivos).

 Uso (con el backend corriendo y la base cargada con db/schema.sql y db/seed.sql):
     powershell -ExecutionPolicy Bypass -File .\scripts\test-api.ps1
     powershell -ExecutionPolicy Bypass -File .\scripts\test-api.ps1 -BaseUrl http://localhost:8080 -PetId 1

 Usa los usuarios del seed: 1 = admin, 2 = tutor (dueno de Luna), 3 = Ana (sin mascotas).
 Cada corrida usa fechas lejanas al azar y cancela al final lo que crea, asi se puede repetir.
 Muestra OK o FALLO por cada caso y termina con codigo 1 si algo fallo.
#>
param(
    [string]$BaseUrl = "http://localhost:8080",
    [int]$PetId = 1
)

$ErrorActionPreference = "Stop"
$Api = "$BaseUrl/api/v1"
$script:passed = 0
$script:failed = 0
$script:created = @()

function Call {
    param([string]$Method, [string]$Path, $UserId = $null, $Body = $null)
    $headers = @{}
    if ($null -ne $UserId) { $headers["X-Debug-User-Id"] = "$UserId" }
    $params = @{ Uri = "$Api$Path"; Method = $Method; Headers = $headers; UseBasicParsing = $true }
    if ($null -ne $Body) {
        $json = $Body | ConvertTo-Json -Compress
        $params["Body"] = [System.Text.Encoding]::UTF8.GetBytes($json)
        $params["ContentType"] = "application/json; charset=utf-8"
    }
    try {
        $r = Invoke-WebRequest @params
        $raw = [System.Text.Encoding]::UTF8.GetString($r.RawContentStream.ToArray())
        $status = [int]$r.StatusCode
    } catch {
        $resp = $_.Exception.Response
        if ($null -eq $resp) { return @{ Status = 0; Body = $null; Raw = $_.Exception.Message } }
        $status = [int]$resp.StatusCode
        $raw = $_.ErrorDetails.Message
        if (-not $raw -and ($resp | Get-Member -Name GetResponseStream -ErrorAction SilentlyContinue)) {
            try {
                $reader = New-Object System.IO.StreamReader($resp.GetResponseStream(), [System.Text.Encoding]::UTF8)
                $raw = $reader.ReadToEnd()
            } catch { $raw = "" }
        }
    }
    $parsed = $null
    if ($raw) { try { $parsed = $raw | ConvertFrom-Json } catch { $parsed = $null } }
    return @{ Status = $status; Body = $parsed; Raw = $raw }
}

function Check {
    param([string]$Name, [bool]$Condition, [string]$Detail = "")
    if ($Condition) {
        $script:passed++
        Write-Host ("  OK     " + $Name) -ForegroundColor Green
    } else {
        $script:failed++
        Write-Host ("  FALLO  " + $Name + "  " + $Detail) -ForegroundColor Red
    }
}

function Expect {
    param([string]$Name, $Result, [int]$Status, [string]$MessagePart = "")
    $ok = ($Result.Status -eq $Status)
    if ($ok -and $MessagePart -ne "") { $ok = ($Result.Raw -like "*$MessagePart*") }
    Check $Name $ok ("esperaba " + $Status + " " + $MessagePart + " y llego " + $Result.Status + " " + $Result.Raw)
}

function FutureDate {
    param([int]$MinDays, [switch]$Sunday)
    $d = (Get-Date).Date.AddDays($MinDays + (Get-Random -Minimum 0 -Maximum 300))
    if ($Sunday) { while ($d.DayOfWeek -ne [System.DayOfWeek]::Sunday) { $d = $d.AddDays(1) } }
    else { while ($d.DayOfWeek -eq [System.DayOfWeek]::Sunday) { $d = $d.AddDays(1) } }
    return $d.ToString("yyyy-MM-dd")
}

function NewAppointment {
    param($UserId, [string]$Date, [string]$Slot, [string]$Reason = "Revision general")
    return Call "POST" "/appointments" $UserId @{ petId = $PetId; date = $Date; timeSlot = $Slot; reason = $Reason }
}

$day = FutureDate 14
$sunday = FutureDate 14 -Sunday
$accent = "Vacunaci" + [char]0x00F3 + "n anual"

Write-Host ""
Write-Host "API: $Api   fecha de prueba: $day" -ForegroundColor Cyan

# ---------------------------------------------------------------- salud
Write-Host "`n[Salud]"
$r = Call "GET" "/health"
Expect "GET /health responde 200" $r 200 "ok"

# ---------------------------------------------------------------- citas: crear y validar
Write-Host "`n[Citas: crear y validar]"
$r = Call "GET" "/appointments/availability?date=$day" 2
Check "disponibilidad: 7 horarios libres en un dia nuevo" (($r.Status -eq 200) -and ($r.Body.slots.Count -eq 7) -and (@($r.Body.slots | Where-Object { -not $_.available }).Count -eq 0)) $r.Raw

$r = NewAppointment 2 $day "10:00" $accent
Expect "crear cita (cliente) devuelve 201" $r 201
$apptA = $null
if ($r.Status -eq 201) {
    $apptA = $r.Body.id
    $script:created += @{ Id = $apptA; User = 2 }
    Check "la cita nace PENDING" ($r.Body.status -eq "PENDING") $r.Raw
    Check "los acentos viajan bien (UTF-8)" ($r.Body.reason -eq $accent) $r.Body.reason
}

Expect "mismo horario otra vez: 409" (NewAppointment 2 $day "10:00") 409 "ocupado"
Expect "horario fuera de la lista (10:15): 400" (NewAppointment 2 $day "10:15") 400 "Horario"
Expect "fecha pasada: 400" (NewAppointment 2 "2020-01-06" "10:00") 400 "pasada"
Expect "domingo: 400" (NewAppointment 2 $sunday "10:00") 400 "no atiende"
Expect "mascota de otro cliente (Ana): 404" (NewAppointment 3 $day "11:30") 404 "Mascota"
Expect "sin encabezado de usuario: 401" (Call "POST" "/appointments" $null @{ petId = $PetId; date = $day; timeSlot = "11:30"; reason = "Prueba" }) 401
Expect "cuerpo incompleto: 400" (Call "POST" "/appointments" 2 @{ petId = $PetId }) 400
Expect "el administrador no crea citas: 403" (NewAppointment 1 $day "11:30") 403

$r = Call "GET" "/appointments/availability?date=$day" 2
$ten = $r.Body.slots | Where-Object { $_.timeSlot -eq "10:00" }
Check "disponibilidad marca las 10:00 como ocupadas" (($null -ne $ten) -and (-not $ten.available)) $r.Raw

# ---------------------------------------------------------------- citas: ver segun rol
Write-Host "`n[Citas: ver segun rol]"
if ($apptA) {
    $r = Call "GET" "/appointments" 2
    Check "el cliente ve su cita" (($r.Status -eq 200) -and (@($r.Body | Where-Object { $_.id -eq $apptA }).Count -eq 1)) $r.Raw
    $r = Call "GET" "/appointments" 3
    Check "Ana no ve la cita ajena" (($r.Status -eq 200) -and (@($r.Body | Where-Object { $_.id -eq $apptA }).Count -eq 0)) $r.Raw
    $r = Call "GET" "/appointments?date=$day" 1
    Check "el admin ve la cita (filtro por fecha)" (($r.Status -eq 200) -and (@($r.Body | Where-Object { $_.id -eq $apptA }).Count -eq 1)) $r.Raw
    Expect "GET /appointments/{id} del dueno: 200" (Call "GET" "/appointments/$apptA" 2) 200
    Expect "GET /appointments/{id} de otro cliente: 404" (Call "GET" "/appointments/$apptA" 3) 404
}

# ---------------------------------------------------------------- citas: editar
Write-Host "`n[Citas: editar mientras esta PENDING]"
$apptB = $null
$r = NewAppointment 2 $day "11:30" "Segunda cita"
Expect "crear segunda cita: 201" $r 201
if ($r.Status -eq 201) { $apptB = $r.Body.id; $script:created += @{ Id = $apptB; User = 2 } }
if ($apptA) {
    $r = Call "PUT" "/appointments/$apptA" 2 @{ date = $day; timeSlot = "10:00"; reason = "Motivo corregido" }
    Check "editar solo el motivo: 200" (($r.Status -eq 200) -and ($r.Body.reason -eq "Motivo corregido")) $r.Raw
    Expect "editar a un horario ocupado (11:30): 409" (Call "PUT" "/appointments/$apptA" 2 @{ date = $day; timeSlot = "11:30"; reason = "Motivo" }) 409 "ocupado"
    $r = Call "PUT" "/appointments/$apptA" 2 @{ date = $day; timeSlot = "13:00"; reason = "Cambio de hora" }
    Check "mover a un horario libre (13:00): 200" (($r.Status -eq 200) -and ($r.Body.timeSlot -eq "13:00")) $r.Raw
    Expect "editar cita de otro cliente: 404" (Call "PUT" "/appointments/$apptA" 3 @{ date = $day; timeSlot = "13:00"; reason = "Motivo" }) 404
    Expect "el admin no edita: 403" (Call "PUT" "/appointments/$apptA" 1 @{ date = $day; timeSlot = "13:00"; reason = "Motivo" }) 403
    Expect "editar con horario invalido: 400" (Call "PUT" "/appointments/$apptA" 2 @{ date = $day; timeSlot = "99:99"; reason = "Motivo" }) 400
}

# ---------------------------------------------------------------- citas: estados
Write-Host "`n[Citas: estados y permisos]"
if ($apptA -and $apptB) {
    Expect "el cliente no puede confirmar: 403" (Call "PATCH" "/appointments/$apptB/status" 2 @{ status = "CONFIRMED" }) 403 "solo pueden cancelar"
    $r = Call "PATCH" "/appointments/$apptA/status" 1 @{ status = "CONFIRMED" }
    Check "el admin confirma: 200 y CONFIRMED" (($r.Status -eq 200) -and ($r.Body.status -eq "CONFIRMED")) $r.Raw
    Expect "no se edita una cita CONFIRMED: 409" (Call "PUT" "/appointments/$apptA" 2 @{ date = $day; timeSlot = "13:00"; reason = "Motivo" }) 409 "pendientes"
    Expect "CONFIRMED a PENDING no existe: 409" (Call "PATCH" "/appointments/$apptA/status" 1 @{ status = "PENDING" }) 409 "No se puede cambiar"
    Expect "estado inventado: 400" (Call "PATCH" "/appointments/$apptA/status" 1 @{ status = "VOLANDO" }) 400
    $r = Call "PATCH" "/appointments/$apptA/status" 2 @{ status = "CANCELLED" }
    Check "el cliente cancela la suya: 200 y CANCELLED" (($r.Status -eq 200) -and ($r.Body.status -eq "CANCELLED")) $r.Raw
    Expect "cancelar de nuevo (estado final): 409" (Call "PATCH" "/appointments/$apptA/status" 2 @{ status = "CANCELLED" }) 409
    $r = Call "GET" "/appointments/availability?date=$day" 2
    $one = $r.Body.slots | Where-Object { $_.timeSlot -eq "13:00" }
    Check "al cancelar, las 13:00 vuelven a estar libres" (($null -ne $one) -and $one.available) $r.Raw
}

# ---------------------------------------------------------------- citas: reservas simultaneas
Write-Host "`n[Citas: 5 reservas al mismo tiempo en el mismo horario]"
$raceDay = FutureDate 14
$body = @{ petId = $PetId; date = $raceDay; timeSlot = "15:00"; reason = "Carrera" } | ConvertTo-Json -Compress
$jobs = 1..5 | ForEach-Object {
    Start-Job -ScriptBlock {
        param($u, $b)
        try {
            (Invoke-WebRequest -Uri $u -Method Post -Body $b -ContentType "application/json" -Headers @{ "X-Debug-User-Id" = "2" } -UseBasicParsing).StatusCode
        } catch {
            if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { 0 }
        }
    } -ArgumentList "$Api/appointments", $body
}
$null = Wait-Job $jobs -Timeout 60
$codes = @($jobs | Receive-Job)
$jobs | Remove-Job -Force
$created201 = @($codes | Where-Object { $_ -eq 201 }).Count
$conflict409 = @($codes | Where-Object { $_ -eq 409 }).Count
Check "exactamente una reserva gana (201)" ($created201 -eq 1) ("codigos: " + ($codes -join ","))
Check "las otras cuatro reciben 409" ($conflict409 -eq 4) ("codigos: " + ($codes -join ","))
$r = Call "GET" "/appointments?date=$raceDay" 1
foreach ($a in @($r.Body | Where-Object { $_.timeSlot -eq "15:00" })) { $script:created += @{ Id = $a.id; User = 2 } }
Check "en la base solo quedo una cita a esa hora" (@($r.Body | Where-Object { $_.timeSlot -eq "15:00" -and $_.status -ne "CANCELLED" }).Count -eq 1) $r.Raw

# ---------------------------------------------------------------- contacto
Write-Host "`n[Contacto]"
$r = Call "GET" "/contact"
Check "GET /contact trae los datos de la clinica" (($r.Status -eq 200) -and $r.Body.name -and $r.Body.phone -and ($null -ne $r.Body.latitude)) $r.Raw
$subject = "Horarios " + (Get-Random)
$r = Call "POST" "/contact" 2 @{ name = "Yesenia Guillen"; email = "tutor@kahu.com"; subject = $subject; message = "Atienden los sabados por la tarde?" }
Expect "enviar formulario: 201" $r 201
$msgId = $null
if ($r.Status -eq 201) { $msgId = $r.Body.id }
Expect "correo con formato malo: 400" (Call "POST" "/contact" 2 @{ name = "Yesenia"; email = "correo-malo"; subject = "Asunto"; message = "Mensaje de prueba largo" }) 400 "email"
Expect "mensaje muy corto: 400" (Call "POST" "/contact" 2 @{ name = "Yesenia"; email = "tutor@kahu.com"; subject = "Asunto"; message = "hola" }) 400 "caracteres"
Expect "sin sesion no se envia: 401" (Call "POST" "/contact" $null @{ name = "Yesenia"; email = "tutor@kahu.com"; subject = "Asunto"; message = "Mensaje de prueba largo" }) 401
Expect "el cliente no ve la bandeja: 403" (Call "GET" "/contact/messages" 2) 403
if ($msgId) {
    $r = Call "GET" "/contact/messages?unread=true" 1
    Check "el admin ve el mensaje sin leer" (($r.Status -eq 200) -and (@($r.Body | Where-Object { $_.id -eq $msgId -and -not $_.read }).Count -eq 1)) $r.Raw
    $r = Call "PATCH" "/contact/messages/$msgId/read" 1
    Check "marcar como leido: 200 y read true" (($r.Status -eq 200) -and ($r.Body.read -eq $true)) $r.Raw
    $r = Call "GET" "/contact/messages?unread=true" 1
    Check "ya no aparece entre los no leidos" (($r.Status -eq 200) -and (@($r.Body | Where-Object { $_.id -eq $msgId }).Count -eq 0)) $r.Raw
    Expect "el cliente no marca como leido: 403" (Call "PATCH" "/contact/messages/$msgId/read" 2) 403
}
Expect "mensaje inexistente: 404" (Call "PATCH" "/contact/messages/999999/read" 1) 404

# ---------------------------------------------------------------- dispositivos
Write-Host "`n[Dispositivos]"
$token = "token-de-prueba-" + [guid]::NewGuid().ToString("N")
Expect "registrar token: 201" (Call "POST" "/devices" 2 @{ fcmToken = $token }) 201
Expect "registrar el mismo token con otra cuenta (se reasigna): 201" (Call "POST" "/devices" 3 @{ fcmToken = $token }) 201
Expect "token vacio: 400" (Call "POST" "/devices" 2 @{ fcmToken = "" }) 400
Expect "sin sesion: 401" (Call "POST" "/devices" $null @{ fcmToken = $token }) 401
Expect "baja del token (cuenta que lo tiene): 204" (Call "DELETE" "/devices?token=$token" 3) 204
Expect "baja repetida no falla: 204" (Call "DELETE" "/devices?token=$token" 3) 204

# ---------------------------------------------------------------- limpieza
Write-Host "`n[Limpieza]"
foreach ($c in $script:created) {
    $null = Call "PATCH" "/appointments/$($c.Id)/status" $c.User @{ status = "CANCELLED" }
}
Write-Host ("  citas de prueba canceladas: " + $script:created.Count)

# ---------------------------------------------------------------- resumen
Write-Host ""
$total = $script:passed + $script:failed
if ($script:failed -eq 0) {
    Write-Host ("RESULTADO: $($script:passed) de $total pruebas pasaron") -ForegroundColor Green
    exit 0
} else {
    Write-Host ("RESULTADO: $($script:failed) fallaron, $($script:passed) pasaron (de $total)") -ForegroundColor Red
    exit 1
}
