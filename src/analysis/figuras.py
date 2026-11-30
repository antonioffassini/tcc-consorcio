"""Figuras da monografia (results/figuras/*.png).

Todas as figuras com números leem os CSVs de results/; as figuras conceituais
(diagramas) não carregam números do modelo. O exemplo da assembleia em números
é calculado aqui e gravado em results/exemplo_assembleia.csv.

Uso: python -m src.analysis.figuras
"""
from __future__ import annotations

from pathlib import Path

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from matplotlib.patches import FancyBboxPatch, FancyArrowPatch
import pandas as pd

RES = Path("results")
OUT = RES / "figuras"
AZUL, LARANJA, CINZA, ESCURO, CLARO = "#2557C7", "#C2551F", "#9AA3B2", "#14213D", "#E6EBF2"
plt.rcParams.update({"font.family": "DejaVu Sans", "font.size": 10, "axes.spines.top": False,
                     "axes.spines.right": False, "savefig.dpi": 200, "savefig.bbox": "tight"})


def _caixa(ax, x, y, w, h, texto, cor=CLARO, borda=AZUL, fs=9, negrito=False, cor_texto=ESCURO):
    ax.add_patch(FancyBboxPatch((x, y), w, h, boxstyle="round,pad=0.02,rounding_size=0.04",
                                fc=cor, ec=borda, lw=1.4))
    ax.text(x + w / 2, y + h / 2, texto, ha="center", va="center", fontsize=fs, color=cor_texto,
            weight="bold" if negrito else "normal", wrap=True)


def _seta(ax, x1, y1, x2, y2, cor=ESCURO, estilo="-|>", ls="-"):
    ax.add_patch(FancyArrowPatch((x1, y1), (x2, y2), arrowstyle=estilo, mutation_scale=12, color=cor, lw=1.3, ls=ls))


def _tela(w=10, h=3.2):
    fig, ax = plt.subplots(figsize=(w, h))
    ax.set_xlim(0, w); ax.set_ylim(0, h); ax.axis("off")
    return fig, ax


# ------------------------------------------------------------------ diagramas conceituais

def caminho_dinheiro():
    fig, ax = _tela(10, 3.6)
    _caixa(ax, 0.2, 1.1, 2.2, 1.4, "Cotas do grupo\n(em dia, contempladas,\nexcluídas)")
    _caixa(ax, 3.6, 0.9, 2.4, 1.8, "Fundo comum\nparcelas do mês\n+ lances pagos\n+ saldo anterior", cor="#FDFCF9")
    _seta(ax, 2.4, 1.8, 3.6, 1.8); ax.text(3.0, 2.0, "parcela", ha="center", fontsize=8)
    saidas = [("Sorteio: crédito a uma cota ativa", AZUL), ("Lance: crédito a quem mais oferta", "#B07A1A"),
              ("Excluídas: restituição por sorteio", LARANJA), ("Sobra: novo sorteio ou mês seguinte", CINZA)]
    for k, (t, c) in enumerate(saidas):
        y = 2.75 - k * 0.78
        _caixa(ax, 7.0, y, 2.9, 0.6, t, cor="#FDFCF9", borda=c, fs=8)
        _seta(ax, 6.0, 1.8, 7.0, y + 0.3, cor=c)
    fig.savefig(OUT / "fig_caminho_dinheiro.png"); plt.close(fig)


def metodologia():
    fig, ax = _tela(10, 2.6)
    blocos = [("MEDIR", "1 Dados\n2 Fatos e momentos"), ("CONSTRUIR", "3 Modelo\n4 Simulador"),
              ("CONFIAR", "5 Verificar, calibrar\ne validar (H1)"), ("RESPONDER", "6 Comparar regras (H2)\n7 Agentes (H3, H4)")]
    for k, (t, s) in enumerate(blocos):
        x = 0.15 + k * 2.5
        _caixa(ax, x, 0.35, 2.1, 1.55, "", cor="#FDFCF9" if k < 3 else "#F6EAD8", borda=AZUL if k < 3 else "#B07A1A")
        ax.text(x + 1.05, 1.6, t, ha="center", fontsize=9, weight="bold", color=AZUL if k < 3 else "#8A5A0A")
        ax.text(x + 1.05, 0.95, s, ha="center", va="center", fontsize=8.5, color=ESCURO)
        if k < 3:
            _seta(ax, x + 2.12, 1.12, x + 2.48, 1.12)
    ax.text(5, 2.35, "Construir um consórcio simulado, ajustá-lo aos dados do Banco Central e só então trocar a regra",
            ha="center", fontsize=9, style="italic", color=ESCURO)
    fig.savefig(OUT / "fig_metodologia.png"); plt.close(fig)


def assembleia_fluxo():
    fig, ax = _tela(10, 2.4)
    passos = ["1 Arrecadação\ndas parcelas", "2 Sorteio de uma\ncota ativa (κ = 1)", "3 Sorteio das\nexcluídas (teto r̄)",
              "4 Lance com o\nsaldo restante", "5 Sorteio da sobra\n(conforme contrato)", "6 Atrasos, exclusão\ne recolocação"]
    for k, p in enumerate(passos):
        x = 0.1 + k * 1.65
        novo = k in (2, 4)
        _caixa(ax, x, 0.6, 1.45, 1.1, p, cor="#FDFCF9", borda=LARANJA if novo else AZUL, fs=8)
        if k < len(passos) - 1:
            _seta(ax, x + 1.46, 1.15, x + 1.64, 1.15)
    ax.text(5, 0.2, "Em laranja, etapas fixadas pela leitura dos regulamentos (19 e 22/11)", ha="center", fontsize=8, color=LARANJA)
    fig.savefig(OUT / "fig_assembleia_fluxo.png"); plt.close(fig)


def smm():
    fig, ax = _tela(10, 3.0)
    _caixa(ax, 0.2, 1.7, 2.0, 0.9, "Parâmetros Θ\n(φ₀, φ₁, r̄)")
    _caixa(ax, 3.0, 1.7, 2.2, 0.9, "Simular os 543 grupos\ndo desenho (3 réplicas)")
    _caixa(ax, 6.0, 1.7, 2.0, 0.9, "Momentos simulados\nno grão do Bacen")
    _caixa(ax, 6.0, 0.3, 2.0, 0.9, "Distância Q\n(ponderada por 1/Var)", cor="#FDFCF9")
    _caixa(ax, 3.0, 0.3, 2.2, 0.9, "Otimizador propõe\nnovo Θ (grade e\nNelder-Mead)", cor="#FDFCF9")
    _caixa(ax, 8.4, 0.3, 1.45, 0.9, "Momentos\ndo Bacen", cor="#F6EAD8", borda="#B07A1A")
    _seta(ax, 2.2, 2.15, 3.0, 2.15); _seta(ax, 5.2, 2.15, 6.0, 2.15); _seta(ax, 7.0, 1.7, 7.0, 1.2)
    _seta(ax, 8.4, 0.75, 8.0, 0.75); _seta(ax, 6.0, 0.75, 5.2, 0.75); _seta(ax, 3.0, 0.75, 1.2, 1.7)
    fig.savefig(OUT / "fig_smm.png"); plt.close(fig)


def qlearning():
    fig, ax = _tela(10, 3.0)
    _caixa(ax, 0.2, 1.6, 2.1, 1.0, "Estado s\nurgência, liquidez,\nprazo, lance de corte")
    _caixa(ax, 3.0, 1.6, 2.1, 1.0, "Ação a\nlance de 0 a 50%\n(ε: ao acaso)")
    _caixa(ax, 5.8, 1.6, 2.1, 1.0, "Assembleias\no simulador roda\no grupo")
    _caixa(ax, 5.8, 0.2, 2.1, 1.0, "Recompensa\nutilidade realizada\nna contemplação", cor="#F6EAD8", borda="#B07A1A")
    _caixa(ax, 3.0, 0.2, 2.1, 1.0, "Atualiza Q(s, a)\nmédia das utilidades\nobservadas", cor="#FDFCF9")
    _caixa(ax, 8.4, 0.9, 1.45, 1.0, "Tabela Q\n240 × 11\ncompartilhada", cor=ESCURO, borda=ESCURO, cor_texto="#F6F4EE")
    _seta(ax, 2.3, 2.1, 3.0, 2.1); _seta(ax, 5.1, 2.1, 5.8, 2.1); _seta(ax, 6.85, 1.6, 6.85, 1.2)
    _seta(ax, 5.8, 0.7, 5.1, 0.7); _seta(ax, 3.0, 0.7, 1.25, 1.6); _seta(ax, 7.9, 1.4, 8.4, 1.4, cor=CINZA, ls="--")
    fig.savefig(OUT / "fig_qlearning.png"); plt.close(fig)


def conjuntos():
    fig, ax = _tela(10, 2.2)
    etapas = [("Família de desenhos\nregistrada antes", AZUL), ("Conjunto A\nescolhe a melhor", LARANJA),
              ("Conjunto B\ngrupos e sementes novos", AZUL), ("Robustez\nsorteios de Θ,\nformas, sementes", AZUL)]
    for k, (t, c) in enumerate(etapas):
        x = 0.15 + k * 2.5
        _caixa(ax, x, 0.5, 2.1, 1.1, t, cor="#FDFCF9", borda=c, fs=8.5)
        if k < 3:
            _seta(ax, x + 2.12, 1.05, x + 2.48, 1.05)
    fig.savefig(OUT / "fig_conjuntos.png"); plt.close(fig)


# ------------------------------------------------------------------ figuras com números

def exemplo_assembleia():
    """Exemplo ilustrativo: 400 cotas, crédito de R$ 200 mil, prazo de 200 meses, um lance de 30%."""
    N, C, T, lance = 400, 200.0, 200, 0.30
    arrec = N * C / T
    passos = [("Arrecadado", arrec), ("Sorteio", -C), ("Lance: crédito", -C), ("Lance: antecipação", lance * C)]
    sobra = sum(v for _, v in passos)
    df = pd.DataFrame(passos + [("Sobra", sobra)], columns=["etapa", "valor_mil_reais"])
    df.to_csv(RES / "exemplo_assembleia.csv", index=False)
    fig, ax = plt.subplots(figsize=(7.5, 3.4))
    acum = 0.0
    for k, (e, v) in enumerate(passos):
        base = acum if v >= 0 else acum + v
        ax.bar(k, abs(v), bottom=base, color=AZUL if v > 0 else LARANJA, width=0.6)
        ax.text(k, base + abs(v) + 6, f"{v:+.0f}", ha="center", fontsize=9)
        acum += v
    ax.bar(len(passos), sobra, color=CINZA, width=0.6); ax.text(len(passos), sobra + 6, f"{sobra:.0f}", ha="center", fontsize=9)
    ax.set_xticks(range(len(passos) + 1)); ax.set_xticklabels([e for e, _ in passos] + ["Sobra"], fontsize=8.5)
    ax.set_ylabel("R$ mil"); ax.set_ylim(0, arrec * 1.12)
    fig.savefig(OUT / "fig_assembleia_cascata.png"); plt.close(fig)


def ajuste():
    m = pd.read_csv(RES / "calibracao_momentos.csv")
    rot = {"frac_lance_media": "Fração por lance\n(média)", "frac_lance_dp": "Fração por lance\n(desvio)",
           "taxa_contempl_q50": "Taxa de contemplação\n(mediana, ×100)", "frac_sorteio_excluidos": "Sorteios para\nexcluídas"}
    m = m[m.momento.isin(rot)]
    esc = m.momento.map(lambda k: 100 if k == "taxa_contempl_q50" else 1)
    fig, ax = plt.subplots(figsize=(8, 3.2))
    x = range(len(m))
    ax.bar([i - 0.18 for i in x], m.dado * esc, 0.36, yerr=2 * m.ep_dado * esc, color=CINZA, label="Bacen (± 2 e.p.)", capsize=3)
    ax.bar([i + 0.18 for i in x], m.simulado_direto * esc, 0.36, color=AZUL, label="Modelo calibrado")
    ax.set_xticks(list(x)); ax.set_xticklabels([rot[k] for k in m.momento], fontsize=8.5); ax.legend(frameon=False, fontsize=8.5)
    fig.savefig(OUT / "fig_ajuste.png"); plt.close(fig)


def _barras(ax, df, criterio, rotulos, titulo, bom):
    d = df[df.criterio == criterio].set_index("mecanismo").loc[list(rotulos)]
    y = range(len(d))
    for i, (_, r) in enumerate(d.iterrows()):
        fav = (r.pct_ic_inf > 0) if bom > 0 else (r.pct_ic_sup < 0)
        desf = (r.pct_ic_sup < 0) if bom > 0 else (r.pct_ic_inf > 0)
        cor = AZUL if fav else (LARANJA if desf else CINZA)
        ax.barh(i, r.pct, color=cor, height=0.55)
        ax.errorbar(r.pct, i, xerr=[[r.pct - r.pct_ic_inf], [r.pct_ic_sup - r.pct]], fmt="none", ecolor=ESCURO, capsize=3, lw=1)
    ax.axvline(0, color=ESCURO, lw=0.8); ax.set_yticks(list(y)); ax.set_yticklabels(list(rotulos.values()), fontsize=8.5)
    ax.invert_yaxis(); ax.set_title(titulo, fontsize=9.5); ax.set_xlabel("% do nível de M0", fontsize=8.5)


def h2():
    a = pd.read_csv(RES / "h2_relativas_sobra_reg.csv"); b = pd.read_csv(RES / "m3_relativas_B.csv")
    df = pd.concat([a[a.mecanismo == "M1_beta1"], b])
    rot = {"M1_beta1": "M1 (β = 1)", "M2": "M2", "M3rs_p0.05": "M3ʳˢ(0,05)"}
    fig, axs = plt.subplots(1, 3, figsize=(10, 2.8))
    for ax, (c, t, bom) in zip(axs, [("W", "Bem-estar W (↑)", 1), ("E", "Dispersão E (↓)", -1), ("S", "Instabilidade S (↓)", -1)]):
        _barras(ax, df, c, rot, t, bom)
    fig.tight_layout(); fig.savefig(OUT / "fig_h2.png"); plt.close(fig)


def decomposicao():
    df = pd.read_csv(RES / "m3_decomposicao_B.csv")
    rot = {"M3x_p0_b0_s1_a1": "D1: pay-as-bid + sobra", "M3x_p0.05_b0_s1_a1": "D2: D1 + lance mínimo",
           "M3rs_p0.05": "M3ʳˢ(0,05): D2 + preço uniforme"}
    fig, axs = plt.subplots(1, 2, figsize=(10, 2.4))
    for ax, (c, t, bom) in zip(axs, [("W", "Bem-estar W (↑)", 1), ("E", "Dispersão E (↓)", -1)]):
        _barras(ax, df, c, rot, t, bom)
    fig.tight_layout(); fig.savefig(OUT / "fig_decomposicao.png"); plt.close(fig)


def estatica():
    d = pd.read_csv(RES / "agentes" / "estatica_detalhe.csv")
    fases = {3: "início", 2: "2º quarto", 1: "3º quarto", 0: "fim"}
    fig, axs = plt.subplots(1, 2, figsize=(9, 2.9), sharey=True)
    for ax, q, t in zip(axs, (0, 4), ("1º quintil de urgência (baixa)", "5º quintil de urgência (alta)")):
        s = d[d.tq == q].set_index("rb").loc[[3, 2, 1, 0]]
        ax.plot(range(4), s.lance_estatico, "o--", color=CINZA, label="Teoria estática")
        ax.plot(range(4), s.lance_aprendido, "o-", color=AZUL, label="Lance aprendido")
        ax.set_xticks(range(4)); ax.set_xticklabels([fases[k] for k in [3, 2, 1, 0]], fontsize=8.5); ax.set_title(t, fontsize=9.5)
    axs[0].set_ylabel("lance, fração do crédito"); axs[0].legend(frameon=False, fontsize=8.5)
    fig.tight_layout(); fig.savefig(OUT / "fig_estatica.png"); plt.close(fig)


def h3_h4():
    h3 = pd.read_csv(RES / "agentes" / "h3_relativas.csv")
    h4 = pd.read_csv(RES / "agentes" / "h4_relativas_B.csv"); h4 = h4[h4.avaliacao == "agentes_B"]
    h5s1 = pd.read_csv(RES / "agentes" / "h4_relativas_B_s1.csv")
    L = []
    for _, r in h3.iterrows():
        L.append(dict(mecanismo=r.mecanismo, criterio=r.criterio, pct=r.pct, pct_ic_inf=r.pct_ic_inf, pct_ic_sup=r.pct_ic_sup))
    for tab, suf in ((h4, ""), (h5s1, "_s1")):
        for _, r in tab[tab.mecanismo == "M3x_p0.05_b0.25_s1"].iterrows():
            for c in ("W", "E", "S"):
                L.append(dict(mecanismo="M4" + suf, criterio=c, pct=r[f"{c}_pct_2c"], pct_ic_inf=r[f"{c}_pct_ic_inf_2c"], pct_ic_sup=r[f"{c}_pct_ic_sup_2c"]))
    df = pd.DataFrame(L)
    rot = {"M2": "M2", "M3rs_p0.05": "M3ʳˢ(0,05)", "M4": "M4, semente 0", "M4_s1": "M4, semente 1"}
    fig, axs = plt.subplots(1, 3, figsize=(10, 2.9))
    for ax, (c, t, bom) in zip(axs, [("W", "Bem-estar W (↑)", 1), ("E", "Dispersão E (↓)", -1), ("S", "Instabilidade S (↓)", -1)]):
        _barras(ax, df, c, rot, t, bom)
    fig.tight_layout(); fig.savefig(OUT / "fig_h3_h4.png"); plt.close(fig)


def linha_tempo():
    """Trajetória da pesquisa em fases, sem datas (versões do modelo v1 a v4)."""
    marcos = [("Fase 1", "Tema e\nproposta", ""),
              ("Fase 2", "Dados, fatos e\nsimulador", "modelo v1 (protótipo)"),
              ("Fase 3", "Heterogeneidade,\n1ª calibração, H1", "modelo v2"),
              ("Fase 4", "Modelo revisto\npelos regulamentos", "modelo v3"),
              ("Fase 5", "Nova base, M3,\nagentes: H2, H3", "modelo v4 (atual)"),
              ("Fase 6", "Aderência da urgência,\ndesenho robusto,\n2ª semente", "modelo v4")]
    fig, ax = _tela(10, 2.4)
    ax.plot([0.4, 9.6], [1.55, 1.55], color=CINZA, lw=2)
    for k, (f, t, v) in enumerate(marcos):
        x = 0.6 + k * 1.75
        cor = LARANJA if k >= 4 else AZUL
        ax.plot(x, 1.55, "o", color=cor, ms=9)
        ax.text(x, 1.85, f, ha="center", fontsize=9.5, weight="bold", color=ESCURO)
        ax.text(x, 0.95, t, ha="center", va="center", fontsize=7.8, color=ESCURO)
        if v:
            ax.text(x, 0.22, v, ha="center", va="center", fontsize=7.2, color=cor, style="italic")
    fig.savefig(OUT / "fig_linha_tempo.png"); plt.close(fig)


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    for f in (caminho_dinheiro, metodologia, assembleia_fluxo, smm, qlearning, conjuntos,
              exemplo_assembleia, ajuste, h2, decomposicao, estatica, h3_h4, linha_tempo):
        f()
    print("figuras em", OUT)


if __name__ == "__main__":
    main()
