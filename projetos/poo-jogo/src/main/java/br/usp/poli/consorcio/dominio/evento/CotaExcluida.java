package br.usp.poli.consorcio.dominio.evento;

import br.usp.poli.consorcio.dominio.valor.NumeroCota;

/** Uma cota foi excluída do grupo por inadimplência (Res. BCB 285, art. 32). */
public final class CotaExcluida implements EventoDominio {

    private final NumeroCota cota;
    private final int assembleia;

    public CotaExcluida(NumeroCota cota, int assembleia) {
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
        return String.format("Assembleia %d: %s excluída por inadimplência.", assembleia, cota);
    }
}
