package br.usp.poli.consorcio.partida;

import java.util.Arrays;
import java.util.List;

/**
 * Objeto de valor: o termômetro do lance. Olha os menores lances vencedores das últimas
 * assembleias e diz se um lance tem chance baixa, média ou alta de vencer.
 *
 * <ul>
 *   <li>abaixo da mediana dos cortes recentes: baixa;</li>
 *   <li>entre a mediana e o maior corte recente: média;</li>
 *   <li>a partir do maior corte recente: alta.</li>
 * </ul>
 *
 * É só uma estimativa pelo passado: o corte de cada mês depende de quanto sobrou no fundo e
 * de quanto os outros ofertam, e isso muda.
 */
public final class ReguaDeLances {

    /** Quantas assembleias com vencedor por lance entram na conta. */
    public static final int JANELA = 6;

    private final double mediana;
    private final double maximo;
    private final int amostras;

    private ReguaDeLances(double mediana, double maximo, int amostras) {
        this.mediana = mediana;
        this.maximo = maximo;
        this.amostras = amostras;
    }

    /** @param cortesRecentes menores lances vencedores (fração do crédito), do mais antigo ao mais recente */
    static ReguaDeLances dos(List<Double> cortesRecentes) {
        if (cortesRecentes.isEmpty()) {
            return new ReguaDeLances(0, 0, 0);
        }
        double[] v = new double[cortesRecentes.size()];
        for (int i = 0; i < v.length; i++) {
            v[i] = cortesRecentes.get(i);
        }
        Arrays.sort(v);
        int meio = v.length / 2;
        double mediana = v.length % 2 == 1 ? v[meio] : (v[meio - 1] + v[meio]) / 2.0;
        return new ReguaDeLances(mediana, v[v.length - 1], v.length);
    }

    /** @param lanceTotal livre + embutido, em fração do crédito */
    public ChanceDeVencer avaliar(double lanceTotal) {
        if (amostras == 0) {
            return ChanceDeVencer.SEM_DADOS;
        }
        if (lanceTotal >= maximo) {
            return ChanceDeVencer.ALTA;
        }
        if (lanceTotal >= mediana) {
            return ChanceDeVencer.MEDIA;
        }
        return ChanceDeVencer.BAIXA;
    }

    public double getMediana() {
        return mediana;
    }

    public double getMaximo() {
        return maximo;
    }

    public int getAmostras() {
        return amostras;
    }
}
