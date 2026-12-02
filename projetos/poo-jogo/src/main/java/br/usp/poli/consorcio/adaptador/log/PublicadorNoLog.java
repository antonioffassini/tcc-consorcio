package br.usp.poli.consorcio.adaptador.log;

import br.usp.poli.consorcio.aplicacao.porta.saida.PublicadorEventos;
import br.usp.poli.consorcio.dominio.evento.AssembleiaRealizada;
import br.usp.poli.consorcio.dominio.evento.EventoDominio;

import java.io.PrintStream;

/**
 * Adaptador de saída: escreve os eventos no log. Sem o modo detalhado, só o resumo de cada
 * assembleia; com ele, todos os eventos.
 */
public class PublicadorNoLog implements PublicadorEventos {

    private final PrintStream saida;
    private final boolean detalhado;

    public PublicadorNoLog(PrintStream saida, boolean detalhado) {
        this.saida = saida;
        this.detalhado = detalhado;
    }

    @Override
    public void publicar(EventoDominio evento) {
        if (detalhado || evento instanceof AssembleiaRealizada) {
            saida.println("[evento] " + evento.descricao());
        }
    }
}
