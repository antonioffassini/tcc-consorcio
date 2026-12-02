package br.usp.poli.consorcio.adaptador.memoria;

import br.usp.poli.consorcio.aplicacao.porta.saida.RepositorioPartida;
import br.usp.poli.consorcio.partida.Partida;

import java.util.HashMap;
import java.util.Map;

/**
 * Adaptador de saída: guarda as partidas num mapa, enquanto o programa estiver rodando.
 * Trocar por banco de dados é escrever outro adaptador para a mesma porta, sem mexer no
 * resto do código.
 */
public class RepositorioPartidaEmMemoria implements RepositorioPartida {

    private final Map<String, Partida> partidas = new HashMap<>();

    @Override
    public synchronized void salvar(Partida partida) {
        partidas.put(partida.getId(), partida);
    }

    @Override
    public synchronized Partida buscar(String id) {
        return partidas.get(id);
    }
}
