package br.usp.poli.consorcio.pesquisa;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Os momentos de uma réplica, com as mesmas fórmulas de {@code momentos_simulados} em
 * {@code src/sim/grupo.py} e de {@code roda} em {@code src/sim/docking.py}.
 *
 * <ul>
 *   <li>{@code frac_lance}: contemplações por lance / contemplações (de crédito);</li>
 *   <li>{@code taxa_contempl_mediana}: mediana mensal de contemplações / ativas;</li>
 *   <li>{@code frac_sem_contempl}: fração dos meses sem nenhuma contemplação;</li>
 *   <li>{@code espera_media}, {@code espera_dp}: espera das cotas contempladas (desvio populacional, como {@code np.std}).</li>
 * </ul>
 */
public final class Momentos {

    /** As chaves de {@code MOMENTOS} em docking.py, na mesma ordem. */
    public static final List<String> NOMES = Arrays.asList(
            "contempl_sorteio", "contempl_lance", "restituicoes", "frac_lance", "taxa_contempl_mediana",
            "frac_sem_contempl", "espera_media", "espera_dp", "lances_livres", "lances_embutidos",
            "entradas", "saidas", "saldo_final", "cotas_total");

    private Momentos() {
    }

    public static Map<String, Object> calcular(ResultadoSimulacao r, boolean comSeries) {
        int[] sorteio = r.getContemplacoesPorSorteio();
        int[] lance = r.getContemplacoesPorLance();
        int[] restituicoes = r.getRestituicoes();
        int[] ativas = r.getAtivas();

        int somaSorteio = soma(sorteio);
        int somaLance = soma(lance);
        int meses = sorteio.length;
        double[] taxa = new double[meses];
        int mesesSemContemplacao = 0;
        for (int i = 0; i < meses; i++) {
            int total = sorteio[i] + lance[i];
            taxa[i] = total / (double) Math.max(ativas[i], 1);
            if (total == 0) {
                mesesSemContemplacao++;
            }
        }

        List<Integer> esperas = r.esperas();
        Double esperaMedia = null;
        Double esperaDp = null;
        if (!esperas.isEmpty()) {
            double s = 0;
            for (int e : esperas) {
                s += e;
            }
            esperaMedia = s / esperas.size();
            double q = 0;
            for (int e : esperas) {
                q += (e - esperaMedia) * (e - esperaMedia);
            }
            esperaDp = Math.sqrt(q / esperas.size());
        }

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("semente", r.getSemente());
        m.put("contempl_sorteio", somaSorteio);
        m.put("contempl_lance", somaLance);
        m.put("restituicoes", soma(restituicoes));
        m.put("frac_lance", somaLance / (double) Math.max(somaSorteio + somaLance, 1));
        m.put("taxa_contempl_mediana", mediana(taxa));
        m.put("frac_sem_contempl", meses == 0 ? 0.0 : mesesSemContemplacao / (double) meses);
        m.put("espera_media", esperaMedia);
        m.put("espera_dp", esperaDp);
        m.put("lances_livres", r.getLancesLivres());
        m.put("lances_embutidos", r.getLancesEmbutidos());
        m.put("entradas", r.getGrupo().getEntradas().emFracao());
        m.put("saidas", r.getGrupo().getSaidas().emFracao());
        m.put("saldo_final", r.getGrupo().getSaldo().emFracao());
        m.put("cotas_total", r.getGrupo().getCotas().size());
        if (comSeries) {
            Map<String, Object> series = new LinkedHashMap<>();
            series.put("contempl_sorteio", lista(sorteio));
            series.put("contempl_lance", lista(lance));
            series.put("restituicoes", lista(restituicoes));
            series.put("ativas", lista(ativas));
            List<Double> saldo = new ArrayList<>();
            for (double v : r.getSaldo()) {
                saldo.add(v);
            }
            series.put("saldo", saldo);
            m.put("series", series);
        }
        return m;
    }

    /** Média, desvio amostral (ddof = 1) e n de cada momento entre as réplicas, como o {@code agregado} do Python. */
    public static Map<String, Object> agregar(List<Map<String, Object>> porSemente) {
        Map<String, Object> agregado = new LinkedHashMap<>();
        for (String nome : NOMES) {
            List<Double> valores = new ArrayList<>();
            for (Map<String, Object> linha : porSemente) {
                Object v = linha.get(nome);
                if (v != null) {
                    valores.add(((Number) v).doubleValue());
                }
            }
            Map<String, Object> resumo = new LinkedHashMap<>();
            Double media = null;
            Double dp = null;
            if (!valores.isEmpty()) {
                double s = 0;
                for (double v : valores) {
                    s += v;
                }
                media = s / valores.size();
                if (valores.size() > 1) {
                    double q = 0;
                    for (double v : valores) {
                        q += (v - media) * (v - media);
                    }
                    dp = Math.sqrt(q / (valores.size() - 1));
                }
            }
            resumo.put("media", media);
            resumo.put("dp", dp);
            resumo.put("n", valores.size());
            agregado.put(nome, resumo);
        }
        return agregado;
    }

    static double mediana(double[] valores) {
        if (valores.length == 0) {
            return Double.NaN;
        }
        double[] ordenados = valores.clone();
        Arrays.sort(ordenados);
        int meio = ordenados.length / 2;
        if (ordenados.length % 2 == 1) {
            return ordenados[meio];
        }
        return (ordenados[meio - 1] + ordenados[meio]) / 2.0;
    }

    private static int soma(int[] v) {
        int s = 0;
        for (int x : v) {
            s += x;
        }
        return s;
    }

    private static List<Integer> lista(int[] v) {
        List<Integer> l = new ArrayList<>();
        for (int x : v) {
            l.add(x);
        }
        return l;
    }
}
