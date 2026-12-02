package br.usp.poli.consorcio.dominio.assembleia;

import br.usp.poli.consorcio.dominio.aleatorio.GeradorAleatorio;
import br.usp.poli.consorcio.dominio.grupo.Cota;

import java.util.List;

/**
 * Sorteio em que cada cota tem um peso: quem espera há mais tempo tem mais chance.
 *
 * <p>Peso = ω (se a cota é excluída; 1 se ativa) × (1 + meses desde a entrada)^β, como
 * {@code SorteioPonderado} em {@code src/sim/regras.py}. Com β = 0 e ω = 1 é o sorteio
 * uniforme. A espera só distingue as cotas quando há recolocação de vagas: num grupo fechado
 * todas entraram juntas e têm a mesma espera.</p>
 */
public class SorteioPonderado implements RegraSorteio {

    private final double pesoDaExcluida;
    private final double beta;

    public SorteioPonderado(double pesoDaExcluida, double beta) {
        if (pesoDaExcluida < 0) {
            throw new IllegalArgumentException("Peso não pode ser negativo");
        }
        this.pesoDaExcluida = pesoDaExcluida;
        this.beta = beta;
    }

    /** Peso de uma cota nesta assembleia. Público para o teste conferir a conta. */
    public double peso(Cota cota, int assembleia) {
        double peso = cota.getSituacao().concorreComoExcluida() ? pesoDaExcluida : 1.0;
        if (beta != 0) {
            int mesesNoGrupo = assembleia - cota.getAssembleiaDeEntrada();
            peso = peso * Math.pow(1.0 + mesesNoGrupo, beta);
        }
        return peso;
    }

    @Override
    public Cota sortear(List<Cota> elegiveis, int assembleia, GeradorAleatorio rng) {
        double[] acumulado = new double[elegiveis.size()];
        double soma = 0;
        for (int i = 0; i < elegiveis.size(); i++) {
            soma += peso(elegiveis.get(i), assembleia);
            acumulado[i] = soma;
        }
        if (soma <= 0) {
            return null;
        }
        double alvo = rng.proximoDouble() * soma;
        for (int i = 0; i < acumulado.length; i++) {
            if (acumulado[i] > alvo) {
                return elegiveis.get(i);
            }
        }
        return elegiveis.get(elegiveis.size() - 1);
    }

    public double getBeta() {
        return beta;
    }

    @Override
    public String descricao() {
        return String.format("sorteio ponderado pela espera (β = %s)", beta);
    }
}
