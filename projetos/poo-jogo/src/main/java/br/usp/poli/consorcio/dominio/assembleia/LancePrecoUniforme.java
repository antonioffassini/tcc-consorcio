package br.usp.poli.consorcio.dominio.assembleia;

import br.usp.poli.consorcio.dominio.valor.Lance;
import br.usp.poli.consorcio.dominio.valor.Valor;

import java.util.ArrayList;
import java.util.List;

/**
 * Lance de preço uniforme: os k maiores lances vencem e todos pagam o mesmo preço, o
 * (k+1)-ésimo maior lance (o primeiro recusado), nunca abaixo do lance mínimo.
 *
 * <p>Porte de {@code LanceUniforme} em {@code src/sim/regras.py}. Com lance mínimo 0 é o M2;
 * com 5% é o lance do M3 e do M4 do TCC.</p>
 *
 * <p>Cada vencedor paga o preço p com dinheiro próprio até o que ofertou de livre e completa
 * com embutido. A saída líquida do fundo por vencedor é 1 − p; k vencedores são viáveis se
 * saldo ≥ k × (1 − p). Como p não cresce com k, basta aumentar k até a conta falhar.</p>
 */
public class LancePrecoUniforme implements RegraLance {

    private final double lanceMinimo;

    public LancePrecoUniforme() {
        this(0.0);
    }

    public LancePrecoUniforme(double lanceMinimo) {
        this.lanceMinimo = lanceMinimo;
    }

    @Override
    public List<Vencedor> apurar(Valor saldo, List<OfertaDeLance> ofertas) {
        List<OfertaDeLance> ordenadas = new ArrayList<>();
        for (OfertaDeLance oferta : ofertas) {
            if (oferta.total() > 0 && oferta.total() >= lanceMinimo - Valor.EPS) {
                ordenadas.add(oferta);
            }
        }
        ordenadas.sort((a, b) -> Double.compare(b.total(), a.total()));

        double r = saldo.emFracao();
        int k = 0;
        while (k < ordenadas.size()) {
            double preco = precoCom(k + 1, ordenadas);
            if (r + Valor.EPS < (k + 1) * (1.0 - preco)) {
                break;
            }
            k++;
        }

        List<Vencedor> vencedores = new ArrayList<>();
        if (k == 0) {
            return vencedores;
        }
        double preco = precoCom(k, ordenadas);
        for (int i = 0; i < k; i++) {
            OfertaDeLance oferta = ordenadas.get(i);
            double livre = Math.min(oferta.getLance().getLivre().emFracao(), preco);
            double embutido = preco - livre;
            vencedores.add(new Vencedor(oferta.getCota(), oferta.getLance(), Lance.de(livre, embutido)));
        }
        return vencedores;
    }

    /** Preço com k vencedores: o (k+1)-ésimo maior lance (zero se não houver), no mínimo o lance mínimo. */
    private double precoCom(int k, List<OfertaDeLance> ordenadas) {
        double primeiroRecusado = k < ordenadas.size() ? ordenadas.get(k).total() : 0.0;
        return Math.max(primeiroRecusado, lanceMinimo);
    }

    @Override
    public String descricao() {
        if (lanceMinimo > 0) {
            return String.format("lance de preço uniforme com mínimo de %.0f%% (todos pagam o primeiro lance recusado)", lanceMinimo * 100);
        }
        return "lance de preço uniforme (todos pagam o primeiro lance recusado)";
    }
}
