package br.usp.poli.consorcio.dominio.comportamento;

import br.usp.poli.consorcio.dominio.grupo.Cota;
import br.usp.poli.consorcio.dominio.valor.Lance;

/**
 * Comportamento dos consorciados simulados (porte de {@code lance_politica} em
 * {@code src/sim/grupo.py}).
 *
 * <pre>
 *   alvo     = max(0, φ0 + φ1·θ + φ2·restante),  restante = (T − t)/T, t a partir de 0
 *   livre    = min(alvo, λ, saldo devedor)
 *   embutido = min(alvo − livre, teto do embutido, saldo devedor − livre)
 * </pre>
 *
 * Quem tem mais urgência (θ) oferece mais; o dinheiro próprio vem primeiro, até a liquidez
 * (λ), e o embutido completa o resto até o teto.
 */
public class PoliticaParametrica implements PoliticaLance {

    private final double phi0;
    private final double phi1;
    private final double phi2;
    private final double tetoEmbutido;

    public PoliticaParametrica(double phi0, double phi1, double phi2, double tetoEmbutido) {
        this.phi0 = phi0;
        this.phi1 = phi1;
        this.phi2 = phi2;
        this.tetoEmbutido = tetoEmbutido;
    }

    @Override
    public Lance ofertar(Cota cota, int assembleia, int prazo) {
        double restante = (prazo - (assembleia - 1)) / (double) prazo;
        double alvo = Math.max(0.0, phi0 + phi1 * cota.getPerfil().getUrgencia() + phi2 * restante);
        double devedor = cota.getDevedor().emFracao();

        double livre = Math.min(Math.min(alvo, cota.getPerfil().getLiquidez()), devedor);
        double embutido = Math.min(Math.min(alvo - livre, tetoEmbutido), devedor - livre);
        if (embutido < 0) {
            embutido = 0;
        }
        return Lance.de(livre, embutido);
    }
}
