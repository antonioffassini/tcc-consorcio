package br.usp.poli.consorcio.aplicacao.porta.entrada;

import br.usp.poli.consorcio.pesquisa.ComparacaoDeRegra;

import java.util.List;

/**
 * Caso de uso do modo regulador: simular o grupo do cenário sob cada regra (M0 a M4), com as
 * mesmas sementes, e ver quem espera mais e quem espera menos.
 */
public interface CompararRegras {

    List<ComparacaoDeRegra> comparar(String idCenario, int replicas);
}
