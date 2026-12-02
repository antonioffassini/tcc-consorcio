package br.usp.poli.consorcio.dominio.assembleia;

import br.usp.poli.consorcio.dominio.valor.Lance;
import br.usp.poli.consorcio.dominio.valor.Valor;

import java.util.ArrayList;
import java.util.List;

/**
 * Lance "pay-as-bid": vence quem oferta o maior percentual, e cada vencedor paga o próprio
 * lance. É a prática vigente (M0) e também a de M1.
 *
 * <p>Porte de {@code regra_M0} em {@code src/sim/grupo.py}: ordena da maior para a menor
 * oferta (empate: menor número de cota primeiro, porque a ordenação do Java é estável); para
 * no primeiro lance zero ou no primeiro que o saldo não cobre.</p>
 *
 * <p>Com {@code lanceMinimo} > 0, só concorrem ofertas a partir desse valor
 * ({@code LancePayAsBidReserva}, diagnóstico do TCC).</p>
 */
public class LancePayAsBid implements RegraLance {

    private final double lanceMinimo;

    public LancePayAsBid() {
        this(0.0);
    }

    public LancePayAsBid(double lanceMinimo) {
        this.lanceMinimo = lanceMinimo;
    }

    @Override
    public List<Vencedor> apurar(Valor saldo, List<OfertaDeLance> ofertas) {
        List<OfertaDeLance> ordenadas = new ArrayList<>();
        for (OfertaDeLance oferta : ofertas) {
            if (oferta.total() >= lanceMinimo - Valor.EPS) {
                ordenadas.add(oferta);
            }
        }
        ordenadas.sort((a, b) -> Double.compare(b.total(), a.total()));

        List<Vencedor> vencedores = new ArrayList<>();
        double r = saldo.emFracao();
        for (OfertaDeLance oferta : ordenadas) {
            double b = oferta.total();
            if (b <= 0 || r + b < 1.0 - Valor.EPS) {
                break;
            }
            Lance lance = oferta.getLance();
            r = r + lance.getLivre().emFracao() - (1.0 - lance.getEmbutido().emFracao());
            vencedores.add(new Vencedor(oferta.getCota(), lance, lance));
        }
        return vencedores;
    }

    @Override
    public String descricao() {
        if (lanceMinimo > 0) {
            return String.format("lance pay-as-bid com mínimo de %.0f%%", lanceMinimo * 100);
        }
        return "lance pay-as-bid (cada vencedor paga o que ofertou)";
    }
}
