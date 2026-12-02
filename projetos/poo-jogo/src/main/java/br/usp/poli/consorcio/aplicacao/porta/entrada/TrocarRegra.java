package br.usp.poli.consorcio.aplicacao.porta.entrada;

/** Caso de uso do modo regulador: trocar a regra de contemplação no meio da partida. */
public interface TrocarRegra {

    void trocarRegra(String idPartida, String nomeRegra);
}
