#!/usr/bin/env bash
# Monta a monografia final a partir de text/ (ordem = prefixo NN-M- dos arquivos).
# Cada arquivo de text/ é uma SEÇÃO (# Título); o script insere o título do
# capítulo e rebaixa os títulos das seções um nível, para a numeração sair
# 1, 1.1, 1.1.1 (ABNT). O frontmatter de cada seção é removido do corpo.
# O capítulo 10 (conclusão) é um arquivo único e entra sem rebaixamento; 11+ são apêndices.
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p build
declare -A CAP=(
  [01]="Introdução"
  [02]="O Sistema de Consórcios"
  [03]="Revisão da literatura"
  [04]="Modelo"
  [05]="Dados"
  [06]="Simulação, verificação e calibração"
  [07]="Resultados I: comportamento calibrado"
  [08]="Resultados II: agentes que aprendem"
  [09]="Discussão"
)
TMP=build/_monografia.md
cat > "$TMP" <<'YAML'
---
lang: pt-BR
toc-title: "Sumário"
---
YAML
corpo() {  # remove o frontmatter YAML do arquivo
  awk 'NR==1 && /^---$/ {fm=1; next} fm && /^---$/ {fm=0; next} !fm' "$1"
}
corpo text/00-pretextual.md >> "$TMP"   # capa, folha de rosto, resumo, abstract; o sumário entra no marcador
for n in 01 02 03 04 05 06 07 08 09; do
  printf '\n# %s\n\n' "${CAP[$n]}" >> "$TMP"
  for f in text/${n}-*.md; do
    corpo "$f" | awk '/^```/{c=!c} !c && /^#/{print "#" $0; next} {print}' >> "$TMP"
    printf '\n\n' >> "$TMP"
  done
done
for f in text/10-*.md; do corpo "$f" >> "$TMP"; printf '\n\n' >> "$TMP"; done
printf '\n# Referências {-}\n\n::: {#refs}\n:::\n\n' >> "$TMP"
for f in text/1[1-9]-*.md; do [ -e "$f" ] && { corpo "$f" >> "$TMP"; printf '\n\n' >> "$TMP"; }; done
python3 scripts/listas.py "$TMP"    # listas de figuras, quadros e tabelas (antes do sumário)
python3 scripts/sumario.py "$TMP"
pandoc "$TMP" \
  --from markdown \
  --citeproc \
  --bibliography refs/refs.bib \
  --csl refs/abnt.csl \
  --reference-doc build/template-abnt.docx \
  --number-sections \
  -o build/monografia.docx
python3 scripts/pos_docx.py build/monografia.docx
echo "gerado: build/monografia.docx"
