package br.usp.poli.consorcio.dominio.cobranca;

import br.usp.poli.consorcio.dominio.aleatorio.GeradorAleatorio;
import br.usp.poli.consorcio.dominio.grupo.Cota;

/** Cada cota deixa de pagar com a mesma probabilidade h todo mês (protótipo de 26/10). */
public class RiscoConstante implements PoliticaExclusao {

    private final double h;

    public RiscoConstante(double h) {
        if (h < 0 || h > 1) {
            throw new IllegalArgumentException("Risco mensal precisa estar entre 0 e 1: " + h);
        }
        this.h = h;
    }

    @Override
    public boolean deixaDePagar(Cota cota, int assembleia, int prazo, GeradorAleatorio rng) {
        if (h <= 0) {
            return false; // como no motor: sem risco, não gasta número aleatório
        }
        return rng.proximoDouble() < h;
    }
}
