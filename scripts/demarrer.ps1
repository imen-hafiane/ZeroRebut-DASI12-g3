# Demarre le backend : une fenetre PowerShell par service (fermer la fenetre arrete le service).
# Prerequis : docker compose -f docker-compose.dev.yml up -d   et MySQL sur le port 3306.
# Si root a un mot de passe MySQL :  $env:MYSQL_PASSWORD = '...'   avant de lancer ce script.
# Usage : powershell -ExecutionPolicy Bypass -File scripts\demarrer.ps1
$backend = Join-Path (Split-Path $PSScriptRoot -Parent) 'Backend'
$mvnw = Join-Path $backend 'ms-stocks\mvnw.cmd'

function Test-Port([int]$port) {
    $client = New-Object Net.Sockets.TcpClient
    try { $client.Connect('localhost', $port); return $true } catch { return $false } finally { $client.Close() }
}
function Start-Microservice([string]$nom) {
    $pom = Join-Path (Join-Path $backend $nom) 'pom.xml'
    $commande = "`$Host.UI.RawUI.WindowTitle = '$nom'; & '$mvnw' -f '$pom' spring-boot:run"
    Start-Process powershell -ArgumentList '-NoExit', '-ExecutionPolicy', 'Bypass', '-Command', $commande
}
function Start-Notifications {
    $dossier = Join-Path $backend 'ms-notifications'
    $commande = "`$Host.UI.RawUI.WindowTitle = 'ms-notifications'; Set-Location '$dossier'; if (-not (Test-Path node_modules)) { npm.cmd ci }; npm.cmd start"
    Start-Process powershell -ArgumentList '-NoExit', '-ExecutionPolicy', 'Bypass', '-Command', $commande
}
function Wait-Port([string]$nom, [int]$port) {
    Write-Host "Attente de $nom (port $port)..." -NoNewline
    for ($i = 0; $i -lt 150; $i++) {
        if (Test-Port $port) { Write-Host ' OK' -ForegroundColor Green; return }
        Start-Sleep -Seconds 2
    }
    Write-Host ' ECHEC : regarde la fenetre du service' -ForegroundColor Red
    exit 1
}

$prerequis = [ordered]@{ 'MySQL' = 3306; 'RabbitMQ' = 5672; 'MongoDB' = 27017; 'Keycloak' = 8180 }
foreach ($p in $prerequis.GetEnumerator()) {
    if (-not (Test-Port $p.Value)) {
        Write-Host "$($p.Key) ne repond pas sur le port $($p.Value) : demarre-le d'abord." -ForegroundColor Red
        exit 1
    }
}

Start-Microservice 'config-server'; Wait-Port 'config-server' 8888
Start-Microservice 'eureka-server'; Wait-Port 'eureka-server' 8761
if (-not (Get-Command npm.cmd -ErrorAction SilentlyContinue)) {
    Write-Host 'Node.js est absent (version 20.19 ou plus) : installe-le depuis https://nodejs.org' -ForegroundColor Red
    exit 1
}
# En premier : sa file RabbitMQ doit exister avant les premiers evenements
Start-Notifications; Wait-Port 'ms-notifications' 8087
$ports = [ordered]@{
    'ms-stocks' = 8081; 'ms-offres' = 8082; 'ms-reservations' = 8083; 'ms-dons' = 8084
    'ms-collecte' = 8085; 'ms-signalements' = 8086; 'api-gateway' = 8090
}
foreach ($s in $ports.GetEnumerator()) { Start-Microservice $s.Key; Wait-Port $s.Key $s.Value }
Write-Host "`nTout est demarre. Eureka : http://localhost:8761" -ForegroundColor Green
