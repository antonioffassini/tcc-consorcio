# Figura de H2 para o banner: notação igual à das tabelas (W, E, S, R caligráficos; M com índice).
import sys, pandas as pd, matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from matplotlib import font_manager as fm
from matplotlib.ticker import FuncFormatter
base = sys.argv[1] if len(sys.argv) > 1 else "."
res = sys.argv[2] if len(sys.argv) > 2 else "data"
for f in ("lmsans10-regular.ttf", "lmsans10-bold.ttf"): fm.fontManager.addfont(f"{base}/{f}")
plt.rcParams.update({"font.family": "Latin Modern Sans", "mathtext.fontset": "cm", "axes.spines.top": False,
                     "axes.spines.right": False, "savefig.dpi": 250, "savefig.bbox": "tight", "axes.unicode_minus": True})
AZUL, LARANJA, CINZA, ESCURO = "#2557C7", "#C2551F", "#A7AEBB", "#14213D"
a = pd.read_csv(f"{res}/h2_relativas_sobra_reg.csv"); b = pd.read_csv(f"{res}/m3_relativas_B.csv")
df = pd.concat([a[a.mecanismo == "M1_beta1"], b])
rot = {"M1_beta1": r"$M_1\ (\beta=1)$", "M2": r"$M_2$", "M3rs_p0.05": r"$M_3^{rs}(0{,}05)$"}
crit = [("W", r"Bem-estar $\mathcal{W}$  (↑)", 1), ("E", r"Dispersão $\mathcal{E}$  (↓)", -1),
        ("S", r"Instabilidade $\mathcal{S}$  (↓)", -1), ("Rst", r"Restituição $\mathcal{R}$  (↓)", -1)]
fig, axs = plt.subplots(2, 2, figsize=(12.5, 4.1), sharey=True); axs = axs.ravel()
fmt = FuncFormatter(lambda v, _: f"{v:g}".replace(".", ",").replace("-", "−"))
for ax, (c, t, bom) in zip(axs, crit):
    d = df[df.criterio == c].set_index("mecanismo").loc[list(rot)]
    for i, (_, r) in enumerate(d.iterrows()):
        fav = (r.pct_ic_inf > 0) if bom > 0 else (r.pct_ic_sup < 0)
        desf = (r.pct_ic_sup < 0) if bom > 0 else (r.pct_ic_inf > 0)
        cor = AZUL if fav else (LARANJA if desf else CINZA)
        ax.barh(i, r.pct, color=cor, height=0.58)
        ax.errorbar(r.pct, i, xerr=[[r.pct - r.pct_ic_inf], [r.pct_ic_sup - r.pct]], fmt="none", ecolor=ESCURO, capsize=3.5, lw=1.1)
    ax.axvline(0, color=ESCURO, lw=0.9)
    ax.set_yticks(range(len(rot))); ax.set_yticklabels(list(rot.values()), fontsize=14)
    ax.set_title(t, fontsize=14.5); ax.set_xlabel(r"% do nível de $M_0$", fontsize=12)
    ax.xaxis.set_major_formatter(fmt); ax.tick_params(labelsize=11.5)
axs[0].invert_yaxis()
fig.tight_layout(w_pad=2.5, h_pad=1.6); fig.savefig(f"{base}/fig_h2_banner.png")
