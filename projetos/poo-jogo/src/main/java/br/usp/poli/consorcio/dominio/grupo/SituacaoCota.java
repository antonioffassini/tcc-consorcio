package br.usp.poli.consorcio.dominio.grupo;

import br.usp.poli.consorcio.dominio.valor.Valor;

/**
 * Situação da cota (padrão State).
 *
 * <p>Em vez de o {@code Grupo} perguntar "a situação é X ou Y?" em vários {@code if}, ele
 * pergunta à própria situação o que ela permite: "você concorre ao sorteio?", "pode dar
 * lance?". Cada subclasse responde por si. A classe base diz "não" para tudo; cada estado
 * só sobrescreve o que ele permite.</p>
 *
 * <pre>
 *                         sorteio ou lance
 *   NaoContemplada ─────────────────────────────► Contemplada
 *        │ deixa de pagar                          (continua pagando)
 *        ▼
 *   Inadimplente ── vencimentos sem pagar ──► Excluida ── sorteio ou encerramento ──► Restituida
 *   (atraso = 0: NaoContemplada vai direto para Excluida)
 * </pre>
 *
 * Tabela completa em MODELO-DOMINIO.md §5. O estado {@code Inadimplente} não estava no
 * rascunho de 15/11: entrou porque o motor do TCC passou a modelar o atraso de três
 * vencimentos antes da exclusão (Res. BCB 285, art. 32, II).
 */
public abstract class SituacaoCota {

    /** Nome do estado, para a tela e para o JSON. */
    public abstract String nome();

    /** Paga parcela neste mês (se ainda tiver saldo devedor). */
    public boolean pagaParcela() {
        return false;
    }

    /** Concorre ao sorteio como cota ativa, para receber o crédito. */
    public boolean concorreComoAtiva() {
        return false;
    }

    /** Concorre ao sorteio como excluída, para receber a restituição (Lei 11.795, art. 22, § 2º). */
    public boolean concorreComoExcluida() {
        return false;
    }

    /** Invariante I5: só concorre ao sorteio cota não contemplada ou excluída. */
    public final boolean concorreAoSorteio() {
        return concorreComoAtiva() || concorreComoExcluida();
    }

    /** Invariante I6: só dá lance cota não contemplada. */
    public boolean podeDarLance() {
        return false;
    }

    /** Pode deixar de pagar (ficar inadimplente) ou ser excluída por risco. */
    public boolean podeFicarInadimplente() {
        return false;
    }

    /** Pode ser excluída do grupo. */
    public boolean podeSerExcluida() {
        return false;
    }

    /** Está em atraso: conta entre as ativas nos dados do Bacen, mas não paga nem concorre. */
    public boolean emAtraso() {
        return false;
    }

    /** Ocupa uma das N vagas do grupo (ainda tem vínculo: não foi excluída nem restituída). */
    public boolean ocupaVaga() {
        return false;
    }

    /** Pode receber restituição no encerramento do grupo. */
    public boolean restituiNoEncerramento() {
        return false;
    }

    /**
     * Quanto o fundo gasta se esta cota for sorteada: o crédito inteiro, para a ativa; o
     * valor que ela pagou, para a excluída (Lei 11.795, art. 30).
     */
    public Valor custoDeContemplacao(Cota cota) {
        throw new RegraDeNegocioViolada(cota.getNumero() + " (" + nome() + ") não concorre ao sorteio");
    }

    @Override
    public String toString() {
        return nome();
    }
}
