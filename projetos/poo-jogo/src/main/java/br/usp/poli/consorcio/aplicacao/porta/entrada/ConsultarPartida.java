package br.usp.poli.consorcio.aplicacao.porta.entrada;

import br.usp.poli.consorcio.partida.Partida;

/** Caso de uso: ler o estado de uma partida. */
public interface ConsultarPartida {

    Partida buscar(String idPartida);
}
