package br.usp.poli.consorcio.dominio.assembleia;

import br.usp.poli.consorcio.dominio.grupo.Cota;
import br.usp.poli.consorcio.dominio.valor.Lance;

/**
 * Resultado da apuração para uma cota vencedora: o que ela ofertou e o que de fato usa.
 * No pay-as-bid os dois coincidem; no preço uniforme todos usam o mesmo preço, que pode ser
 * menor que a oferta.
 */
public final class Vencedor {

    private final Cota cota;
    private final Lance ofertado;
    private final Lance usado;

    public Vencedor(Cota cota, Lance ofertado, Lance usado) {
        this.cota = cota;
        this.ofertado = ofertado;
        this.usado = usado;
    }

    public Cota getCota() {
        return cota;
    }

    public Lance getOfertado() {
        return ofertado;
    }

    public Lance getUsado() {
        return usado;
    }
}
