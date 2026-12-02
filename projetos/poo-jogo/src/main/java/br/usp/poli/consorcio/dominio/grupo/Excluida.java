package br.usp.poli.consorcio.dominio.grupo;

import br.usp.poli.consorcio.dominio.valor.Valor;

/**
 * Cota excluída por inadimplência. Não paga e não dá lance, mas continua concorrendo ao
 * sorteio: se sorteada, recebe de volta o que pagou (Lei 11.795, arts. 22, § 2º, e 30).
 */
public class Excluida extends SituacaoCota {

    @Override
    public String nome() {
        return "Excluida";
    }

    @Override
    public boolean concorreComoExcluida() {
        return true;
    }

    @Override
    public boolean restituiNoEncerramento() {
        return true;
    }

    @Override
    public Valor custoDeContemplacao(Cota cota) {
        return cota.getPago();
    }
}
