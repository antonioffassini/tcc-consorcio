"""Acabamento do .docx gerado pelo pandoc (chamado por scripts/build_docx.sh).

1. Formata os estilos dos elementos pré-textuais (capa, folha de rosto, resumo) e das legendas
   (Legenda Figura/Quadro/Tabela, ver scripts/listas.py), que o pandoc
   cria a partir dos blocos ::: {custom-style="..."} de text/00-pretextual.md.
2. Troca as fontes para a família Computer Modern, na versão OpenType Latin Modern (a mesma
   do LaTeX e do modelo PCS3860): LM Roman 12 no corpo, LM Sans 10 nos títulos, LM Mono 10 no
   código e Latin Modern Math nas equações. As fontes precisam estar instaladas no Windows
   (arquivos em docs/fontes/); sem elas o Word cai em outra fonte, e o PDF exportado pelo Word
   já sai com elas embutidas. A entrelinha é reescalada para manter a da Times (ver abaixo).
3. Cabeçalho corrente a partir da Introdução, como no LaTeX: "Capítulo N. Título" em itálico à
   esquerda, número da página à direita e filete abaixo. É dinâmico: campos STYLEREF leem o número
   e o título do capítulo em vigor na página (estilos de caractere Numero Capitulo e Titulo
   Capitulo, aplicados aos títulos de nível 1). Três seções: pré-textuais sem cabeçalho; capítulos
   numerados; referências e apêndices, com o título sem "Capítulo N.". A primeira seção começa
   na página 0, para que a capa não conte (NBR 14724: conta-se a partir da folha de rosto), e o
   sumário e as listas usam a mesma numeração do cabeçalho.
4. Embute no .docx as fontes do corpo, dos títulos e do código (TrueType de docs/fontes/ttf/,
   geradas por scripts/otf2ttf.py, ofuscadas como manda a ECMA-376), para que o documento
   apareça em Latin Modern em qualquer Word, mesmo sem as fontes instaladas.
5. Liga updateFields: ao abrir, o Word pergunta se atualiza os campos e preenche o sumário
   (campo TOC) com os números de página.

Uso: python3 scripts/pos_docx.py build/monografia.docx
"""
import sys
import zipfile
import shutil
from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.shared import Pt, Cm

caminho = sys.argv[1]
doc = Document(caminho)
C, J = WD_ALIGN_PARAGRAPH.CENTER, WD_ALIGN_PARAGRAPH.JUSTIFY
FORMATO = {  # estilo: (alinhamento, tamanho, negrito, maiúsculas, espaço antes, espaço depois, recuo esquerdo)
    # capa e folha de rosto no modelo da monografia PCS3860 de referência (abnTeX2): autores no alto,
    # título no meio, local e ano embaixo, em fonte sem serifa e sem caixa-alta
    "Capa Logo": (C, 12, False, False, 0, 36, None),
    "Capa Autores": (C, 12, False, False, 0, 0, None),
    "Capa Titulo": (C, 16, True, False, 220, 260, None),
    "Capa Local": (C, 12, False, False, 0, 0, None),
    "Folha Titulo": (C, 14, True, False, 90, 50, None),
    "Natureza": (J, 10, False, False, 12, 30, Cm(8)),
    "Folha Instituicao": (C, 12, False, False, 0, 0, None),
    "Folha Orientador": (C, 12, False, False, 30, 60, None),
    "Pretexto Titulo": (C, 20, False, False, 0, 30, None),
    "Palavras Chave": (J, 12, False, False, 18, 0, None),
    "Legenda Figura": (C, 12, False, False, 12, 6, None),
    "Legenda Quadro": (C, 12, False, False, 12, 6, None),
    "Legenda Tabela": (C, 12, False, False, 12, 6, None),
    "Fonte Legenda": (C, 10, False, False, 6, 12, None),
}
nomes = {s.name: s for s in doc.styles}
for nome, (al, tam, neg, mai, antes, depois, recuo) in FORMATO.items():
    st = nomes.get(nome)
    if st is None:
        continue
    pf = st.paragraph_format
    pf.alignment = al
    pf.space_before, pf.space_after = Pt(antes), Pt(depois)
    pf.first_line_indent = Cm(0)
    pf.line_spacing = 1.0 if nome in ("Natureza", "Fonte Legenda", "Legenda Figura", "Legenda Quadro", "Legenda Tabela") else 1.5
    if recuo is not None:
        pf.left_indent = recuo
    st.font.size = Pt(tam)
    st.font.bold = neg
    st.font.all_caps = mai
    st.font.italic = False
# Títulos do texto como no modelo de referência: capítulo grande, sem negrito nem caixa-alta;
# seções e subseções em tamanhos decrescentes (a fonte sem serifa é aplicada adiante)
TITULO = {"Heading 1": (20, False, False, 30, 36), "Heading 2": (14, False, False, 18, 12),
          "Heading 3": (12, False, False, 12, 6), "Heading 4": (12, False, True, 12, 6)}
for nome, (tam, neg, ita, antes, depois) in TITULO.items():
    st = nomes.get(nome)
    if st is None:
        continue
    st.font.size, st.font.bold, st.font.italic, st.font.all_caps = Pt(tam), neg, ita, False
    st.paragraph_format.space_before, st.paragraph_format.space_after = Pt(antes), Pt(depois)
doc.save(caminho)

# Fontes (estilos) e updateFields (settings)
import re
ROMANA, SEM_SERIFA, MONO, MATEMATICA = "LM Roman 12", "LM Sans 10", "LM Mono 10", "Latin Modern Math"
TITULOS = {"Title", "Subtitle", "TOCHeading", "PretextoTitulo", "CapaAutores", "CapaTitulo", "CapaLocal", "FolhaTitulo"} | {f"Heading{i}" for i in range(1, 10)}


def rfonts(nome):
    return f'<w:rFonts w:ascii="{nome}" w:hAnsi="{nome}" w:cs="{nome}" w:eastAsia="{nome}"/>'


def fontes_estilos(xml):
    xml = re.sub(r"<w:rFonts [^>]*/>", rfonts(ROMANA), xml, count=1)  # docDefaults

    def troca(m):
        sid, corpo = m.group(1), m.group(0)
        nome = SEM_SERIFA if sid in TITULOS else MONO if sid in ("VerbatimChar", "SourceCode") else ROMANA
        if "<w:rFonts" in corpo:
            return re.sub(r"<w:rFonts [^>]*/>", rfonts(nome), corpo)
        if nome == ROMANA:
            return corpo
        if "<w:rPr>" in corpo:
            return corpo.replace("<w:rPr>", "<w:rPr>" + rfonts(nome), 1)
        return corpo.replace("</w:style>", f"<w:rPr>{rfonts(nome)}</w:rPr></w:style>")

    xml = re.sub(r'<w:style [^>]*w:styleId="([^"]+)"[^>]*>.*?</w:style>', troca, xml, flags=re.S)
    # Entrelinha: o "1,5 linha" do Word multiplica a altura natural da fonte, que na Latin Modern
    # (1,407 em) é 27% maior que na Times (1,107 em). Para manter a mesma entrelinha de antes
    # (1,5 x 1,107 x 12 pt, cerca de 20 pt), os múltiplos são reescalados por 1,107/1,407.
    fator = 1.107 / 1.407
    return re.sub(r'w:line="(\d+)" w:lineRule="auto"',
                  lambda m: f'w:line="{round(int(m.group(1)) * fator)}" w:lineRule="auto"', xml)


# Cabeçalho corrente
W = 'xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main" ' \
    'xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"'
LARGURA_TEXTO = 11906 - 1701 - 1134  # A4 menos margens esquerda e direita (twips)


def campo(instr, previa, italico=True):
    rpr = '<w:rPr>' + ('<w:i/>' if italico else '') + '<w:sz w:val="22"/></w:rPr>'
    return (f'<w:r>{rpr}<w:fldChar w:fldCharType="begin"/></w:r>'
            f'<w:r>{rpr}<w:instrText xml:space="preserve"> {instr} </w:instrText></w:r>'
            f'<w:r>{rpr}<w:fldChar w:fldCharType="separate"/></w:r>'
            f'<w:r>{rpr}<w:t xml:space="preserve">{previa}</w:t></w:r>'
            f'<w:r>{rpr}<w:fldChar w:fldCharType="end"/></w:r>')


def texto(t):
    return f'<w:r><w:rPr><w:i/><w:sz w:val="22"/></w:rPr><w:t xml:space="preserve">{t}</w:t></w:r>'


def cabecalho(com_numero):
    corpo = (texto("Capítulo ") + campo('STYLEREF "Numero Capitulo"', "1") + texto(". ") if com_numero else "")
    corpo += campo('STYLEREF "Titulo Capitulo"', "Título")
    corpo += '<w:r><w:tab/></w:r>' + campo("PAGE", "1", italico=False)
    return (f'<?xml version="1.0" encoding="UTF-8" standalone="yes"?><w:hdr {W}><w:p><w:pPr>'
            '<w:pBdr><w:bottom w:val="single" w:sz="4" w:space="1" w:color="000000"/></w:pBdr>'
            f'<w:tabs><w:tab w:val="right" w:pos="{LARGURA_TEXTO}"/></w:tabs>'
            '<w:spacing w:before="0" w:after="0" w:line="240" w:lineRule="auto"/><w:ind w:firstLine="0"/><w:jc w:val="left"/>'
            f'</w:pPr>{corpo}</w:p></w:hdr>')


def marca_capitulos(doc_xml):
    """Estilos de caractere no número e no título dos títulos de nível 1 (lidos pelos STYLEREF)."""
    def um(m):
        p = m.group(0).replace('<w:rStyle w:val="SectionNumber"/>', '<w:rStyle w:val="NumeroCapitulo"/>')

        def run(r):
            x = r.group(0)
            if "<w:tab/>" in x or "NumeroCapitulo" in x:
                return x
            if x.startswith("<w:r><w:rPr>"):
                return x.replace("<w:r><w:rPr>", '<w:r><w:rPr><w:rStyle w:val="TituloCapitulo"/>', 1)
            return x.replace("<w:r>", '<w:r><w:rPr><w:rStyle w:val="TituloCapitulo"/></w:rPr>', 1)
        return re.sub(r"<w:r>.*?</w:r>", run, p)
    return re.sub(r'<w:p><w:pPr><w:pStyle w:val="Heading1"/>.*?</w:p>', um, doc_xml)


def secoes(doc_xml):
    """Quebras de seção antes do primeiro capítulo e antes das referências."""
    final = re.findall(r"<w:sectPr>.*?</w:sectPr>", doc_xml)[-1]
    pagina = re.search(r"<w:pgSz[^>]*/>", final).group(0)
    margem = re.search(r"<w:pgMar[^>]*/>", final).group(0).replace("/>", ' w:header="709" w:footer="709"/>')

    def sect(ref, numeracao=""):
        return f"<w:sectPr>{ref}{pagina}{margem}{numeracao}</w:sectPr>"
    ref = lambda rid: f'<w:headerReference w:type="default" r:id="{rid}"/>'
    titulos = [m for m in re.finditer(r'(?:<w:bookmarkStart [^>]*/>)*<w:p><w:pPr><w:pStyle w:val="Heading1"/>.*?</w:p>', doc_xml)]
    inicio = titulos[0].start()
    refs = next(m.start() for m in titulos if "NumeroCapitulo" not in m.group(0))
    quebra = '<w:p><w:r><w:br w:type="page"/></w:r></w:p>'
    antes = doc_xml[:inicio]
    if antes.endswith(quebra):  # a quebra de página do sumário vira a quebra de seção
        antes = antes[: -len(quebra)]
    doc = (antes + f"<w:p><w:pPr>{sect('', '<w:pgNumType w:start=\"0\"/>')}</w:pPr></w:p>" + doc_xml[inicio:refs]
           + f"<w:p><w:pPr>{sect(ref('rIdCab1'))}</w:pPr></w:p>" + doc_xml[refs:])
    return doc.replace(final, sect(ref("rIdCab2")))


ESTILOS_CAP = ('<w:style w:type="character" w:customStyle="1" w:styleId="NumeroCapitulo"><w:name w:val="Numero Capitulo"/></w:style>'
               '<w:style w:type="character" w:customStyle="1" w:styleId="TituloCapitulo"><w:name w:val="Titulo Capitulo"/></w:style>')
TIPO_CAB = "application/vnd.openxmlformats-officedocument.wordprocessingml.header+xml"
REL_CAB = "http://schemas.openxmlformats.org/officeDocument/2006/relationships/header"

# Fontes embutidas
import uuid, os
_AQUI = os.path.dirname(os.path.abspath(__file__))
PASTA_TTF = next((p for p in (os.path.join(_AQUI, "..", "docs", "fontes", "ttf"),
                              os.path.join(_AQUI, "..", "..", "docs", "fontes", "ttf")) if os.path.isdir(p)),
                 os.path.join(_AQUI, "..", "docs", "fontes", "ttf"))
EMBUTIDAS = {  # família: {variante do Word: arquivo}
    ROMANA: {"embedRegular": "lmroman12-regular.ttf", "embedBold": "lmroman12-bold.ttf", "embedItalic": "lmroman12-italic.ttf"},
    SEM_SERIFA: {"embedRegular": "lmsans10-regular.ttf", "embedBold": "lmsans10-bold.ttf"},
    MONO: {"embedRegular": "lmmono10-regular.ttf"},
}
REL_FONTE = "http://schemas.openxmlformats.org/officeDocument/2006/relationships/font"


def ofusca(dados, chave):
    """ECMA-376 Parte 1, 17.8.1: XOR dos 32 primeiros bytes com a chave tirada do GUID, invertida."""
    hexa = chave.strip("{}").replace("-", "")
    k = bytes(int(hexa[i:i + 2], 16) for i in range(30, -1, -2))
    cab = bytes(b ^ k[i % 16] for i, b in enumerate(dados[:32]))
    return cab + dados[32:]


def prepara_fontes():
    partes, rels, entradas, n = {}, [], {}, 0
    for familia, variantes in EMBUTIDAS.items():
        refs = ""
        for tag, arq in variantes.items():
            caminho_ttf = os.path.join(PASTA_TTF, arq)
            if not os.path.exists(caminho_ttf):
                continue
            n += 1
            chave = "{" + str(uuid.uuid4()).upper() + "}"
            partes[f"word/fonts/font{n}.odttf"] = ofusca(open(caminho_ttf, "rb").read(), chave)
            rels.append(f'<Relationship Id="rIdFonte{n}" Type="{REL_FONTE}" Target="fonts/font{n}.odttf"/>')
            refs += f'<w:{tag} r:id="rIdFonte{n}" w:fontKey="{chave}"/>'
        if refs:
            entradas[familia] = refs
    return partes, rels, entradas


def tabela_fontes(xml, entradas):
    for familia, refs in entradas.items():
        bloco = f'<w:font w:name="{familia}"><w:charset w:val="00"/><w:family w:val="auto"/><w:pitch w:val="variable"/>{refs}</w:font>'
        xml = re.sub(rf'<w:font w:name="{re.escape(familia)}"(?: [^>]*)?(?:/>|>.*?</w:font>)', "", xml, flags=re.S)
        xml = xml.replace("</w:fonts>", bloco + "</w:fonts>")
    if "xmlns:r=" not in xml[:500]:
        xml = xml.replace("<w:fonts ", '<w:fonts xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" ', 1)
    return xml


PARTES_FONTE, RELS_FONTE, ENTRADAS_FONTE = prepara_fontes()

# updateFields em word/settings.xml
tmp = caminho + ".tmp"
with zipfile.ZipFile(caminho) as zin, zipfile.ZipFile(tmp, "w", zipfile.ZIP_DEFLATED) as zout:
    for item in zin.infolist():
        dados = zin.read(item.filename)
        if item.filename == "word/settings.xml":
            if b"updateFields" not in dados:
                dados = dados.replace(b"</w:settings>", b'<w:updateFields w:val="true"/></w:settings>')
            dados = re.sub(rb'<m:mathFont m:val="[^"]*"/>', f'<m:mathFont m:val="{MATEMATICA}"/>'.encode(), dados)
            if PARTES_FONTE and b"embedTrueTypeFonts" not in dados:
                if b"<w:embedSystemFonts" in dados:  # ordem do esquema: logo antes de embedSystemFonts
                    dados = dados.replace(b"<w:embedSystemFonts", b"<w:embedTrueTypeFonts/><w:embedSystemFonts", 1)
                else:
                    dados = re.sub(rb"(<w:zoom[^>]*/>)", rb"\1<w:embedTrueTypeFonts/>", dados, count=1)
        if item.filename == "word/styles.xml":
            dados = fontes_estilos(dados.decode("utf-8")).replace("</w:styles>", ESTILOS_CAP + "</w:styles>").encode("utf-8")
        if item.filename == "word/document.xml":
            dados = secoes(marca_capitulos(dados.decode("utf-8"))).encode("utf-8")
        if item.filename == "word/_rels/document.xml.rels":
            dados = dados.replace(b"</Relationships>",
                                  f'<Relationship Id="rIdCab1" Type="{REL_CAB}" Target="header1.xml"/>'
                                  f'<Relationship Id="rIdCab2" Type="{REL_CAB}" Target="header2.xml"/></Relationships>'.encode())
        if item.filename == "word/fontTable.xml" and ENTRADAS_FONTE:
            dados = tabela_fontes(dados.decode("utf-8"), ENTRADAS_FONTE).encode("utf-8")
        if item.filename == "[Content_Types].xml":
            if b'Extension="odttf"' not in dados:
                dados = dados.replace(b"<Default ", b'<Default Extension="odttf" ContentType="application/vnd.openxmlformats-officedocument.obfuscatedFont"/><Default ', 1)
            dados = dados.replace(b"</Types>", f'<Override PartName="/word/header1.xml" ContentType="{TIPO_CAB}"/>'
                                  f'<Override PartName="/word/header2.xml" ContentType="{TIPO_CAB}"/></Types>'.encode())
        zout.writestr(item, dados)
    zout.writestr("word/header1.xml", cabecalho(True))
    zout.writestr("word/header2.xml", cabecalho(False))
    for nome, conteudo in PARTES_FONTE.items():
        zout.writestr(nome, conteudo)
    if RELS_FONTE:
        zout.writestr("word/_rels/fontTable.xml.rels",
                      '<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">'
                      + "".join(RELS_FONTE) + "</Relationships>")
shutil.move(tmp, caminho)
print("pos_docx: estilos pré-textuais, fontes Latin Modern, cabeçalho corrente, fontes embutidas e updateFields aplicados")
