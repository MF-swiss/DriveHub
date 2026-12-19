$ErrorActionPreference = 'Stop'

$root = $PSScriptRoot
$backendPath = Join-Path $root 'backend'
$frontendPath = Join-Path $root 'frontend'

foreach ($command in @('docker', 'java', 'node', 'npm')) {
    if (-not (Get-Command $command -ErrorAction SilentlyContinue)) {
        throw "Voraussetzung fehlt: '$command' wurde nicht gefunden."
    }
}

if (-not (Test-Path (Join-Path $backendPath 'secrets.properties'))) {
    throw "backend\secrets.properties fehlt. Bitte zuerst die Anleitung in README.md ausführen."
}

if (-not (Test-Path (Join-Path $frontendPath 'node_modules'))) {
    throw "Frontend-Abhängigkeiten fehlen. Bitte zuerst 'npm ci' im Ordner frontend ausführen."
}

Write-Host 'Starte PostgreSQL...'
docker compose -f (Join-Path $root 'docker-compose.yml') up -d --wait
if ($LASTEXITCODE -ne 0) {
    throw 'PostgreSQL konnte nicht gestartet werden. Prüfe, ob Docker Desktop läuft.'
}

Write-Host 'Starte Backend und Frontend in separaten Terminals...'
Start-Process -FilePath $env:ComSpec `
    -WorkingDirectory $root `
    -ArgumentList @('/k', "cd /d `"$backendPath`" && mvnw.cmd spring-boot:run")
Start-Process -FilePath $env:ComSpec `
    -WorkingDirectory $root `
    -ArgumentList @('/k', "cd /d `"$frontendPath`" && npm.cmd run dev")

Write-Host 'DriveHub wird gestartet:'
Write-Host '  Frontend: http://localhost:5173'
Write-Host '  API:      http://localhost:8080/api'
Write-Host 'Zum Beenden Backend und Frontend in ihren Terminals mit Ctrl+C stoppen.'
Write-Host 'PostgreSQL bei Bedarf mit "docker compose down" im Root-Ordner stoppen.'
