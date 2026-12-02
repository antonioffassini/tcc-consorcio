package br.usp.poli.consorcio.dominio.cobranca;

import br.usp.poli.consorcio.dominio.aleatorio.GeradorAleatorio;
import br.usp.poli.consorcio.dominio.grupo.Cota;

/**
 * Risco mensal que depende da idade do grupo (assembleia / prazo), por faixas. Porte de
 * {@code Parametros.risco} com {@code h_idade} em {@code src/sim/grupo.py}: a faixa é a
 * primeira cujo corte é maior ou igual à idade.
 */
public class RiscoPorIdade implements PoliticaExclusao {

    private final double[] cortes;
    private final double[] taxas;

    public RiscoPorIdade(double[] cortes, double[] taxas) {
        if (cortes.length == 0 || cortes.length != taxas.length) {
            throw new IllegalArgumentException("Cortes e taxas precisam ter o mesmo tamanho");
        }
        this.cortes = cortes.clone();
        this.taxas = taxas.clone();
    }

    /** Risco mensal na assembleia dada. */
    public double risco(int assembleia, int prazo) {
        double idade = assembleia / (double) prazo;
        int faixa = 0;
        while (faixa < cortes.length && cortes[faixa] < idade) {
            faixa++;
        }
        return taxas[Math.min(faixa, taxas.length - 1)];
    }

    @Override
    public boolean deixaDePagar(Cota cota, int assembleia, int prazo, GeradorAleatorio rng) {
        double h = risco(assembleia, prazo);
        if (h <= 0) {
            return false;
        }
        return rng.proximoDouble() < h;
    }

    public double[] getCortes() {
        return cortes.clone();
    }

    public double[] getTaxas() {
        return taxas.clone();
    }
}
