package br.usp.poli.consorcio.dominio.assembleia;

import br.usp.poli.consorcio.dominio.valor.Valor;

import java.util.List;

/**
 * Strategy: como apurar os lances com o saldo que sobrou depois do sorteio.
 *
 * <p>A estratégia só calcula quem vence e quanto cada um usa; quem mexe no fundo e nas cotas
 * é o {@code Grupo}. Assim nenhuma regra alternativa consegue furar as invariantes.</p>
 *
 * <p>Vencer custa ao fundo (1 − embutido) e traz o lance livre: a contemplação só é viável
 * se o saldo cobrir a diferença (Lei 11.795, art. 23).</p>
 */
public interface RegraLance {

    /**
     * @param saldo saldo do fundo depois do sorteio
     * @param ofertas ofertas na ordem das cotas (número crescente)
     * @return os vencedores, na ordem de apuração
     */
    List<Vencedor> apurar(Valor saldo, List<OfertaDeLance> ofertas);

    String descricao();
}
