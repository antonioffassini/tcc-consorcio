package br.usp.poli.consorcio.dominio.assembleia;

import br.usp.poli.consorcio.dominio.aleatorio.GeradorAleatorio;
import br.usp.poli.consorcio.dominio.grupo.Cota;

import java.util.List;

/**
 * Strategy: como escolher a cota sorteada entre as elegíveis. Quem são as elegíveis e quanto
 * o fundo paga é decidido pelo {@code Grupo}; a estratégia só escolhe.
 */
public interface RegraSorteio {

    /**
     * @param elegiveis cotas que podem ser sorteadas (nunca vazia)
     * @param assembleia número da assembleia (começa em 1)
     * @return a cota sorteada, ou {@code null} se nenhuma puder ser escolhida
     */
    Cota sortear(List<Cota> elegiveis, int assembleia, GeradorAleatorio rng);

    String descricao();
}
