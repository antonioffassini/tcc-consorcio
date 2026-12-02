"""Gera os PDFs da documentação a partir dos .md (pandoc → HTML → PDF pelo Chrome headless).

Uso, na pasta projetos/poo-jogo:  python scripts/gerar_pdfs.py
Precisa de: pandoc e o pacote Python playwright com um Chrome/Chromium instalado.
Saída: docs/pdf/*.pdf
"""
import os
import subprocess
import sys

from playwright.sync_api import sync_playwright

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DOCS = os.path.join(RAIZ, "docs")
SAIDA = os.path.join(DOCS, "pdf")
CSS = os.path.join(DOCS, "estilo-pdf.css")

DOCUMENTOS = [
    ("documentacao.md", "01-documentacao.pdf"),
    ("uml/diagramas.md", "02-diagramas-uml.pdf"),
    ("relatorio-boas-praticas.md", "03-relatorio-boas-praticas.pdf"),
    ("catalogo-padroes.md", "04-catalogo-padroes.pdf"),
    ("relatorio-testes.md", "05-relatorio-testes.pdf"),
    ("relatorio-conceitos-poo.md", "06-relatorio-conceitos-poo.pdf"),
    ("deploy.md", "07-deploy.pdf"),
]


def main(chrome=None):
    os.makedirs(SAIDA, exist_ok=True)
    with sync_playwright() as p:
        navegador = p.chromium.launch(executable_path=chrome) if chrome else p.chromium.launch()
        pagina = navegador.new_page()
        for origem, destino in DOCUMENTOS:
            md = os.path.join(DOCS, origem)
            html = md[:-3] + ".tmp.html"
            subprocess.run(["pandoc", md, "-s", "--embed-resources", "--css", CSS, "-f", "markdown",
                            "--metadata", "lang=pt-BR", "-o", html],
                           check=True, cwd=os.path.dirname(md))
            pagina.goto("file://" + html)
            pagina.pdf(path=os.path.join(SAIDA, destino), format="A4", print_background=True,
                       prefer_css_page_size=True,
                       margin={"top": "2cm", "bottom": "2.2cm", "left": "2cm", "right": "2cm"},
                       display_header_footer=True, header_template="<span></span>",
                       footer_template='<div style="font-size:8px;width:100%;text-align:center;color:#888">'
                                       '<span class="pageNumber"></span> / <span class="totalPages"></span></div>')
            os.remove(html)
            print("gerado:", destino)
        anexar_diagramas(pagina, os.path.join(SAIDA, "02-diagramas-uml.pdf"))
        navegador.close()


# Uma página por diagrama, na orientação em que ele cabe melhor; o SVG mantém o PDF vetorial.
DIAGRAMAS = [
    ("casos-de-uso", "Diagrama de casos de uso", True),
    ("classes-dominio-1", "Diagrama de classes do núcleo (1/2): agregado, estados da cota e objetos de valor", True),
    ("classes-dominio-2", "Diagrama de classes do núcleo (2/2): estratégias, eventos e aleatoriedade", False),
    ("classes-camadas", "Diagrama de classes das camadas: aplicação, contextos Partida e Pesquisa, adaptadores", False),
]


def anexar_diagramas(pagina, pdf_capa):
    from pypdf import PdfReader, PdfWriter

    escritor = PdfWriter()
    for folha in PdfReader(pdf_capa).pages:
        escritor.add_page(folha)
    for nome, titulo, paisagem in DIAGRAMAS:
        svg = os.path.join(DOCS, "uml", nome + ".svg")
        altura = "16.6cm" if paisagem else "25.4cm"
        html = (f'<html><head><meta charset="utf-8"><style>'
                f'body{{margin:0;font-family:"DejaVu Sans",sans-serif;color:#1d6b4f}}'
                f'h1{{font-size:13pt;margin:0 0 6px}}'
                f'img{{display:block;max-width:100%;max-height:{altura};margin:0 auto}}</style></head>'
                f'<body><h1>{titulo}</h1><img src="file://{svg}"></body></html>')
        temporario = os.path.join(DOCS, "uml", nome + ".tmp.html")
        with open(temporario, "w", encoding="utf-8") as f:
            f.write(html)
        pagina.goto("file://" + temporario)
        arquivo = temporario.replace(".html", ".pdf")
        pagina.pdf(path=arquivo, format="A4", landscape=paisagem, print_background=True,
                   margin={"top": "1cm", "bottom": "1cm", "left": "1cm", "right": "1cm"})
        for folha in PdfReader(arquivo).pages[:1]:
            escritor.add_page(folha)
        os.remove(temporario)
        os.remove(arquivo)
    with open(pdf_capa, "wb") as f:
        escritor.write(f)
    print("diagramas anexados a", os.path.basename(pdf_capa))


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else None)
