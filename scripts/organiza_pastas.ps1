# Organiza as pastas auxiliares do repositório (01/12/2026).
# Rodar da raiz:  powershell -ExecutionPolicy Bypass -File scripts\organiza_pastas.ps1
$ErrorActionPreference = "Stop"
$r = "C:\Users\anton\Documents\tcc-consorcio"
Set-Location $r

# 1) Banner: versão final em apresentacoes\banner, com nome limpo; versões de trabalho apagadas
$ban = "apresentacoes\banner"
New-Item -ItemType Directory -Force $ban | Out-Null
Move-Item -LiteralPath "build\Banner_PCS3860_COOP_2026_Consorcio_v10.pdf" "$ban\Banner_PCS3860_COOP_2026_Consorcio.pdf" -Force
Move-Item -LiteralPath "build\Banner_PCS3860_COOP_2026_Consorcio_v10.png" "$ban\Banner_PCS3860_COOP_2026_Consorcio.png" -Force
Get-ChildItem build -Filter "Banner_PCS3860_COOP_2026_Consorcio*" | Remove-Item -Force   # v1 (pptx/pdf) e v2–v9

# geradores do banner: só o final, numa subpasta
New-Item -ItemType Directory -Force "scripts\banner" | Out-Null
Move-Item -LiteralPath "scripts\banner_v10.js" "scripts\banner\banner.js" -Force
Move-Item -LiteralPath "scripts\banner_fig_h2.py" "scripts\banner\fig_h2.py" -Force
Get-ChildItem scripts -Filter "banner_v*.js" | Remove-Item -Force
if (Test-Path "scripts\banner.js") { Remove-Item "scripts\banner.js" -Force }        # v1 (pptxgenjs)

# 2) Monografia fora de apresentacoes: versões antigas em build\arquivo
New-Item -ItemType Directory -Force "build\arquivo" | Out-Null
Move-Item -LiteralPath "apresentacoes\monografia-2026-11-23.docx" "build\arquivo\" -Force
Move-Item -LiteralPath "build\monografia-caps1-2-preliminar.docx" "build\arquivo\" -Force

# 3) "Claude outputs": cada coisa no seu lugar; o resto são cópias antigas
$co = "Claude outputs"
New-Item -ItemType Directory -Force "projetos\poo-jogo\entrega" | Out-Null
Move-Item -LiteralPath "$co\poo-jogo-entrega.zip" "projetos\poo-jogo\entrega\" -Force
Move-Item -LiteralPath "$co\tcc-revisao-2026-11-19.zip" "build\arquivo\" -Force
# cópias desatualizadas de arquivos que já existem no repositório:
#   00..04-*.md          -> projetos\VISAO-INTEGRADA.md e projetos\*\PLANO.md
#   monografia-resumida.docx -> build\Monografia_29.11.2026.docx (mais nova)
#   Roteiro de fala v3 ... .pdf -> projetos\seminario-tapoo\ (v3 e v4)
#   poo-jogo.zip          -> substituído por poo-jogo-entrega.zip
Remove-Item -LiteralPath $co -Recurse -Force

Write-Host "Pronto. Confira com: git status"
