package br.usp.poli.consorcio.dominio.evento;

/**
 * Um fato que aconteceu no domínio. Eventos são imutáveis: um fato não se edita.
 *
 * <p>O agregado {@code Grupo} coleta os eventos durante a assembleia e os devolve no
 * {@code ResultadoAssembleia}. Quem os publica é a aplicação, pela porta
 * {@code PublicadorEventos}: o domínio não sabe quem está ouvindo (MODELO-DOMINIO.md §6).</p>
 */
public interface EventoDominio {

    /** Número da assembleia em que o fato ocorreu (começa em 1). */
    int getAssembleia();

    /** Frase curta, em linguagem do domínio, para log e para a tela do jogo. */
    String descricao();
}
