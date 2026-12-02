package br.usp.poli.consorcio.dominio.evento;

import br.usp.poli.consorcio.dominio.valor.NumeroCota;
import br.usp.poli.consorcio.dominio.valor.Valor;

/**
 * Restituição no encerramento do grupo a uma cota excluída que nunca foi sorteada. O valor
 * pode ser menor que o pago, se o saldo final não cobrir (Lei 11.795, arts. 30 a 32).
 */
public final class CotaRestituida implements EventoDominio {

    private final NumeroCota cota;
    private final int assembleia;
    private final Valor valor;

    public CotaRestituida(NumeroCota cota, int assembleia, Valor valor) {
        this.cota = cota;
        this.assembleia = assembleia;
        this.valor = valor;
    }

    public NumeroCota getCota() {
        return cota;
    }

    @Override
    public int getAssembleia() {
        return assembleia;
    }

    public Valor getValor() {
        return valor;
    }

    @Override
    public String descricao() {
        return String.format("Encerramento: %s (excluída) restituída com %.1f%% do crédito.", cota, valor.emFracao() * 100);
    }
}
