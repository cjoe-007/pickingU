# Reconstruye el backend con log COMPLETO (sin colapsar) y sin caché,
# guarda todo en build.log y muestra solo las líneas con errores.
#
# Uso:  cd picku-web ; .\build-debug.ps1

$ErrorActionPreference = "Continue"

Write-Host "Compilando 'api' desde cero (esto puede tardar unos minutos)..." -ForegroundColor Cyan

$env:BUILDKIT_PROGRESS = "plain"
docker compose build api --progress=plain --no-cache *> build.log

Write-Host ""
Write-Host "=== Lineas con ERROR / BUILD FAILURE ===" -ForegroundColor Yellow
$hits = Select-String -Path build.log -Pattern "ERROR|BUILD FAILURE" -Context 0,3

if ($hits) {
    $hits | ForEach-Object { $_.Line; $_.Context.PostContext }
} else {
    Write-Host "No se encontraron líneas de error explícitas." -ForegroundColor Green
    Write-Host "Mostrando las últimas 60 líneas del log:" -ForegroundColor Yellow
    Get-Content build.log -Tail 60
}

Write-Host ""
Write-Host "Log completo guardado en: build.log" -ForegroundColor Cyan
