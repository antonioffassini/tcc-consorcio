package br.usp.poli.consorcio.dominio.assembleia;

import br.usp.poli.consorcio.dominio.aleatorio.GeradorAleatorio;
import br.usp.poli.consorcio.dominio.grupo.Cota;

import java.util.List;

/** Todas as elegíveis têm a mesma chance. É o sorteio vigente (M0) e o de M2 e M3. */
public class SorteioUniforme implements RegraSorteio {

    @Override
    public Cota sortear(List<Cota> elegiveis, int assembleia, GeradorAleatorio rng) {
        if (elegiveis.isEmpty()) {
            return null;
        }
        return elegiveis.get(rng.proximoInteiro(elegiveis.size()));
    }

    @Override
    public String descricao() {
        return "sorteio uniforme";
    }
}
