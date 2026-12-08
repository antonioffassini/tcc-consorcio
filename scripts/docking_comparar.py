"""Docking Python × Java (seção de docking da monografia).

Roda a mesma entrada `docking-1` no simulador Python (src/sim/docking.py) e no motor
do jogo Java (projetos/poo-jogo, CLI `docking`) e compara as médias entre sementes.

Critério fixado antes de rodar (ESTADO.md §4, 08/12/2026): para cada desenho e cada
momento comparado, z = (média_py − média_java) / sqrt(dp_py²/n + dp_java²/n).
As implementações são equivalentes em distribuição se max |z| < 3 e se no máximo
10% dos pares (desenho, momento) tiverem |z| > 2.

Uso (da raiz do repositório):
  cd projetos/poo-jogo && mvn -q -DskipTests package && cd ../..
  python scripts/docking_comparar.py
Grava em results/docking/: entradas, saídas das duas implementações,
comparacao.csv (um par por linha) e resumo.csv (veredito).
"""
from __future__ import annotations

import csv
import json
import math
import subprocess
import sys
from pathlib import Path

RAIZ = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(RAIZ))
from src.sim.docking import roda  # noqa: E402

SAIDA = RAIZ / "results" / "docking"
import os
JAR = Path(os.environ.get("DOCKING_JAR", RAIZ / "projetos" / "poo-jogo" / "target" / "consorcio-jogo.jar"))
BASE = RAIZ / "projetos" / "poo-jogo" / "exemplos" / "docking-entrada.json"
SEMENTES = list(range(30))
DESENHOS = [("M0", 1.0), ("M1", 1.0), ("M2", 1.0)]
MOMENTOS = ["contempl_sorteio", "contempl_lance", "restituicoes", "frac_lance",
            "taxa_contempl_mediana", "frac_sem_contempl", "espera_media", "espera_dp"]
Z_MAX, FRAC_Z2 = 3.0, 0.10


def main() -> None:
    if not JAR.exists():
        sys.exit(f"jar não encontrado: {JAR}\nRode antes: cd projetos/poo-jogo && mvn -q -DskipTests package")
    SAIDA.mkdir(parents=True, exist_ok=True)
    base = json.loads(BASE.read_text(encoding="utf-8"))
    linhas = []
    for mec, beta in DESENHOS:
        entrada = dict(base, mecanismo=mec, beta=beta, sementes=SEMENTES)
        f_in = SAIDA / f"entrada_{mec}.json"
        f_in.write_text(json.dumps(entrada, ensure_ascii=False, indent=2), encoding="utf-8")
        py = roda(entrada)
        (SAIDA / f"saida_python_{mec}.json").write_text(json.dumps(py, ensure_ascii=False, indent=2), encoding="utf-8")
        f_java = SAIDA / f"saida_java_{mec}.json"
        subprocess.run(["java", "-jar", str(JAR), "docking", str(f_in), str(f_java)], check=True)
        jv = json.loads(f_java.read_text(encoding="utf-8"))
        for m in MOMENTOS:
            a, b = py["agregado"][m], jv["agregado"][m]
            n_a, n_b = a["n"], b["n"]
            ep = math.sqrt(a["dp"] ** 2 / n_a + b["dp"] ** 2 / n_b)
            z = (a["media"] - b["media"]) / ep if ep > 0 else 0.0
            linhas.append(dict(desenho=mec, momento=m, media_python=a["media"], media_java=b["media"],
                               dp_python=a["dp"], dp_java=b["dp"], n_python=n_a, n_java=n_b, z=z))
    with open(SAIDA / "comparacao.csv", "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, fieldnames=list(linhas[0]))
        w.writeheader(); w.writerows(linhas)
    zs = [abs(l["z"]) for l in linhas]
    max_z = max(zs)
    frac2 = sum(z > 2 for z in zs) / len(zs)
    equivalente = max_z < Z_MAX and frac2 <= FRAC_Z2
    with open(SAIDA / "resumo.csv", "w", newline="", encoding="utf-8") as f:
        w = csv.writer(f)
        w.writerow(["pares", "sementes", "max_abs_z", "frac_abs_z_maior_2", "limiar_max_z", "limiar_frac", "equivalente"])
        w.writerow([len(zs), len(SEMENTES), round(max_z, 3), round(frac2, 3), Z_MAX, FRAC_Z2, equivalente])
    print(f"{len(zs)} pares; max |z| = {max_z:.2f}; |z|>2 em {frac2:.0%}; equivalente = {equivalente}")


if __name__ == "__main__":
    main()
