package br.usp.poli.consorcio.dominio.evento;

import br.usp.poli.consorcio.dominio.valor.Lance;
import br.usp.poli.consorcio.dominio.valor.NumeroCota;
import br.usp.poli.consorcio.dominio.valor.Valor;

/** Uma cota foi contemplada, por sorteio ou por lance, com crédito ou com restituição. */
public final class CotaContemplada implements EventoDominio {

    private final NumeroCota cota;
    private final int assembleia;
    private final Canal canal;
    private final Finalidade finalidade;
    private final Lance lance;
    private final Valor pagoPeloFundo;

    public CotaContemplada(NumeroCota cota, int assembleia, Canal canal, Finalidade finalidade,
                           Lance lance, Valor pagoPeloFundo) {
        this.cota = cota;
        this.assembleia = assembleia;
        this.canal = canal;
        this.finalidade = finalidade;
        this.lance = lance;
        this.pagoPeloFundo = pagoPeloFundo;
    }

    public NumeroCota getCota() {
        return cota;
    }

    @Override
    public int getAssembleia() {
        return assembleia;
    }

    public Canal getCanal() {
        return canal;
    }

    public Finalidade getFinalidade() {
        return finalidade;
    }

    /** Lance efetivamente usado (livre pago e embutido); {@code Lance.NENHUM} no sorteio. */
    public Lance getLance() {
        return lance;
    }

    /** Quanto saiu do fundo: 1 − embutido no crédito, o valor pago na restituição. */
    public Valor getPagoPeloFundo() {
        return pagoPeloFundo;
    }

    @Override
    public String descricao() {
        if (finalidade == Finalidade.RESTITUICAO) {
            return String.format("Assembleia %d: %s (excluída) sorteada; recebe de volta o que pagou (%.1f%% do crédito).",
                    assembleia, cota, pagoPeloFundo.emFracao() * 100);
        }
        if (canal == Canal.SORTEIO) {
            return String.format("Assembleia %d: %s contemplada por sorteio.", assembleia, cota);
        }
        return String.format("Assembleia %d: %s contemplada por lance de %.1f%% (livre %.1f%%, embutido %.1f%%).",
                assembleia, cota, lance.total() * 100, lance.getLivre().emFracao() * 100,
                lance.getEmbutido().emFracao() * 100);
    }
}
