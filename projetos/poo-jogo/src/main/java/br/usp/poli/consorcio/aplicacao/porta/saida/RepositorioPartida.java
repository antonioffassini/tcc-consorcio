package br.usp.poli.consorcio.aplicacao.porta.saida;

import br.usp.poli.consorcio.partida.Partida;

/**
 * Porta de saída: onde as partidas ficam guardadas (padrão Repository). Um repositório por
 * agregado: guarda a {@code Partida} inteira, com o grupo dentro.
 */
public interface RepositorioPartida {

    void salvar(Partida partida);

    /** @return a partida, ou {@code null} se não existir */
    Partida buscar(String id);
}
