# Lance les tests Maven de chaque service et affiche un resume.
# Usage : powershell -ExecutionPolicy Bypass -File scripts\tests.ps1
$backend = Join-Path (Split-Path $PSScriptRoot -Parent) 'Backend'
$mvnw = Join-Path $backend 'ms-stocks\mvnw.cmd'
$services = 'config-server','eureka-server','api-gateway','ms-stocks','ms-offres','ms-reservations','ms-dons','ms-collecte','ms-signalements'
$echecs = 0
foreach ($s in $services) {
    $log = Join-Path ([IO.Path]::GetTempPath()) "zerorebut-$s.log"
    Write-Host ("{0,-18}" -f $s) -NoNewline
    & $mvnw -B -f (Join-Path (Join-Path $backend $s) 'pom.xml') test 2>&1 | Out-File $log -Encoding utf8
    if ($LASTEXITCODE -eq 0) {
        $total = Select-String -Path $log -Pattern 'Tests run: \d+, Failures: \d+, Errors: \d+, Skipped: \d+\s*$' | Select-Object -Last 1
        $detail = 'aucun test'
        if ($total) { $detail = $total.Matches[0].Value }
        Write-Host "OK     $detail" -ForegroundColor Green
    } else {
        $echecs++
        Write-Host "ECHEC  journal : $log" -ForegroundColor Red
        Select-String -Path $log -Pattern '^\[ERROR\]' | Select-Object -First 5 | ForEach-Object { Write-Host "    $($_.Line)" }
        # La vraie cause d'un contexte Spring qui ne demarre pas est dans les lignes 'Caused by'
        Select-String -Path $log -Pattern '^Caused by:' | Select-Object -Last 3 | ForEach-Object { Write-Host "    $($_.Line)" -ForegroundColor Yellow }
    }
}
Write-Host "`n$echecs service(s) en echec"
exit $echecs
