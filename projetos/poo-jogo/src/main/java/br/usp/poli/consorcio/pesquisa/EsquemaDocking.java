package br.usp.poli.consorcio.pesquisa;

import br.usp.poli.consorcio.dominio.assembleia.CatalogoDeRegras;
import br.usp.poli.consorcio.dominio.assembleia.RegraContemplacao;
import br.usp.poli.consorcio.dominio.grupo.ConfiguracaoGrupo;
import br.usp.poli.consorcio.dominio.grupo.ConstrutorDeConfiguracao;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * O esquema JSON {@code docking-1}, definido em {@code src/sim/docking.py}: é a "linguagem
 * publicada" entre este projeto e o TCC. Os dois lados não compartilham código, só este
 * formato (regra 7 do CLAUDE.md).
 *
 * <p>Esta classe traduz as chaves do Python ({@code N}, {@code phi0}, {@code emb_max}...)
 * para a configuração do núcleo e de volta. Ela só lida com mapas; ler e gravar o arquivo é
 * trabalho do adaptador de linha de comando.</p>
 */
public final class EsquemaDocking {

    public static final String VERSAO = "docking-1";

    /** Os campos de {@code Parametros} em grupo.py. Qualquer outra chave é erro, como no Python. */
    public static final List<String> CAMPOS = Arrays.asList(
            "N", "T", "vagas_sorteio", "h", "h_idade", "rho", "atraso_exclusao", "theta_dist",
            "mu_theta", "sd_theta", "gamma_forma", "gamma_media", "mist_p", "mist_baixo", "mist_alto",
            "a_lam", "b_lam", "lam_max", "phi0", "phi1", "phi2", "emb_max", "sorteio_sobra",
            "sorteio_excluidos", "vagas_excluidos", "teto_restituicao", "rend_fundo");

    private EsquemaDocking() {
    }

    /** Parâmetros do JSON → configuração. Chaves ausentes ficam com o padrão do motor Python. */
    public static ConfiguracaoGrupo configuracaoDe(Map<String, Object> p) {
        List<String> desconhecidas = new ArrayList<>();
        for (String chave : p.keySet()) {
            if (!CAMPOS.contains(chave)) {
                desconhecidas.add(chave);
            }
        }
        if (!desconhecidas.isEmpty()) {
            throw new IllegalArgumentException("parâmetros desconhecidos: " + desconhecidas);
        }
        String forma = texto(p, "theta_dist", "lognormal");
        if (!forma.equals("lognormal")) {
            throw new IllegalArgumentException("theta_dist = " + forma + " não foi portada para o Java (só lognormal)");
        }

        ConstrutorDeConfiguracao c = new ConstrutorDeConfiguracao()
                .cotas(inteiro(p, "N", 600))
                .prazo(inteiro(p, "T", 200))
                .vagasSorteio(numero(p, "vagas_sorteio", 1.0))
                .riscoMensal(numero(p, "h", 0.0))
                .recolocacao(numero(p, "rho", 0.0))
                .atrasoParaExclusao(inteiro(p, "atraso_exclusao", 0))
                .urgencia(numero(p, "mu_theta", 0.0), numero(p, "sd_theta", 0.5))
                .liquidez(numero(p, "a_lam", 2.0), numero(p, "b_lam", 5.0), numero(p, "lam_max", 0.6))
                .politicaDeLance(numero(p, "phi0", 0.10), numero(p, "phi1", 0.10), numero(p, "phi2", -0.10))
                .tetoEmbutido(numero(p, "emb_max", 0.0))
                .sorteioDaSobra(booleano(p, "sorteio_sobra", false))
                .rendimentoDoFundo(numero(p, "rend_fundo", 0.0));

        Object hIdade = p.get("h_idade");
        if (hIdade != null) {
            List<?> partes = (List<?>) hIdade;
            c.riscoPorIdade(vetor(partes.get(0)), vetor(partes.get(1)));
        }

        String excluidas = texto(p, "sorteio_excluidos", "comum");
        if (excluidas.equals("separado")) {
            c.sorteioDeExcluidasSeparado(inteiro(p, "vagas_excluidos", 1), numero(p, "teto_restituicao", 0.0));
        } else if (!excluidas.equals("comum")) {
            throw new IllegalArgumentException("sorteio_excluidos deve ser 'comum' ou 'separado': " + excluidas);
        }
        return c.construir();
    }

    /** Configuração → parâmetros completos, com os nomes do Python (para o eco da entrada). */
    public static Map<String, Object> parametrosDe(ConfiguracaoGrupo cfg) {
        Map<String, Object> p = new LinkedHashMap<>();
        p.put("N", cfg.getCotas());
        p.put("T", cfg.getPrazo());
        p.put("vagas_sorteio", cfg.getVagasSorteio());
        p.put("h", cfg.getRiscoMensal());
        if (cfg.temRiscoPorIdade()) {
            List<Object> hIdade = new ArrayList<>();
            hIdade.add(lista(cfg.getCortesDeIdade()));
            hIdade.add(lista(cfg.getRiscosPorIdade()));
            p.put("h_idade", hIdade);
        } else {
            p.put("h_idade", null);
        }
        p.put("rho", cfg.getRecolocacao());
        p.put("atraso_exclusao", cfg.getAtrasoParaExclusao());
        p.put("theta_dist", "lognormal");
        p.put("mu_theta", cfg.getMuUrgencia());
        p.put("sd_theta", cfg.getSigmaUrgencia());
        p.put("a_lam", cfg.getALiquidez());
        p.put("b_lam", cfg.getBLiquidez());
        p.put("lam_max", cfg.getLiquidezMaxima());
        p.put("phi0", cfg.getPhi0());
        p.put("phi1", cfg.getPhi1());
        p.put("phi2", cfg.getPhi2());
        p.put("emb_max", cfg.getTetoEmbutido());
        p.put("sorteio_sobra", cfg.isSorteioDaSobra());
        p.put("sorteio_excluidos", cfg.isSorteioDeExcluidasSeparado() ? "separado" : "comum");
        p.put("vagas_excluidos", cfg.getVagasDeExcluidas());
        p.put("teto_restituicao", cfg.getTetoDeRestituicao());
        p.put("rend_fundo", cfg.getRendimentoDoFundo());
        return p;
    }

    /**
     * Nome do mecanismo → regra. M0, M1 (com β) e M2 são os do docking.py; M3 e M4 são
     * extensões deste lado (o Python não os aceita no docking-1).
     */
    public static RegraContemplacao regraDe(String nome, double beta) {
        if (nome.equals("M1")) {
            return CatalogoDeRegras.m1(beta);
        }
        return CatalogoDeRegras.porNome(nome);
    }

    // ------------------------------------------------------------------ leitura dos valores

    private static double numero(Map<String, Object> p, String chave, double padrao) {
        Object v = p.get(chave);
        return v == null ? padrao : ((Number) v).doubleValue();
    }

    private static int inteiro(Map<String, Object> p, String chave, int padrao) {
        Object v = p.get(chave);
        return v == null ? padrao : ((Number) v).intValue();
    }

    private static boolean booleano(Map<String, Object> p, String chave, boolean padrao) {
        Object v = p.get(chave);
        return v == null ? padrao : (Boolean) v;
    }

    private static String texto(Map<String, Object> p, String chave, String padrao) {
        Object v = p.get(chave);
        return v == null ? padrao : v.toString();
    }

    private static double[] vetor(Object lista) {
        List<?> l = (List<?>) lista;
        double[] v = new double[l.size()];
        for (int i = 0; i < l.size(); i++) {
            v[i] = ((Number) l.get(i)).doubleValue();
        }
        return v;
    }

    private static List<Double> lista(double[] v) {
        List<Double> l = new ArrayList<>();
        for (double x : v) {
            l.add(x);
        }
        return l;
    }
}
