"""Converte uma fonte OpenType com contornos CFF (Latin Modern) para TrueType (contornos quadráticos).

O Word só embute no .docx fontes TrueType; scripts/pos_docx.py embute as versões geradas aqui
(docs/fontes/ttf/). Uso: python3 scripts/otf2ttf.py entrada.otf saida.ttf
"""
import sys
from fontTools.ttLib import TTFont, newTable
from fontTools.pens.cu2quPen import Cu2QuPen
from fontTools.pens.ttGlyphPen import TTGlyphPen
src, dst = sys.argv[1:3]
f = TTFont(src); go = f.getGlyphOrder(); gs = f.getGlyphSet()
glyf = {}
for n in go:
    p = TTGlyphPen(gs); gs[n].draw(Cu2QuPen(p, 1.0, reverse_direction=True)); glyf[n] = p.glyph()
f["loca"] = newTable("loca"); t = f["glyf"] = newTable("glyf"); t.glyphOrder = go; t.glyphs = glyf
del f["CFF "]
if "VORG" in f: del f["VORG"]
f["maxp"] = newTable("maxp"); m = f["maxp"]
m.tableVersion = 0x00010000; m.maxZones = 1
for k in ("maxTwilightPoints maxStorage maxFunctionDefs maxInstructionDefs maxStackElements maxSizeOfInstructions maxComponentElements maxPoints maxContours maxCompositePoints maxCompositeContours maxComponentDepth").split(): setattr(m, k, 0)
f["head"].indexToLocFormat = 0; f["head"].glyphDataFormat = 0
f["post"].formatType = 2.0; f["post"].extraNames = []; f["post"].mapping = {}; f["post"].glyphOrder = go
f.sfntVersion = "\x00\x01\x00\x00"
f.save(dst)
