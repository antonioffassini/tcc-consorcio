"""Leitura corrigida das tabelas Q (ESTADO §4, 29/11). Não altera treino nem avaliação.

Problema: a tabela começa no valor otimista Q0 = 1,0; ações que nenhuma cota de um estado pode
dar (lance acima de λ + teto do embutido) nunca são atualizadas e ficam em 1,0. O argmax bruto
da tabela (Agente.gulosa, usado em estatica, estatica_detalhe e no critério de convergência) devolve essas
células como "ação aprendida". Na avaliação dos desenhos (h3, h4) o agente só escolhe entre ações
viáveis, e o problema não aparece.

Comandos (da raiz):
  python -m src.analysis.leitura_q estatica          # refaz estatica_teste.csv e estatica_detalhe.csv com a ação tentada
                                               # (as versões antigas ficam em *_argmax_bruto.csv)
  python -m src.analysis.leitura_q repeticao   # repete o treino de M0, semente 0, tentativa 2, gravando
                                               # também a estabilidade corrigida (sufixo _reprod)
  python -m src.analysis.leitura_q compara     # compara a repetição com o treino original
"""
from __future__ import annotations

import argparse
import json
import shutil
from dataclasses import replace
from pathlib import Path

import numpy as np
import pandas as pd

from src.analysis import agentes_rl as A
from src.sim.agentes import ACOES

OUT = Path("results") / "agentes"


def base_calibrada():
    """Base com Θ calibrado, reconstruída de results/ (o .pkl da superfície não fica no disco)."""
    from src.analysis.calibracao import base_parametros
    cfg = pd.read_csv(Path("results") / "calibracao_config.csv").set_index("chave")["valor"].map(json.loads)
    fixos = pd.read_csv(Path("results") / "parametros_fixos.csv")
    base = replace(base_parametros(fixos, "sobra_reg"), **json.loads(cfg["base_json"]))
    th = pd.read_csv(Path("results") / "calibracao_theta.csv").set_index("parametro")["valor"]
    return replace(base, **{n: float(th[n]) for n in cfg["parametros"]})


class _SupLeve:
    """Substituto do .pkl: base calibrada e desenho do conjunto A (réplica 0)."""

    def __init__(self):
        from src.analysis.calibracao import _carrega
        from src.sim import painel
        cfg = pd.read_csv(Path("results") / "calibracao_config.csv").set_index("chave")["valor"].map(json.loads)
        a, b, _ = _carrega("data/processed")
        self.base = base_calibrada()
        self.des = [painel.atribui_sobra(painel.monta_desenho(a, b, int(cfg["grupos_por_adm"]), seed=0),
                                         float(cfg["eta0"]), seed=0)]


def gulosa_tentada(Q):
    """Ação gulosa entre as ações já atualizadas no estado (célula em Q0 = nunca tentada)."""
    Qm = np.where(np.isclose(Q, A.Q0), -np.inf, Q)
    a = Qm.argmax(axis=1)
    return np.where(np.isfinite(Qm.max(axis=1)), a, Q.argmax(axis=1))


def _base_e_desenho():
    try:
        P = A.carrega_pkl("data/processed", "sobra_reg")
        sup, th = P["sup"], P["theta"]
        return replace(sup.base, **dict(zip(sup.nomes, map(float, th)))), sup
    except FileNotFoundError:
        sup = _SupLeve()
        return sup.base, sup


def estatica(_):
    """Comparação com a teoria estática, com a ação tentada (mesma conta de agentes_rl.estatica e estatica_detalhe, só a leitura da ação muda)."""
    from src.sim.grupo import sorteia_theta
    for f in ("estatica_teste", "estatica_detalhe"):
        if not (OUT / f"{f}_argmax_bruto.csv").exists():
            shutil.copy(OUT / f"{f}.csv", OUT / f"{f}_argmax_bruto.csv")
    base = base_calibrada()
    L = []
    for s in (0, 1):
        f = OUT / f"Q_M0_s{s}{A.SUF}.npy"
        if not f.exists():
            continue
        ag = A.Agente(base, seed=s, Q=np.load(f), visitas=np.load(OUT / f"visitas_M0_s{s}{A.SUF}.npy"), treino=False, eps=0)
        rng = np.random.default_rng(99); n = 200_000
        th = sorteia_theta(rng, base, n); lam = rng.beta(base.a_lam, base.b_lam, n) * base.lam_max
        rest = rng.random(n); corte = rng.choice([0.0, 0.1, 0.2, 0.4], n)
        massa = ag.visitas / ag.visitas.sum()
        guloso = ACOES[gulosa_tentada(ag.Q)]
        sid = ag.estado(th, lam, rest, 0.0) // 4 * 4
        v = 1 - np.exp(-th * (rest * 200.0 / 2) / 12)
        bst = np.minimum(lam + base.emb_max, v)
        prev = pd.Series(bst).groupby(sid).mean()
        d = pd.DataFrame([(massa[e], abs(guloso[e] - prev.get(e // 4 * 4, np.nan)), guloso[e], prev.get(e // 4 * 4, np.nan))
                          for e in np.flatnonzero(massa > 0)], columns=["massa", "abs_dif", "lance_aprendido", "lance_estatico"]).dropna()
        mad = float(np.average(d["abs_dif"], weights=d["massa"]))
        L.append(dict(semente=s, dif_abs_media=mad, lance_aprendido_medio=float(np.average(d["lance_aprendido"], weights=d["massa"])),
                      lance_estatico_medio=float(np.average(d["lance_estatico"], weights=d["massa"])), limiar=0.05, H1_aceita=bool(mad > 0.05)))
    pd.DataFrame(L).round(4).to_csv(OUT / "estatica_teste.csv", index=False)
    # detalhe por quintil de urgência e faixa de prazo, semente 0
    ag = A.Agente(base, seed=0, Q=np.load(OUT / f"Q_M0_s0{A.SUF}.npy"), visitas=np.load(OUT / f"visitas_M0_s0{A.SUF}.npy"), treino=False, eps=0)
    rng = np.random.default_rng(99); n = 200_000
    th = sorteia_theta(rng, base, n); lam = rng.beta(base.a_lam, base.b_lam, n) * base.lam_max; rest = rng.random(n)
    bst = np.minimum(lam + base.emb_max, 1 - np.exp(-th * rest * 200.0 / 2 / 12))
    sid = ag.estado(th, lam, rest, 0.0)
    guloso = ACOES[gulosa_tentada(ag.Q)]
    mt = ag.visitas.reshape(-1, 4).sum(axis=1)
    g_med = (ag.visitas.reshape(-1, 4) * guloso.reshape(-1, 4)).sum(axis=1) / np.maximum(mt, 1)
    df = pd.DataFrame(dict(tq=np.searchsorted(ag.c_th, th), rb=np.searchsorted([0.25, 0.5, 0.75], rest), bst=bst, aprendido=g_med[sid // 4]))
    t = df.groupby(["tq", "rb"]).agg(lance_estatico=("bst", "mean"), lance_aprendido=("aprendido", "mean")).reset_index()
    t["diferenca"] = t["lance_aprendido"] - t["lance_estatico"]
    t.round(4).to_csv(OUT / "estatica_detalhe.csv", index=False)


def repeticao(_):
    """Treino de M0, semente 0, tentativa 2, idêntico ao de agentes_rl.treino, gravando também a
    estabilidade sobre as ações tentadas. Sufixo _reprod; não sobrescreve o treino original."""
    from src.sim import painel
    from src.sim.grupo import simula
    base, sup = _base_e_desenho()
    g = sup.des[0].grupos.sample(A.N_GRUPOS_TREINO, random_state=0)
    ag = A.Agente(base, seed=0, Q=None, alfa=0.0)
    ag.Q[:] = A.Q0
    ant, ant_t, hist = ag.gulosa(), gulosa_tentada(ag.Q), []
    max_ep, verifica = A.TENTATIVA2["max_ep"], A.TENTATIVA2["verifica"]
    convergiu = False
    for ep in range(1, max_ep + 1):
        ag.eps = max(0.02, 0.3 - (0.28 * ep / 15000))
        x = g.iloc[ep % len(g)]
        par = painel.ajusta(base, "sobra_reg", 1, int(x["N"]), int(x["T"]), int(x["sobra"]))
        r = simula(par, seed=ep, mecanismo=A.MECS["M0"], politica=ag)
        ag.atualiza(r, par.T)
        if ep % verifica == 0:
            atual, atual_t = ag.gulosa(), gulosa_tentada(ag.Q)
            massa = ag.visitas / max(ag.visitas.sum(), 1)
            hist.append(dict(episodio=ep, eps=ag.eps, estavel=float(massa[atual == ant].sum()),
                             estados_visitados=int((ag.visitas > 0).sum()),
                             lance_medio_guloso=float((ACOES[atual] * massa).sum()),
                             estavel_tentada=float(massa[atual_t == ant_t].sum()),
                             lance_medio_guloso_tentada=float((ACOES[atual_t] * massa).sum())))
            print(hist[-1], flush=True)
            ant, ant_t = atual, atual_t
            if hist[-1]["estavel"] >= A.LIMIAR and ep >= 15000:
                convergiu = True
                break
    np.save(OUT / "Q_M0_s0_t2_reprod.npy", ag.Q); np.save(OUT / "visitas_M0_s0_t2_reprod.npy", ag.visitas)
    h = pd.DataFrame(hist); h["convergiu"] = convergiu; h.to_csv(OUT / "treino_M0_s0_t2_reprod.csv", index=False)


def compara(_):
    a, b = np.load(OUT / "Q_M0_s0_t2.npy"), np.load(OUT / "Q_M0_s0_t2_reprod.npy")
    va, vb = np.load(OUT / "visitas_M0_s0_t2.npy"), np.load(OUT / "visitas_M0_s0_t2_reprod.npy")
    o, r = pd.read_csv(OUT / "treino_M0_s0_t2.csv"), pd.read_csv(OUT / "treino_M0_s0_t2_reprod.csv")
    ga, gb = gulosa_tentada(a), gulosa_tentada(b)
    m = va / va.sum(); both = (va > 0) & (vb > 0)
    ident = int(o.episodio[np.isclose(o.estavel, r.estavel) & (o.episodio <= 5000)].max())
    pd.DataFrame([dict(
        episodios_identicos_ate=ident,
        estavel_bruta_final=round(float(r.estavel.iloc[-1]), 4),
        estavel_corrigida_final=round(float(r.estavel_tentada.iloc[-1]), 4),
        estavel_corrigida_min_apos_10000=round(float(r[r.episodio >= 10000].estavel_tentada.min()), 4),
        frac_massa_mesma_acao_original=round(float(m[both & (ga == gb)].sum()), 4),
        frac_estados_mesma_acao_original=round(float((ga == gb)[both].mean()), 4),
        lance_medio_original=round(float((ACOES[ga] * m).sum()), 4),
        lance_medio_repeticao=round(float((ACOES[gb] * vb / vb.sum()).sum()), 4),
        dif_abs_media_ponderada_politicas=round(float((np.abs(ACOES[ga] - ACOES[gb]) * m).sum()), 4))
    ]).to_csv(OUT / "repeticao_M0_s0.csv", index=False)


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument("comando", choices=["estatica", "repeticao", "compara"])
    a = ap.parse_args(argv)
    {"estatica": estatica, "repeticao": repeticao, "compara": compara}[a.comando](a)


if __name__ == "__main__":
    main()
