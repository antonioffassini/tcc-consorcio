package br.usp.poli.consorcio.dominio.evento;

import br.usp.poli.consorcio.dominio.valor.NumeroCota;

/**
 * Uma cota não contemplada deixou de pagar. Fica inadimplente: não paga nem concorre, e é
 * excluída depois de alguns vencimentos sem pagamento (Res. BCB 285, art. 32, II: três).
 */
public final class CotaInadimplente implements EventoDominio {

    private final NumeroCota cota;
    private final int assembleia;

    public CotaInadimplente(NumeroCota cota, int assembleia) {
        this.cota = cota;
        this.assembleia = assembleia;
    }

    public NumeroCota getCota() {
        return cota;
    }

    @Override
    public int getAssembleia() {
        return assembleia;
    }

    @Override
    public String descricao() {
        return String.format("Assembleia %d: %s deixou de pagar.", assembleia, cota);
    }
}
