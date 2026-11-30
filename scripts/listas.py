"""Insere as listas de figuras, quadros e tabelas antes do sumário (ABNT NBR 14724).

Cada legenda do texto escrita como linha isolada em negrito no markdown ("**Figura 6.1 — ...**",
"**Quadro ...**", "**Tabela ...**") ganha um estilo de parágrafo próprio (Legenda Figura,
Legenda Quadro, Legenda Tabela), sem negrito, e um marcador. As linhas de fonte
logo abaixo das ilustrações e tabelas ganham o estilo Fonte Legenda. Cada lista é um campo TOC do Word que
coleta os parágrafos com aquele estilo (\\t "Legenda Figura;1"), com hiperlinks (\\h).
O resultado do campo vem preenchido, com links para os marcadores; ao abrir, o Word
atualiza os campos (updateFields, ver scripts/pos_docx.py) e põe os números de página.
Legenda nova ou renumerada entra sozinha na próxima atualização.

Uso: python3 scripts/listas.py build/_monografia.md   (altera o arquivo; rodar antes de sumario.py)
"""
import re
import sys
from xml.sax.saxutils import escape

caminho = sys.argv[1]
linhas = open(caminho, encoding="utf-8").read().split("\n")

TIPOS = [("Figura", "Lista de figuras"), ("Quadro", "Lista de quadros"), ("Tabela", "Lista de tabelas")]
entradas = {t: [] for t, _ in TIPOS}
padrao = re.compile(r"^\*\*((Figura|Quadro|Tabela) ((?:\d+|[A-Z])\.\d+) — .*?)\*\*\s*$")


def limpo(texto):
    """Texto da legenda sem marcação de markdown nem de LaTeX, para a entrada pré-preenchida."""
    t = re.sub(r"\\(mathcal|mathrm|text)\{([^}]*)\}", r"\2", texto)
    t = t.replace("{,}", ",").replace("\\Theta", "Θ").replace("\\theta", "θ").replace("\\beta", "β")
    t = t.replace("R$", "R\x00")
    t = re.sub(r"[$`{}\\]", "", t)
    t = t.replace("R\x00", "R$")
    t = re.sub(r"\^(\w+)", r"\1", t).replace("_", "")
    return t.strip()


em_codigo = False
for k, l in enumerate(linhas):
    if l.startswith("```"):
        em_codigo = not em_codigo
        continue
    m = None if em_codigo else padrao.match(l)
    if not m:
        continue
    texto, tipo, num = m.groups()
    ident = f"{tipo.lower()}-{num.replace('.', '-')}"
    entradas[tipo].append((limpo(texto), ident))
    linhas[k] = f'::: {{custom-style="Legenda {tipo}"}}\n[{texto}]{{#{ident}}}\n:::'

# Linha de fonte logo abaixo de figura ou tabela ("Fonte: ...", ou nota que contém "Fonte:"):
# estilo próprio, centralizado, em corpo menor (ver scripts/pos_docx.py).
em_codigo = False
anterior = ""
for k, l in enumerate(linhas):
    if l.startswith("```"):
        em_codigo = not em_codigo
    if em_codigo or not l.strip():
        continue
    depois_de_ilustracao = anterior.startswith("![") or anterior.startswith("|")
    if re.match(r"^Fontes?: ", l) or (depois_de_ilustracao and "Fonte" in l and ":" in l):
        linhas[k] = f'::: {{custom-style="Fonte Legenda"}}\n{l}\n:::'
    anterior = l

xml = []
for tipo, titulo in TIPOS:
    itens = entradas[tipo]
    if not itens:
        continue
    xml.append(f'<w:p><w:pPr><w:pStyle w:val="PretextoTitulo"/></w:pPr><w:r><w:t>{titulo}</w:t></w:r></w:p>')
    for k, (rotulo, ident) in enumerate(itens):
        ini = ""
        if k == 0:
            ini = ('<w:r><w:fldChar w:fldCharType="begin" w:dirty="true"/></w:r>'
                   f'<w:r><w:instrText xml:space="preserve"> TOC \\h \\z \\t "Legenda {tipo};1" </w:instrText></w:r>'
                   '<w:r><w:fldChar w:fldCharType="separate"/></w:r>')
        fim = '<w:r><w:fldChar w:fldCharType="end"/></w:r>' if k == len(itens) - 1 else ""
        xml.append(f'<w:p><w:pPr><w:pStyle w:val="TOC1"/></w:pPr>{ini}'
                   f'<w:hyperlink w:anchor="{ident}" w:history="1"><w:r><w:t xml:space="preserve">{escape(rotulo)}</w:t></w:r></w:hyperlink>{fim}</w:p>')
    xml.append('<w:p><w:r><w:br w:type="page"/></w:r></w:p>')
bloco = ["", "```{=openxml}"] + xml + ["```", ""]

marca = next(i for i, l in enumerate(linhas) if l.strip() == "<!-- SUMARIO -->")
linhas = linhas[:marca] + bloco + linhas[marca:]
open(caminho, "w", encoding="utf-8").write("\n".join(linhas))
print("listas: " + ", ".join(f"{len(v)} {t.lower()}s" for t, v in entradas.items()))
