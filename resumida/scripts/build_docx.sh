#!/usr/bin/env bash
# Monta a monografia final a partir de text/ (ordem = prefixo NN-M- dos arquivos).
# Cada arquivo de text/ é uma SEÇÃO (# Título); o script insere o título do
# capítulo e rebaixa os títulos das seções um nível, para a numeração sair
# 1, 1.1, 1.1.1 (ABNT). O frontmatter de cada seção é removido do corpo.
# Capítulos 4 e 5 têm grupos (NN-G-0) com subseções (NN-G-K); 11+ são apêndices.
# Versão resumida: roda de resumida/ e usa refs/, results/ e docs/ da raiz do repositório
# (sem links simbólicos, para funcionar no Windows); grava build/monografia-resumida.docx na raiz.
set -euo pipefail
cd "$(dirname "$0")/.."
RAIZ=..
mkdir -p "$RAIZ/build"
declare -A CAP=(
  [01]="Introdução"
  [02]="O Sistema de Consórcios"
  [03]="Revisão da literatura"
  [04]="Experimento estático: comportamento de lance calibrado"
  [05]="Experimento com agentes que aprendem o lance"
  [06]="Discussão e conclusões"
)
TMP=$RAIZ/build/_resumida.md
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
for n in 01 02 03 04 05 06; do
  printf '\n# %s\n\n' "${CAP[$n]}" >> "$TMP"
  for f in text/${n}-*.md; do
    b=$(basename "$f" .md)
    # NN-0-nome: abertura do capítulo (sem título); NN-G-0-nome: título de grupo (seção);
    # NN-G-K-nome (K>0): subseção do grupo (rebaixa dois níveis); NN-K-nome: seção (rebaixa um nível)
    if [[ $b =~ ^[0-9]{2}-0- ]]; then nivel=0
    elif [[ $b =~ ^[0-9]{2}-[0-9]+-0- ]]; then nivel=1
    elif [[ $b =~ ^[0-9]{2}-[0-9]+-[0-9]+- ]]; then nivel=2
    else nivel=1; fi
    pref=$(printf '%*s' "$nivel" '' | tr ' ' '#')
    corpo "$f" | awk -v p="$pref" '/^```/{c=!c} !c && /^#/{print p $0; next} {print}' >> "$TMP"
    printf '\n\n' >> "$TMP"
  done
done
printf '\n# Referências {-}\n\n::: {#refs}\n:::\n\n' >> "$TMP"
for f in text/1[1-9]-*.md; do [ -e "$f" ] && { corpo "$f" >> "$TMP"; printf '\n\n' >> "$TMP"; }; done
python3 scripts/listas.py "$TMP"    # listas de figuras, quadros e tabelas (antes do sumário)
python3 scripts/sumario.py "$TMP"
pandoc "$TMP" \
  --from markdown \
  --citeproc \
  --resource-path "$RAIZ" \
  --bibliography "$RAIZ/refs/refs.bib" \
  --csl "$RAIZ/refs/abnt.csl" \
  --reference-doc "$RAIZ/build/template-abnt.docx" \
  --number-sections \
  -o "$RAIZ/build/monografia-resumida.docx"
python3 scripts/pos_docx.py "$RAIZ/build/monografia-resumida.docx"
echo "gerado: $RAIZ/build/monografia-resumida.docx"
