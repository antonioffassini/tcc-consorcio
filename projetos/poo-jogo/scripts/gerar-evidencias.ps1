# Roda os testes com o Maven e copia as evidências para docs/evidencias:
#   - log da execução (mvn-test.log)
#   - relatórios do Surefire (um por classe de teste)
#   - relatório de cobertura do JaCoCo (abrir docs/evidencias/jacoco/index.html)
# Uso, na pasta projetos/poo-jogo:
#   powershell -ExecutionPolicy Bypass -File scripts/gerar-evidencias.ps1

$destino = "docs/evidencias"
New-Item -ItemType Directory -Force -Path $destino | Out-Null

cmd /c "mvn -B clean test > $destino\mvn-test.log 2>&1"
$codigo = $LASTEXITCODE
Get-Content "$destino/mvn-test.log" -Tail 25
if ($codigo -ne 0) {
    Write-Host "Algum teste falhou: veja $destino/mvn-test.log" -ForegroundColor Red
    exit 1
}

Remove-Item -Recurse -Force "$destino/surefire", "$destino/jacoco" -ErrorAction SilentlyContinue
Copy-Item -Recurse "target/surefire-reports" "$destino/surefire"
Copy-Item -Recurse "target/site/jacoco" "$destino/jacoco"
Write-Host "Evidencias em $destino (cobertura: $destino/jacoco/index.html)" -ForegroundColor Green
