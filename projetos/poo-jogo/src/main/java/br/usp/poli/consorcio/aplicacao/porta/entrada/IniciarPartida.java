package br.usp.poli.consorcio.aplicacao.porta.entrada;

import br.usp.poli.consorcio.partida.Partida;

/** Caso de uso: começar uma partida num cenário, com uma regra de contemplação. */
public interface IniciarPartida {

    /**
     * @param semente semente do sorteio; {@code null} = aleatória (mesma semente, mesmo jogo)
     */
    Partida iniciar(String idCenario, String nomeRegra, Long semente);
}
