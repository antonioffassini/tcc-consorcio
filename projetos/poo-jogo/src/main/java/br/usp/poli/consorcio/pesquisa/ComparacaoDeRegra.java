package br.usp.poli.consorcio.pesquisa;

import br.usp.poli.consorcio.dominio.assembleia.RegraContemplacao;
import br.usp.poli.consorcio.dominio.grupo.Cota;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Resumo de uma regra de contemplação em várias réplicas: quem espera quanto. É o que o modo
 * "regulador" do jogo mostra — a mesma pergunta da H3 do TCC, em versão para a tela (não
 * substitui a análise de bem-estar do TCC).
 *
 * <p>Os grupos de liquidez e de urgência são os terços dos consorciados fundadores (os que
 * entraram na assembleia 1), em cada réplica.</p>
 */
public class ComparacaoDeRegra {

    private final String regra;
    private final String explicacao;
    private final int replicas;
    private final double esperaMedia;
    private final double esperaMenosLiquidos;
    private final double esperaMaisLiquidos;
    private final double esperaMenosUrgentes;
    private final double esperaMaisUrgentes;
    private final double fracaoPorLance;
    private final double lanceMedioVencedor;

    private ComparacaoDeRegra(String regra, String explicacao, int replicas, double[] medias) {
        this.regra = regra;
        this.explicacao = explicacao;
        this.replicas = replicas;
        this.esperaMedia = medias[0];
        this.esperaMenosLiquidos = medias[1];
        this.esperaMaisLiquidos = medias[2];
        this.esperaMenosUrgentes = medias[3];
        this.esperaMaisUrgentes = medias[4];
        this.fracaoPorLance = medias[5];
        this.lanceMedioVencedor = medias[6];
    }

    /** Resume as réplicas de uma regra (todas rodadas com as mesmas sementes nas outras regras). */
    public static ComparacaoDeRegra resumir(RegraContemplacao regra, List<ResultadoSimulacao> replicas) {
        double[] soma = new double[7];
        for (ResultadoSimulacao r : replicas) {
            List<Cota> fundadoras = new ArrayList<>();
            for (Cota cota : r.getGrupo().getCotas()) {
                if (cota.getAssembleiaDeEntrada() == 1) {
                    fundadoras.add(cota);
                }
            }
            double[] liquidez = new double[fundadoras.size()];
            double[] urgencia = new double[fundadoras.size()];
            for (int i = 0; i < fundadoras.size(); i++) {
                liquidez[i] = fundadoras.get(i).getPerfil().getLiquidez();
                urgencia[i] = fundadoras.get(i).getPerfil().getUrgencia();
            }
            double[] corteLiquidez = tercis(liquidez);
            double[] corteUrgencia = tercis(urgencia);

            Media todas = new Media();
            Media poucaLiquidez = new Media();
            Media muitaLiquidez = new Media();
            Media poucaUrgencia = new Media();
            Media muitaUrgencia = new Media();
            for (Cota cota : fundadoras) {
                if (!cota.foiContemplada()) {
                    continue;
                }
                double espera = cota.espera();
                todas.somar(espera);
                double l = cota.getPerfil().getLiquidez();
                double u = cota.getPerfil().getUrgencia();
                if (l <= corteLiquidez[0]) poucaLiquidez.somar(espera);
                if (l > corteLiquidez[1]) muitaLiquidez.somar(espera);
                if (u <= corteUrgencia[0]) poucaUrgencia.somar(espera);
                if (u > corteUrgencia[1]) muitaUrgencia.somar(espera);
            }

            int sorteio = 0;
            int lance = 0;
            for (int x : r.getContemplacoesPorSorteio()) sorteio += x;
            for (int x : r.getContemplacoesPorLance()) lance += x;

            soma[0] += todas.valor();
            soma[1] += poucaLiquidez.valor();
            soma[2] += muitaLiquidez.valor();
            soma[3] += poucaUrgencia.valor();
            soma[4] += muitaUrgencia.valor();
            soma[5] += lance / (double) Math.max(sorteio + lance, 1);
            soma[6] += lance == 0 ? 0 : (r.getLancesLivres() + r.getLancesEmbutidos()) / lance;
        }
        double[] medias = new double[7];
        for (int i = 0; i < 7; i++) {
            medias[i] = soma[i] / Math.max(replicas.size(), 1);
        }
        return new ComparacaoDeRegra(regra.getNome(), regra.getExplicacao(), replicas.size(), medias);
    }

    private static double[] tercis(double[] valores) {
        double[] ordenados = valores.clone();
        Arrays.sort(ordenados);
        int n = ordenados.length;
        if (n == 0) {
            return new double[] {0, 0};
        }
        return new double[] {ordenados[(n - 1) / 3], ordenados[(2 * (n - 1)) / 3]};
    }

    /** Média simples que tolera lista vazia. */
    private static class Media {
        private double soma = 0;
        private int n = 0;

        void somar(double v) {
            soma += v;
            n++;
        }

        double valor() {
            return n == 0 ? 0 : soma / n;
        }
    }

    public String getRegra() {
        return regra;
    }

    public String getExplicacao() {
        return explicacao;
    }

    public int getReplicas() {
        return replicas;
    }

    public double getEsperaMedia() {
        return esperaMedia;
    }

    public double getEsperaMenosLiquidos() {
        return esperaMenosLiquidos;
    }

    public double getEsperaMaisLiquidos() {
        return esperaMaisLiquidos;
    }

    public double getEsperaMenosUrgentes() {
        return esperaMenosUrgentes;
    }

    public double getEsperaMaisUrgentes() {
        return esperaMaisUrgentes;
    }

    public double getFracaoPorLance() {
        return fracaoPorLance;
    }

    public double getLanceMedioVencedor() {
        return lanceMedioVencedor;
    }
}
