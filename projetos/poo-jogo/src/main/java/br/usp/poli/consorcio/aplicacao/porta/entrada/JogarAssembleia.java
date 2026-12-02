package br.usp.poli.consorcio.aplicacao.porta.entrada;

import br.usp.poli.consorcio.partida.RodadaJogada;

/** Caso de uso: o jogador decide o lance e a assembleia acontece. */
public interface JogarAssembleia {

    /**
     * @param lanceLivrePercentual lance com dinheiro próprio, em % da carta (0 = sem lance)
     * @param lanceEmbutidoPercentual lance embutido, em % da carta
     */
    RodadaJogada jogar(String idPartida, double lanceLivrePercentual, double lanceEmbutidoPercentual);
}
