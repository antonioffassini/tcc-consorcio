package br.usp.poli.consorcio.dominio.assembleia;

import java.util.ArrayList;
import java.util.List;

/**
 * As regras de contemplação estudadas no TCC, montadas com as peças de sorteio e de lance
 * (padrão Factory). As definições seguem {@code src/sim/regras.py}:
 *
 * <table>
 *   <tr><th>Regra</th><th>Sorteio</th><th>Lance</th><th>Sobra</th></tr>
 *   <tr><td>M0 (vigente)</td><td>uniforme</td><td>pay-as-bid</td><td>contrato</td></tr>
 *   <tr><td>M1</td><td>ponderado pela espera, β = 1</td><td>pay-as-bid</td><td>contrato</td></tr>
 *   <tr><td>M2</td><td>uniforme</td><td>preço uniforme</td><td>contrato</td></tr>
 *   <tr><td>M3 = M3^rs(0,05)</td><td>uniforme</td><td>preço uniforme, mínimo 5%</td><td>obrigatório</td></tr>
 *   <tr><td>M4 = M3x_p0.05_b0.25_s1</td><td>ponderado, β = 0,25</td><td>preço uniforme, mínimo 5%</td><td>obrigatório</td></tr>
 * </table>
 *
 * A família M4f do TCC (lance fixo) não foi portada.
 */
public final class CatalogoDeRegras {

    private CatalogoDeRegras() {
    }

    public static RegraContemplacao m0() {
        return new RegraContemplacao("M0",
                "Regra vigente: primeiro um sorteio entre todos; depois, com o dinheiro que sobrou, "
                        + "vencem os maiores lances e cada um paga o que ofereceu.",
                new SorteioUniforme(), new LancePayAsBid(), false);
    }

    public static RegraContemplacao m1(double beta) {
        return new RegraContemplacao("M1",
                "Sorteio que dá mais chance a quem está há mais tempo no grupo; lance como no M0.",
                new SorteioPonderado(1.0, beta), new LancePayAsBid(), false);
    }

    public static RegraContemplacao m1() {
        return m1(1.0);
    }

    public static RegraContemplacao m2() {
        return new RegraContemplacao("M2",
                "Sorteio como no M0; no lance, todos os vencedores pagam o mesmo preço: o maior lance que perdeu.",
                new SorteioUniforme(), new LancePrecoUniforme(), false);
    }

    public static RegraContemplacao m3() {
        return new RegraContemplacao("M3",
                "Preço uniforme com lance mínimo de 5%; se ainda sobrar dinheiro para uma carta, ela vai a sorteio.",
                new SorteioUniforme(), new LancePrecoUniforme(0.05), true);
    }

    public static RegraContemplacao m4() {
        return new RegraContemplacao("M4",
                "O M3 com sorteio que favorece um pouco quem espera há mais tempo.",
                new SorteioPonderado(1.0, 0.25), new LancePrecoUniforme(0.05), true);
    }

    public static List<RegraContemplacao> todas() {
        List<RegraContemplacao> regras = new ArrayList<>();
        regras.add(m0());
        regras.add(m1());
        regras.add(m2());
        regras.add(m3());
        regras.add(m4());
        return regras;
    }

    /** Regra pelo nome ("M0" a "M4"). */
    public static RegraContemplacao porNome(String nome) {
        for (RegraContemplacao regra : todas()) {
            if (regra.getNome().equalsIgnoreCase(nome)) {
                return regra;
            }
        }
        throw new IllegalArgumentException("Regra desconhecida: " + nome + " (use M0, M1, M2, M3 ou M4)");
    }
}
