package br.usp.poli.consorcio.partida;

/** Em que pé está a partida. */
public enum EstadoPartida {
    /** O jogador ainda espera o crédito. */
    EM_ANDAMENTO,
    /** O jogador foi contemplado: a partida acabou. */
    CONTEMPLADO,
    /** O grupo chegou ao fim sem que o jogador fosse contemplado (raro). */
    GRUPO_ENCERRADO
}
