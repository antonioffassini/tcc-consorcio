package br.usp.poli.consorcio.aplicacao.porta.entrada;

import java.util.Map;

/**
 * Caso de uso do docking com o TCC: recebe a entrada no formato {@code docking-1} (já lida
 * do JSON) e devolve a saída no mesmo formato, uma réplica por semente.
 */
public interface SimularGrupo {

    Map<String, Object> simular(Map<String, Object> entradaDocking, boolean comSeries);
}
