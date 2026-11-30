<#
.SYNOPSIS
  Compara a visão do git (HEAD, índice, ignorados) com a árvore real do disco.

.EXAMPLE
  powershell -ExecutionPolicy Bypass -File scripts\git-vs-disco.ps1
  powershell -ExecutionPolicy Bypass -File scripts\git-vs-disco.ps1 -Fetch -Detalhe
#>
param(
  [switch]$Fetch,     # roda git fetch antes, para comparar com o remoto
  [switch]$Detalhe,   # lista os arquivos de cada categoria (senão, só os 15 primeiros)
  [string]$Relatorio  # caminho opcional para salvar o relatório em texto
)

$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = [Text.Encoding]::UTF8
$OutputEncoding = [Text.Encoding]::UTF8

function G { param([Parameter(ValueFromRemainingArguments)]$a) & git -c core.quotepath=off @a }
function Titulo($t) { Write-Host ""; Write-Host ("== " + $t + " " + ("=" * [Math]::Max(0, 60 - $t.Length))) -ForegroundColor Cyan }
function Lista($itens, $cor) {
  $n = @($itens).Count
  if ($n -eq 0) { Write-Host "  (nenhum)" -ForegroundColor DarkGray; return }
  $mostra = if ($Detalhe) { $itens } else { $itens | Select-Object -First 15 }
  $mostra | ForEach-Object { Write-Host "  $_" -ForegroundColor $cor }
  if (-not $Detalhe -and $n -gt 15) { Write-Host "  … e mais $($n - 15) (use -Detalhe)" -ForegroundColor DarkGray }
}

# ---------- raiz do repositório ----------
$root = (G rev-parse --show-toplevel).Trim()
if (-not $root) { throw "Não estou dentro de um repositório git." }
Set-Location $root
$rootWin = (Resolve-Path $root).Path

if ($Fetch) { G fetch --quiet }

Titulo "Repositório"
Write-Host ("  pasta    : " + $rootWin)
$url = & git remote get-url origin 2>$null
Write-Host ("  remoto   : origin -> " + $(if ($url) { $url } else { '(sem origin)' }))
$branch = (G rev-parse --abbrev-ref HEAD).Trim()
Write-Host ("  branch   : " + $branch)
Write-Host ("  HEAD     : " + (G log -1 --format='%h  %ad  %an  %s' --date=format:'%d/%m %H:%M'))
$up = G rev-parse --abbrev-ref --symbolic-full-name '@{u}' 2>$null
if ($LASTEXITCODE -eq 0 -and $up) {
  $ab = (G rev-list --left-right --count "HEAD...$up").Trim() -split '\s+'
  $cor = if ($ab[0] -eq '0' -and $ab[1] -eq '0') { 'Green' } else { 'Yellow' }
  Write-Host ("  vs $up : $($ab[0]) commit(s) à frente, $($ab[1]) atrás" + $(if (-not $Fetch) { '  (sem -Fetch: remoto da última busca)' })) -ForegroundColor $cor
} else { Write-Host "  sem upstream configurado" -ForegroundColor Yellow }

# ---------- coleta ----------
$disco = Get-ChildItem -LiteralPath $rootWin -Recurse -File -Force -ErrorAction SilentlyContinue |
  Where-Object { $_.FullName -notmatch '[\\/]\.git([\\/]|$)' } |
  ForEach-Object { $_.FullName.Substring($rootWin.Length + 1) -replace '\\', '/' }
$setDisco  = [Collections.Generic.HashSet[string]]::new([string[]]$disco, [StringComparer]::OrdinalIgnoreCase)

$head      = @(G ls-tree -r --name-only HEAD)
$indice    = @(G ls-files)
$naoRastr  = @(G ls-files --others --exclude-standard)
$ignorados = @(G ls-files --others --ignored --exclude-standard)
$status    = @(G status --porcelain=v1 --untracked-files=no)

$setIgn = [Collections.Generic.HashSet[string]]::new([string[]]$ignorados, [StringComparer]::OrdinalIgnoreCase)
$sumiuDoDisco = $indice | Where-Object { -not $setDisco.Contains($_) }
$modificados  = $status | Where-Object { $_ -match '^.M|^M' } | ForEach-Object { $_.Substring(3) }
$preparados   = $status | Where-Object { $_ -match '^[MADR]' } | ForEach-Object { $_.Substring(3) }
$rastreadoIgn = $indice | Where-Object { $setIgn.Contains($_) }

# ---------- resumo por pasta de topo ----------
Titulo "Por pasta de topo (arquivos)"
function Topo($p) { if ($p -match '/') { ($p -split '/')[0] + '/' } else { '(raiz)' } }
$todas = @($disco) + @($indice) | ForEach-Object { Topo $_ } | Sort-Object -Unique
$linhas = foreach ($t in $todas) {
  $d = @($disco     | Where-Object { (Topo $_) -eq $t }).Count
  $h = @($head      | Where-Object { (Topo $_) -eq $t }).Count
  $i = @($indice    | Where-Object { (Topo $_) -eq $t }).Count
  $n = @($naoRastr  | Where-Object { (Topo $_) -eq $t }).Count
  $g = @($ignorados | Where-Object { (Topo $_) -eq $t }).Count
  $ok = if ($d -eq ($i + $n + $g) -and $h -eq $i) { 'ok' } else { '≠' }
  [pscustomobject]@{ Pasta = $t; Disco = $d; HEAD = $h; Indice = $i; NaoRastreado = $n; Ignorado = $g; Bate = $ok }
}
$linhas | Format-Table -AutoSize | Out-String -Width 200 | Write-Host

# ---------- divergências ----------
Titulo "No disco, fora do git e não ignorados (candidatos a git add)"
Lista $naoRastr 'Yellow'

Titulo "No git, mas apagados do disco"
Lista $sumiuDoDisco 'Red'

Titulo "Modificados e ainda não commitados"
Lista $modificados 'Yellow'

Titulo "Preparados (git add feito, falta commit)"
Lista $preparados 'Green'

Titulo "Rastreados apesar de casar com o .gitignore"
Lista $rastreadoIgn 'Magenta'

# ---------- regras do projeto ----------
Titulo "Regras do CLAUDE.md"
$proibidos = $indice | Where-Object { $_ -match '^(tcc/)?data/processed/(?!\.gitkeep$)|(^|/)\.venv/|(^|/)target/|(^|/)build/monografia\.(docx|pdf)$|(^|/)~\$' }
if ($proibidos) { Write-Host "  [X] arquivos que nunca deveriam estar no git:" -ForegroundColor Red; Lista $proibidos 'Red' }
else { Write-Host "  [ok] nada de data/processed, .venv, target ou build/monografia no git" -ForegroundColor Green }

$esperados = 'CLAUDE.md','ESTADO.md','CONTEXT.md','Makefile','docs/estrutura.tsv','scripts/audit.py',
             'projetos/VISAO-INTEGRADA.md','projetos/PROMPTS.md','projetos/poo-jogo/PLANO.md',
             'projetos/seminario-tapoo/PLANO.md','projetos/ia-reclamacoes/PLANO.md'
foreach ($e in $esperados) {
  $noDisco = $setDisco.Contains($e); $noGit = $indice -contains $e
  $cor = if ($noDisco -and $noGit) { 'Green' } elseif ($noDisco) { 'Yellow' } else { 'Red' }
  Write-Host ("  {0,-38} disco:{1,-5} git:{2}" -f $e, $noDisco, $noGit) -ForegroundColor $cor
}
if (Test-Path (Join-Path $rootWin 'tcc')) { Write-Host "  [!] existe uma pasta tcc/ — o CLAUDE.md diz que o TCC fica na raiz" -ForegroundColor Red }

$secoesTsv  = @(Get-Content (Join-Path $rootWin 'docs/estrutura.tsv') -Encoding UTF8 | Select-Object -Skip 1 | Where-Object { $_.Trim() } | ForEach-Object { ($_ -split "`t")[1] + '.md' })
$secoesText = @(Get-ChildItem (Join-Path $rootWin 'text') -Filter *.md | ForEach-Object Name)
$faltam = $secoesTsv  | Where-Object { $secoesText -notcontains $_ }
$sobram = $secoesText | Where-Object { $secoesTsv  -notcontains $_ }
Write-Host ("  manifesto: {0} seções; text/: {1} arquivos" -f $secoesTsv.Count, $secoesText.Count) -ForegroundColor $(if (-not $faltam -and -not $sobram) { 'Green' } else { 'Yellow' })
if ($faltam) { Write-Host "  no manifesto sem arquivo:" -ForegroundColor Yellow; Lista $faltam 'Yellow' }
if ($sobram) { Write-Host "  em text/ fora do manifesto (o pandoc vai montar):" -ForegroundColor Yellow; Lista $sobram 'Yellow' }

# ---------- veredito ----------
Titulo "Veredito"
$problemas = @($naoRastr).Count + @($sumiuDoDisco).Count + @($modificados).Count + @($proibidos).Count
if ($problemas -eq 0) { Write-Host "  Git e disco têm a mesma árvore." -ForegroundColor Green }
else {
  Write-Host ("  {0} não rastreados · {1} apagados · {2} modificados · {3} proibidos no git" -f @($naoRastr).Count, @($sumiuDoDisco).Count, @($modificados).Count, @($proibidos).Count) -ForegroundColor Yellow
  Write-Host "  Para ver tudo: rode com -Detalhe. Para commitar: git add <arquivos> ; git commit -m '[TCC] …' ; git push" -ForegroundColor DarkGray
}

if ($Relatorio) {
  [pscustomobject]@{
    gerado = (Get-Date).ToString('s'); branch = $branch
    nao_rastreados = $naoRastr; apagados = $sumiuDoDisco; modificados = $modificados
    preparados = $preparados; proibidos = $proibidos; por_pasta = $linhas
  } | ConvertTo-Json -Depth 4 | Set-Content -Encoding UTF8 $Relatorio
  Write-Host "  Relatório salvo em $Relatorio" -ForegroundColor DarkGray
}
