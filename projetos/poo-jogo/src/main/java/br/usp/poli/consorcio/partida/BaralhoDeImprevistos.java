package br.usp.poli.consorcio.partida;

import br.usp.poli.consorcio.dominio.aleatorio.GeradorAleatorio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * As cartas de imprevisto do jogo e a regra de quando sai uma. A cada assembleia em que o
 * jogador não é contemplado, há uma chance de sair uma carta, sorteada entre todas.
 *
 * <p>As cartas de alerta tratam de situações comuns de quem está num consórcio (promessa de
 * contemplação garantida, oferta pela cota, "embutido sem custo"): o jogador lê a situação e a
 * lição, sem efeito no caixa.</p>
 */
public class BaralhoDeImprevistos {

    /** Chance de sair uma carta numa assembleia. */
    public static final double CHANCE_POR_ASSEMBLEIA = 0.18;

    private final List<Imprevisto> cartas;

    public BaralhoDeImprevistos(List<Imprevisto> cartas) {
        if (cartas.isEmpty()) {
            throw new IllegalArgumentException("O baralho precisa de pelo menos uma carta");
        }
        this.cartas = new ArrayList<>(cartas);
    }

    /** O baralho do jogo. */
    public static BaralhoDeImprevistos padrao() {
        List<Imprevisto> c = new ArrayList<>();
        c.add(new Imprevisto("O carro quebrou",
                "Sem reserva de emergência, um imprevisto come o dinheiro que iria para o lance.",
                TipoDeImprevisto.RUIM, -3, 0));
        c.add(new Imprevisto("Despesa médica inesperada",
                "A reserva para emergências vem antes da reserva para o lance.",
                TipoDeImprevisto.RUIM, -4, 0));
        c.add(new Imprevisto("Contas atrasadas do mês passado",
                "Atrasar a parcela do consórcio pode levar à exclusão; outras contas também cobram juros.",
                TipoDeImprevisto.RUIM, -1.5, 0));
        c.add(new Imprevisto("Menos horas de trabalho neste mês",
                "Renda que oscila pede um caixa maior antes de arriscar um lance alto.",
                TipoDeImprevisto.RUIM, -2, 0));
        c.add(new Imprevisto("O aluguel foi reajustado em 6%",
                "Cada mês esperando pelo imóvel ficou mais caro. O custo de esperar não é fixo.",
                TipoDeImprevisto.RUIM, 0, 0.06));
        c.add(new Imprevisto("Chegou o 13º salário",
                "Uma entrada extra pode virar lance. Ou reserva, se o caixa estiver baixo.",
                TipoDeImprevisto.BOM, 4, 0));
        c.add(new Imprevisto("Trabalho extra no fim de semana",
                "Mais caixa, mais poder de lance.",
                TipoDeImprevisto.BOM, 2, 0));
        c.add(new Imprevisto("Restituição do imposto de renda",
                "Dinheiro que já era seu e volta de uma vez: bom momento para pensar no lance.",
                TipoDeImprevisto.BOM, 3, 0));
        c.add(new Imprevisto("Um vendedor promete contemplação garantida",
                "Desconfie. Ninguém pode garantir quando você será contemplado: depende de sorteio e de lance.",
                TipoDeImprevisto.ALERTA, 0, 0));
        c.add(new Imprevisto("Um conhecido quer comprar sua cota",
                "Vender a cota é possível, mas a transferência depende da concordância da administradora. "
                        + "Leia o contrato antes de fechar negócio.",
                TipoDeImprevisto.ALERTA, 0, 0));
        c.add(new Imprevisto("Oferecem um lance embutido \"sem custo\"",
                "Embutido não é de graça: ele sai da sua própria carta e você recebe um crédito menor.",
                TipoDeImprevisto.ALERTA, 0, 0));
        return new BaralhoDeImprevistos(c);
    }

    /**
     * Sorteia se sai carta nesta assembleia e qual, com um único número: se u &lt; chance, sai
     * carta, e a posição de u dentro de [0, chance) escolhe qual (uniforme entre as cartas).
     * Com dois sorteios seguidos, os primeiros números do {@code SplittableRandom} com sementes
     * pequenas saíam correlacionados e quase sempre a mesma carta aparecia.
     *
     * @return a carta, ou {@code null} se não sair nenhuma
     */
    public Imprevisto talvezSortear(GeradorAleatorio rng) {
        double u = rng.proximoDouble();
        if (u >= CHANCE_POR_ASSEMBLEIA) {
            return null;
        }
        int indice = (int) (u / CHANCE_POR_ASSEMBLEIA * cartas.size());
        return cartas.get(Math.min(indice, cartas.size() - 1));
    }

    public List<Imprevisto> getCartas() {
        return Collections.unmodifiableList(cartas);
    }
}
