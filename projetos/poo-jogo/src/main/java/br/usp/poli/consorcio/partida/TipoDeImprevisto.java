package br.usp.poli.consorcio.partida;

/** Natureza de uma carta de imprevisto: muda a cor da carta na tela. */
public enum TipoDeImprevisto {
    /** Dinheiro a mais no caixa. */
    BOM,
    /** Despesa ou custo a mais. */
    RUIM,
    /** Sem efeito no caixa: uma situação para o jogador reconhecer e não cair. */
    ALERTA
}
