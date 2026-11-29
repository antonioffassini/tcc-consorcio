"""O que os agentes aprenderam: leitura das tabelas Q treinadas (seção 7.5 da monografia).

Só lê o que o treino já gravou em results/agentes/ (Q_<mec>_s<k>_t2.npy, visitas_*, treino_*);
não treina nem simula nada. Estado = quintil de θ (5) × tercil de λ (3) × faixa do prazo
restante (4) × faixa do menor lance vencedor anterior (4) = 240; ação = lance total em 11
níveis (0 a 0,50 do crédito). Célula com Q exatamente igual ao valor inicial otimista (1,0)
nunca foi atualizada (ação inviável para o λ do estado ou estado nunca visitado) e é tratada
como ausente.

Saídas (results/agentes/):
  tabela_q_resumo.csv     estados visitados, cobertura, lance guloso médio por desenho
  tabela_q_trecho.csv     trecho da tabela sob M0: 8 estados × 11 ações, com visitas e ação gulosa
  tabela_q_gulosa.csv     lance guloso médio por quintil de θ × faixa de prazo, por desenho
  tabela_q_convergencia.csv  curvas de estabilidade das tentativas 1 e 2 (sob M0, semente 0)
Figuras (results/figuras/): fig_tabela_q.png, fig_visitas.png, fig_convergencia.png

Uso: python -m src.analysis.tabela_q
"""
from __future__ import annotations

from pathlib import Path

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import numpy as np
import pandas as pd

AG = Path("results") / "agentes"
FIG = Path("results") / "figuras"
ACOES = np.round(np.arange(0.0, 0.5001, 0.05), 2)
Q0 = 1.0
DESENHOS = [("M0", "M0_s0", "$M_0$ (vigente)"),
            ("M2", "M2_s0", "$M_2$ (preço uniforme)"),
            ("M3rs(0,05)", "M3rs_p0.05_s0", "$M_3^{rs}(0{,}05)$"),
            ("M4", "M3x_p0.05_b0.25_s1_s0", "$M_4$")]
FAIXA_REST = ["fim (<25%)", "25–50%", "50–75%", "início (>75%)"]
FAIXA_CORTE = ["<0,02", "0,02–0,15", "0,15–0,30", ">0,30"]
AZUL, LARANJA, CINZA, ESCURO = "#2557C7", "#C2551F", "#9AA3B2", "#14213D"
plt.rcParams.update({"font.family": "DejaVu Sans", "font.size": 10, "axes.spines.top": False,
                     "axes.spines.right": False, "savefig.dpi": 200, "savefig.bbox": "tight"})


def decompoe(s):
    """Índice do estado -> (quintil θ, tercil λ, faixa do prazo restante, faixa do corte)."""
    cb = s % 4; s //= 4
    rb = s % 4; s //= 4
    lb = s % 3; tq = s // 3
    return tq, lb, rb, cb


def carrega(rot):
    Q = np.load(AG / f"Q_{rot}_t2.npy")
    v = np.load(AG / f"visitas_{rot}_t2.npy")
    Qm = np.where(np.isclose(Q, Q0), np.nan, Q)
    return Q, Qm, v


def gulosa(Qm):
    g = np.full(Qm.shape[0], np.nan)
    ok = ~np.all(np.isnan(Qm), axis=1)
    g[ok] = ACOES[np.nanargmax(Qm[ok], axis=1)]
    return g


def tabela_por_estado(rot):
    Q, Qm, v = carrega(rot)
    g = gulosa(Qm)
    idx = np.arange(len(v))
    tq, lb, rb, cb = decompoe(idx.copy())
    return pd.DataFrame(dict(estado=idx, tq=tq, lb=lb, rb=rb, cb=cb, visitas=v, guloso=g,
                             n_acoes=np.sum(~np.isnan(Qm), axis=1)))


def resumo():
    linhas, gul = [], []
    base = tabela_por_estado("M0_s0")
    for nome, rot, _ in DESENHOS:
        d = tabela_por_estado(rot)
        vis = d[d.visitas > 0]
        w = vis.visitas / vis.visitas.sum()
        mesmo = (d.guloso.values == base.guloso.values) & (d.visitas.values > 0) & (base.visitas.values > 0)
        ambos = ((d.visitas > 0) & (base.visitas > 0)).sum()
        Q, _, vv = carrega(rot)
        nao_atu = np.isclose(Q, Q0)
        tem = (vv > 0) & nao_atu.any(axis=1)
        plano = []
        for s_ in np.flatnonzero(vv > 0):
            q = Q[s_][~nao_atu[s_]]
            if len(q) > 1:
                srt = np.sort(q)[::-1]
                plano.append(srt[0] - srt[1])
        linhas.append(dict(desenho=nome, estados_visitados=int((d.visitas > 0).sum()),
                           celulas_nao_atualizadas_em_visitados=int(nao_atu[vv > 0].sum()),
                           estados_visitados_com_celula_nao_atualizada=int(tem.sum()),
                           massa_estados_com_celula_nao_atualizada=round(float(vv[tem].sum() / vv.sum()), 4),
                           margem_mediana_melhor_segunda=round(float(np.median(plano)), 5),
                           frac_estados_margem_menor_0_005=round(float(np.mean(np.array(plano) < 0.005)), 4),
                           estados_total=len(d),
                           estados_menos_100=int(((d.visitas > 0) & (d.visitas < 100)).sum()),
                           massa_10_estados_mais_visitados=round(float(np.sort(w.values)[::-1][:10].sum()), 4),
                           acoes_por_estado_mediana=float(vis.n_acoes.median()),
                           lance_guloso_medio_ponderado=round(float((w * vis.guloso).sum()), 4),
                           frac_estados_mesma_acao_que_M0=round(float(mesmo.sum() / ambos), 4)))
        for (t, r), x in vis.groupby(["tq", "rb"]):
            ww = x.visitas / x.visitas.sum()
            gul.append(dict(desenho=nome, quintil_theta=int(t) + 1, faixa_prazo=FAIXA_REST[int(r)],
                            rb=int(r), lance_guloso=round(float((ww * x.guloso).sum()), 4),
                            visitas=int(x.visitas.sum())))
    pd.DataFrame(linhas).to_csv(AG / "tabela_q_resumo.csv", index=False)
    pd.DataFrame(gul).to_csv(AG / "tabela_q_gulosa.csv", index=False)
    return pd.DataFrame(linhas), pd.DataFrame(gul)


def trecho():
    """Sob M0: quintis 1 e 5 de θ, tercil médio de λ, quatro faixas de prazo, faixa de corte
    mais visitada de cada combinação."""
    Q, Qm, v = carrega("M0_s0")
    d = tabela_por_estado("M0_s0")
    linhas = []
    for t in (0, 4):
        for r in (3, 2, 1, 0):
            x = d[(d.tq == t) & (d.lb == 1) & (d.rb == r) & (d.visitas > 0)]
            s = int(x.sort_values("visitas").estado.iloc[-1])
            lin = dict(quintil_theta=t + 1, faixa_prazo=FAIXA_REST[r], faixa_corte=FAIXA_CORTE[int(x.loc[x.estado == s, "cb"].iloc[0])],
                       visitas=int(v[s]), guloso=float(d.guloso[s]))
            for a, q in zip(ACOES, Qm[s]):
                lin[f"b={a:.2f}"] = None if np.isnan(q) else round(float(q), 4)
            linhas.append(lin)
    df = pd.DataFrame(linhas)
    df.to_csv(AG / "tabela_q_trecho.csv", index=False)
    return df


def convergencia():
    t1 = pd.read_csv(AG / "treino_M0_s0.csv").assign(tentativa=1, semente=0)
    t2 = pd.read_csv(AG / "treino_M0_s0_t2.csv").assign(tentativa=2, semente=0)
    t2b = pd.read_csv(AG / "treino_M0_s1_t2.csv").assign(tentativa=2, semente=1)
    partes = [t1, t2, t2b]
    rep = AG / "treino_M0_s0_t2_reprod.csv"   # repetição com a estabilidade sobre as ações atualizadas
    if rep.exists():
        r = pd.read_csv(rep)
        partes.append(r.assign(tentativa=2, semente=0, leitura="corrigida",
                               estavel=r["estavel_tentada"], lance_medio_guloso=r["lance_medio_guloso_tentada"]))
    df = pd.concat(partes)
    df["leitura"] = df.get("leitura", pd.Series(index=df.index, dtype=object)).fillna("bruta")
    df = df[["tentativa", "semente", "leitura", "episodio", "eps", "estavel", "estados_visitados", "lance_medio_guloso"]]
    df.to_csv(AG / "tabela_q_convergencia.csv", index=False)
    return df


def figuras(gul, conv):
    FIG.mkdir(parents=True, exist_ok=True)
    # 1) mapa do lance guloso: θ × prazo, quatro desenhos
    fig, axs = plt.subplots(1, 4, figsize=(15, 3.6), sharey=True)
    for ax, (nome, _, rot) in zip(axs, DESENHOS):
        x = gul[gul.desenho == nome].pivot(index="quintil_theta", columns="rb", values="lance_guloso").reindex(columns=[3, 2, 1, 0])
        im = ax.imshow(x.values, cmap="Blues", vmin=0.0, vmax=0.5, aspect="auto", origin="lower")
        for i in range(x.shape[0]):
            for j in range(x.shape[1]):
                val = x.values[i, j]
                if not np.isnan(val):
                    ax.text(j, i, f"{val:.2f}".replace(".", ","), ha="center", va="center", fontsize=8.5,
                            color="white" if val > 0.32 else ESCURO)
        ax.set_xticks(range(4)); ax.set_xticklabels(["início", "", "", "fim"])
        ax.set_yticks(range(5)); ax.set_yticklabels([f"Q{k}" for k in range(1, 6)])
        ax.set_title(rot, fontsize=11); ax.set_xlabel("prazo restante do grupo →")
        for sp in ax.spines.values(): sp.set_visible(False)
    axs[0].set_ylabel("quintil de urgência θ")
    cb = fig.colorbar(im, ax=axs, fraction=0.015, pad=0.01); cb.set_label("lance guloso (fração do crédito)")
    fig.savefig(FIG / "fig_tabela_q.png"); plt.close(fig)

    # 2) concentração das visitas (M0)
    d = tabela_por_estado("M0_s0")
    v = np.sort(d.visitas.values)[::-1]
    v = v[v > 0]
    fig, ax = plt.subplots(figsize=(9, 3))
    ax.bar(np.arange(len(v)), v / v.sum(), color=AZUL, width=1.0)
    ax.set_yscale("log"); ax.set_xlabel("estados, do mais ao menos visitado"); ax.set_ylabel("fração das atualizações")
    ax.axhline(1 / len(v), color=CINZA, ls="--", lw=1); ax.text(len(v) * 0.98, 1.3 / len(v), "uniforme", ha="right", color="#6B7383", fontsize=9)
    fig.savefig(FIG / "fig_visitas.png"); plt.close(fig)

    # 3) curvas de convergência
    fig, ax = plt.subplots(figsize=(9, 3.2))
    for (t, s, le), x in conv.groupby(["tentativa", "semente", "leitura"]):
        if t == 2 and s == 1:
            continue
        cor = LARANJA if t == 1 else (CINZA if le == "bruta" else AZUL)
        ax.plot(x.episodio, x.estavel, color=cor, ls="-", lw=1.8, marker="o" if t == 1 else None, ms=3,
                label=f"tentativa {t}" + ("" if t == 1 else f", leitura {le}"))
    x2 = conv[(conv.tentativa == 2) & (conv.semente == 0) & (conv.leitura == "bruta")]
    ax2 = ax.twinx(); ax2.plot(x2.episodio, x2.eps, color=ESCURO, lw=1.0, ls=":"); ax2.set_ylabel("ε (tentativa 2)", color="#6B7383")
    ax2.spines["top"].set_visible(False)
    ax.axhline(0.95, color=ESCURO, lw=0.8, ls="--"); ax.text(6500, 0.915, "limiar 0,95", fontsize=8.5, color=ESCURO, va="bottom")
    ax.set_ylim(0, 1.05); ax.set_xlabel("episódio"); ax.set_ylabel("massa com ação gulosa estável")
    ax.legend(loc="center right", bbox_to_anchor=(1.0, 0.45), fontsize=8.5, frameon=True, framealpha=0.9, edgecolor="white")
    fig.savefig(FIG / "fig_convergencia.png"); plt.close(fig)


def main():
    r, gul = resumo()
    t = trecho()
    c = convergencia()
    figuras(gul, c)
    print(r.to_string(index=False)); print(t.to_string(index=False))


if __name__ == "__main__":
    main()
