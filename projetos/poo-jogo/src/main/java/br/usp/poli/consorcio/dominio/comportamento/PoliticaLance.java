package br.usp.poli.consorcio.dominio.comportamento;

import br.usp.poli.consorcio.dominio.grupo.Cota;
import br.usp.poli.consorcio.dominio.valor.Lance;

/**
 * Strategy: quanto uma cota oferece de lance numa assembleia (π no TCC).
 *
 * <p>Duas implementações: os consorciados simulados seguem a {@link PoliticaParametrica}
 * calibrada; a cota do jogador segue a {@link DecisaoJogador}, que repassa o que ele escolheu
 * na tela. O {@code Grupo} não sabe qual está usando.</p>
 */
public interface PoliticaLance {

    /**
     * @param cota cota não contemplada, com saldo devedor
     * @param assembleia número da assembleia (começa em 1)
     * @param prazo número total de assembleias do grupo (T)
     */
    Lance ofertar(Cota cota, int assembleia, int prazo);
}
