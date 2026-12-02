package br.usp.poli.consorcio.dominio.evento;

/**
 * Para a lei, sortear um excluído também é contemplação (Lei 11.795, art. 22): ele recebe a
 * restituição, não o crédito. Os dados do Bacen e o motor Python só contam a contemplação de
 * crédito; com este atributo a camada de pesquisa filtra {@code CREDITO} sem que o domínio
 * deixe de dizer o que a lei diz.
 */
public enum Finalidade {
    CREDITO,
    RESTITUICAO
}
