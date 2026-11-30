"""Renumeração das hipóteses depois da retirada de H1 (29/11): H2->H1, H3->H2, H4->H3, H5->H4,
e dos arquivos de resultado: h1_* -> estatica_*, h2_* -> h1_*, ..., h5_* -> h4_*; fig_h1 -> fig_estatica."""
import re, sys, os

def seg(nome):
    return re.sub(r"(^|_)h([1-5])(?=_|\.|$)",
                  lambda m: m.group(1) + ("estatica" if m.group(2) == "1" else f"h{int(m.group(2)) - 1}"), nome)

def caminho(p):
    return "/".join(seg(x) for x in p.split("/"))

def rotulos(s):
    # rótulos de hipótese no texto: H2..H5 -> H1..H4 (H1 já foi retirado à mão)
    return re.sub(r"\bH([2-5])\b", lambda m: f"H{int(m.group(1)) - 1}", s)

def texto(s):
    s = re.sub(r"results/[A-Za-z0-9_./{}<>*-]+", lambda m: caminho(m.group(0)), s)
    return rotulos(s)

if __name__ == "__main__":
    for a in sys.argv[1:]:
        s = open(a, encoding="utf-8").read(); t = texto(s)
        if t != s:
            open(a, "w", encoding="utf-8").write(t); print("alterado", os.path.basename(a))
