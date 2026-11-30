"""Insere um sumário clicável no início do markdown consolidado da monografia.

Lê os títulos (fora de blocos de código), numera-os como o pandoc faz com
--number-sections (títulos com {-} não recebem número), dá a cada título um
identificador explícito e escreve, logo após o bloco YAML, uma seção
"Sumário" com uma linha por título (níveis 1 a 2), cada uma com link interno.
No .docx, os links viram hiperlinks para os marcadores dos títulos.

Uso: python3 scripts/sumario.py build/_monografia.md   (altera o arquivo)
"""
import re
import sys

caminho = sys.argv[1]
linhas = open(caminho, encoding="utf-8").read().split("\n")

# fim do bloco YAML inicial
fim_yaml = 0
if linhas and linhas[0] == "---":
    fim_yaml = linhas.index("---", 1) + 1

cont = [0, 0, 0, 0, 0, 0]
entradas = []
em_codigo = False
for k in range(fim_yaml, len(linhas)):
    l = linhas[k]
    if l.startswith("```"):
        em_codigo = not em_codigo
        continue
    m = None if em_codigo else re.match(r"^(#{1,6})\s+(.*?)\s*$", l)
    if not m:
        continue
    nivel, texto = len(m.group(1)), m.group(2)
    attrs = ""
    a = re.search(r"\s*\{([^}]*)\}\s*$", texto)
    if a:
        attrs, texto = a.group(1), texto[: a.start()]
    sem_numero = "-" in attrs.split() or ".unnumbered" in attrs
    if sem_numero:
        num = ""
        ident = "sec-" + re.sub(r"[^a-z0-9]+", "-", texto.lower()).strip("-")[:40]
    else:
        cont[nivel - 1] += 1
        for j in range(nivel, 6):
            cont[j] = 0
        num = ".".join(str(c) for c in cont[:nivel])
        ident = "sec-" + num.replace(".", "-")
    novos = [x for x in attrs.split() if not x.startswith("#")] + [f"#{ident}"]
    linhas[k] = f"{m.group(1)} {texto} {{{' '.join(novos)}}}"
    if nivel <= 2:
        entradas.append((nivel, num, texto, ident))

from xml.sax.saxutils import escape

# Sumário como campo TOC do Word (\\h = hiperlinks, \\o "1-2" = níveis 1 a 2). O resultado do
# campo já vem preenchido com uma linha por título, com hiperlink para o marcador; ao abrir,
# o Word atualiza o campo (updateFields, ver scripts/pos_docx.py) e acrescenta os números de página.
recuo = {1: 0, 2: 400, 3: 800}
xml = ['<w:p><w:pPr><w:pStyle w:val="PretextoTitulo"/></w:pPr><w:r><w:t>Sumário</w:t></w:r></w:p>']
for k, (nivel, num, texto, ident) in enumerate(entradas):
    limpo = re.sub(r"[$_{}^\\]", "", texto).replace(",", ",")
    rotulo = escape(f"{num} {limpo}".strip())
    ini = ""
    if k == 0:
        ini = ('<w:r><w:fldChar w:fldCharType="begin" w:dirty="true"/></w:r>'
               '<w:r><w:instrText xml:space="preserve"> TOC \\o "1-2" \\h \\z \\u </w:instrText></w:r>'
               '<w:r><w:fldChar w:fldCharType="separate"/></w:r>')
    fim = '<w:r><w:fldChar w:fldCharType="end"/></w:r>' if k == len(entradas) - 1 else ""
    negrito = "<w:b/>" if nivel == 1 else ""
    xml.append(f'<w:p><w:pPr><w:pStyle w:val="TOC{nivel}"/><w:ind w:left="{recuo[nivel]}"/></w:pPr>{ini}'
               f'<w:hyperlink w:anchor="{ident}" w:history="1"><w:r><w:rPr>{negrito}</w:rPr><w:t xml:space="preserve">{rotulo}</w:t></w:r></w:hyperlink>{fim}</w:p>')
xml.append('<w:p><w:r><w:br w:type="page"/></w:r></w:p>')
sumario = ["", "```{=openxml}"] + xml + ["```", ""]

marca = next((i for i, l in enumerate(linhas) if l.strip() == "<!-- SUMARIO -->"), None)
if marca is not None:
    linhas = linhas[:marca] + sumario + linhas[marca + 1:]
else:
    linhas = linhas[:fim_yaml] + sumario + linhas[fim_yaml:]
open(caminho, "w", encoding="utf-8").write("\n".join(linhas))
print(f"sumário: {len(entradas)} entradas")
