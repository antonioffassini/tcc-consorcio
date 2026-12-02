package br.usp.poli.consorcio.dominio.cobranca;

import br.usp.poli.consorcio.dominio.aleatorio.GeradorAleatorio;
import br.usp.poli.consorcio.dominio.grupo.Cota;
import br.usp.poli.consorcio.dominio.valor.NumeroCota;

/**
 * Aplica outra política de exclusão a todas as cotas, menos a uma. O jogo usa isso para que a
 * cota do jogador não seja excluída por sorteio de risco: no jogo, quem decide é ele.
 */
public class ExclusaoProtegendoCota implements PoliticaExclusao {

    private final PoliticaExclusao demais;
    private final NumeroCota protegida;

    public ExclusaoProtegendoCota(PoliticaExclusao demais, NumeroCota protegida) {
        this.demais = demais;
        this.protegida = protegida;
    }

    @Override
    public boolean deixaDePagar(Cota cota, int assembleia, int prazo, GeradorAleatorio rng) {
        if (cota.getNumero().equals(protegida)) {
            return false;
        }
        return demais.deixaDePagar(cota, assembleia, prazo, rng);
    }
}
