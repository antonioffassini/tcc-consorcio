package br.usp.poli.consorcio.dominio.grupo;

import br.usp.poli.consorcio.dominio.valor.Lance;
import br.usp.poli.consorcio.dominio.valor.NumeroCota;

/**
 * Objeto de valor: uma oferta de lance depois da apuração, com o resultado (venceu ou não).
 * O {@code ResultadoAssembleia} guarda todas, da maior para a menor, para quem quiser ver a
 * assembleia "por dentro" (o jogo mostra o ranking ao jogador).
 */
public final class OfertaApurada {

    private final NumeroCota cota;
    private final Lance ofertado;
    private final boolean venceu;

    OfertaApurada(NumeroCota cota, Lance ofertado, boolean venceu) {
        this.cota = cota;
        this.ofertado = ofertado;
        this.venceu = venceu;
    }

    public NumeroCota getCota() {
        return cota;
    }

    public Lance getOfertado() {
        return ofertado;
    }

    /** Percentual total ofertado (livre + embutido). */
    public double total() {
        return ofertado.total();
    }

    public boolean isVenceu() {
        return venceu;
    }
}
