# Limpeza depois da reestruturação da resumida (08/12/2026, ESTADO §3 e §6).
# Rodar na raiz do repositório:
#   powershell -ExecutionPolicy Bypass -File scripts/limpa_resumida_0812.ps1
# Remove os nomes antigos de resumida/text (o conteúdo já está nos arquivos novos)
# e a cópia solta do anuário da ABAC em refs/ (a cópia válida está em refs/pdfs/).

$ErrorActionPreference = "Stop"
$antigos = @(
  "04-1-ambiente.md", "04-2-heterogeneidade.md", "04-3-mecanismos.md", "04-4-criterios.md",
  "05-1-fontes.md", "05-2-pipeline.md", "05-3-fatos.md", "05-4-momentos.md",
  "06-1-arquitetura.md", "06-2-smm.md", "06-3-validacao-analitica.md", "06-4-ajuste.md",
  "06-5-validacao-h2.md", "06-6-docking.md",
  "07-1-protocolo.md", "07-2-mecanismos.md", "07-3-robustez.md",
  "08-1-agentes.md", "08-2-aprendizado.md", "08-3-lance-adaptado.md", "08-4-desenho-robusto.md",
  "09-1-implicacoes.md", "09-2-tradeoffs.md", "09-3-ameacas.md", "10-conclusao.md"
)

# Confere que os arquivos novos estão no lugar antes de apagar qualquer coisa
foreach ($novo in @("04-1-1-ambiente.md", "04-3-6-docking.md", "05-2-2-desenho-robusto.md", "06-4-conclusao.md")) {
  if (-not (Test-Path "resumida/text/$novo")) { throw "Falta resumida/text/$novo; nada foi apagado." }
}

foreach ($a in $antigos) {
  $p = "resumida/text/$a"
  if (Test-Path $p) {
    git rm -q --cached $p 2>$null
    Remove-Item $p
    Write-Host "removido: $p"
  }
}

if ((Test-Path "refs/abac2026anuario.pdf") -and (Test-Path "refs/pdfs/abac2026anuario.pdf")) {
  Remove-Item "refs/abac2026anuario.pdf"
  Write-Host "removido: refs/abac2026anuario.pdf (cópia em refs/pdfs/ mantida)"
}

Write-Host "`nPronto. Agora: git add -A resumida refs results scripts docs ESTADO.md build; git status; git commit"
