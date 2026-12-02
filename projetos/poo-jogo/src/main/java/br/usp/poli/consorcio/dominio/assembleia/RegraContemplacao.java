package br.usp.poli.consorcio.dominio.assembleia;

/**
 * Uma regra de contemplação completa: uma regra de sorteio + uma regra de lance + o destino
 * da sobra (padrão Strategy por composição).
 *
 * <p>Por que composição e não herança: as alternativas do TCC trocam peças diferentes. M1
 * troca só o sorteio; M2 troca só o lance; M4 troca os dois. Com duas peças independentes,
 * cada alternativa troca só o que muda, sem uma subclasse de {@code Grupo} para cada
 * combinação. E a ordem sorteio → lance (invariante I4, Res. BCB 285, art. 12, I) fica no
 * {@code Grupo}, fora do alcance das estratégias.</p>
 */
public class RegraContemplacao {

    private final String nome;
    private final String explicacao;
    private final RegraSorteio regraSorteio;
    private final RegraLance regraLance;
    private final boolean sorteioDaSobraObrigatorio;

    /**
     * @param sorteioDaSobraObrigatorio se verdadeiro, a regra obriga a sortear novas vagas
     *        quando, depois do lance, ainda sobra dinheiro para uma carta. Se falso, vale o que
     *        a configuração do grupo (o contrato da administradora) disser.
     */
    public RegraContemplacao(String nome, String explicacao, RegraSorteio regraSorteio,
                             RegraLance regraLance, boolean sorteioDaSobraObrigatorio) {
        this.nome = nome;
        this.explicacao = explicacao;
        this.regraSorteio = regraSorteio;
        this.regraLance = regraLance;
        this.sorteioDaSobraObrigatorio = sorteioDaSobraObrigatorio;
    }

    public String getNome() {
        return nome;
    }

    /** Explicação em linguagem de jogador, para a tela. */
    public String getExplicacao() {
        return explicacao;
    }

    public RegraSorteio getRegraSorteio() {
        return regraSorteio;
    }

    public RegraLance getRegraLance() {
        return regraLance;
    }

    public boolean isSorteioDaSobraObrigatorio() {
        return sorteioDaSobraObrigatorio;
    }

    /** Descrição técnica: as peças que compõem a regra. */
    public String descricaoTecnica() {
        return regraSorteio.descricao() + " + " + regraLance.descricao()
                + (sorteioDaSobraObrigatorio ? " + sorteio da sobra obrigatório" : "");
    }

    @Override
    public String toString() {
        return nome + " (" + descricaoTecnica() + ")";
    }
}
