package br.usp.poli.consorcio.aplicacao.porta.saida;

import br.usp.poli.consorcio.dominio.evento.EventoDominio;

/**
 * Porta de saída: avisa o mundo de fora sobre o que aconteceu no domínio (padrão Observer:
 * a aplicação publica, quem estiver do outro lado ouve). O domínio não conhece esta porta.
 */
public interface PublicadorEventos {

    void publicar(EventoDominio evento);
}
