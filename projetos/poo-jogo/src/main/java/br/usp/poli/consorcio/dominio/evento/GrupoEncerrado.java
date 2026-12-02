package br.usp.poli.consorcio.dominio.evento;

import br.usp.poli.consorcio.dominio.valor.Valor;

/** O grupo fez a última assembleia e restituiu os excluídos remanescentes. */
public final class GrupoEncerrado implements EventoDominio {

    private final int assembleia;
    private final Valor saldoFinal;

    public GrupoEncerrado(int assembleia, Valor saldoFinal) {
        this.assembleia = assembleia;
        this.saldoFinal = saldoFinal;
    }

    @Override
    public int getAssembleia() {
        return assembleia;
    }

    public Valor getSaldoFinal() {
        return saldoFinal;
    }

    @Override
    public String descricao() {
        return String.format("Grupo encerrado; saldo final %.2f%% do crédito.", saldoFinal.emFracao() * 100);
    }
}
