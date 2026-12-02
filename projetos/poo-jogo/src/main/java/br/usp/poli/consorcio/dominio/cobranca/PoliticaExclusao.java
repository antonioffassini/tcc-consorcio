package br.usp.poli.consorcio.dominio.cobranca;

import br.usp.poli.consorcio.dominio.aleatorio.GeradorAleatorio;
import br.usp.poli.consorcio.dominio.grupo.Cota;

/**
 * Strategy: decide se uma cota não contemplada deixa de pagar neste mês. No modelo do TCC a
 * inadimplência é um risco mensal por cota, que pode variar com a idade do grupo.
 */
public interface PoliticaExclusao {

    /**
     * @return verdadeiro se a cota deixa de pagar nesta assembleia
     */
    boolean deixaDePagar(Cota cota, int assembleia, int prazo, GeradorAleatorio rng);
}
