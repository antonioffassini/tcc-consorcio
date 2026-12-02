package br.usp.poli.consorcio.dominio.comportamento;

import br.usp.poli.consorcio.dominio.grupo.Cota;
import br.usp.poli.consorcio.dominio.valor.Lance;
import br.usp.poli.consorcio.dominio.valor.NumeroCota;

/**
 * A política da cota do jogador: oferta o lance que ele escolheu para esta assembleia. As
 * demais cotas seguem a política dos consorciados simulados, que fica guardada aqui dentro
 * (composição: uma política que usa outra).
 *
 * <p>O lance é limitado ao saldo devedor da cota (invariante I6): ninguém antecipa mais do
 * que deve.</p>
 */
public class DecisaoJogador implements PoliticaLance {

    private final NumeroCota cotaDoJogador;
    private final PoliticaLance demaisCotas;
    private Lance lanceDaVez = Lance.NENHUM;

    public DecisaoJogador(NumeroCota cotaDoJogador, PoliticaLance demaisCotas) {
        this.cotaDoJogador = cotaDoJogador;
        this.demaisCotas = demaisCotas;
    }

    /** Guarda o lance escolhido pelo jogador para a próxima assembleia. */
    public void definirLance(Lance lance) {
        this.lanceDaVez = lance;
    }

    @Override
    public Lance ofertar(Cota cota, int assembleia, int prazo) {
        if (!cota.getNumero().equals(cotaDoJogador)) {
            return demaisCotas.ofertar(cota, assembleia, prazo);
        }
        double devedor = cota.getDevedor().emFracao();
        double livre = Math.min(lanceDaVez.getLivre().emFracao(), devedor);
        double embutido = Math.min(lanceDaVez.getEmbutido().emFracao(), devedor - livre);
        return Lance.de(livre, Math.max(0, embutido));
    }

    public NumeroCota getCotaDoJogador() {
        return cotaDoJogador;
    }
}
