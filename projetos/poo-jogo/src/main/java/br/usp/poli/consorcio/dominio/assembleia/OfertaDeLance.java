package br.usp.poli.consorcio.dominio.assembleia;

import br.usp.poli.consorcio.dominio.grupo.Cota;
import br.usp.poli.consorcio.dominio.valor.Lance;

/** O lance que uma cota oferece numa assembleia. */
public final class OfertaDeLance {

    private final Cota cota;
    private final Lance lance;

    public OfertaDeLance(Cota cota, Lance lance) {
        this.cota = cota;
        this.lance = lance;
    }

    public Cota getCota() {
        return cota;
    }

    public Lance getLance() {
        return lance;
    }

    public double total() {
        return lance.total();
    }
}
