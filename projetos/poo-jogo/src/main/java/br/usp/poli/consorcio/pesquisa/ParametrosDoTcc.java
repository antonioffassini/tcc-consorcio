package br.usp.poli.consorcio.pesquisa;

import br.usp.poli.consorcio.dominio.grupo.ConfiguracaoGrupo;
import br.usp.poli.consorcio.dominio.grupo.ConstrutorDeConfiguracao;

/**
 * Os parâmetros do modelo calibrado do TCC, copiados dos arquivos de resultado do
 * repositório (a única fonte de número do TCC):
 *
 * <ul>
 *   <li>{@code results/parametros_modelo.csv} — φ0, φ1, teto de restituição (calibrados por
 *       SMM), μθ, σθ, Beta(a, b), λ_max, φ2, embutido, ρ, atraso, vagas;</li>
 *   <li>{@code results/parametros_fixos.csv} — risco de inadimplência por faixa de idade
 *       (h_faixa0 a h_faixa5) e cortes de {@code CORTES_IDADE} em {@code src/sim/painel.py}.</li>
 * </ul>
 *
 * <p>O destino da sobra varia por administradora no TCC (η0 = 0,75 nas que não têm
 * regulamento lido). O jogo fixa um valor para o grupo inteiro; o padrão é sortear a sobra,
 * como em três dos quatro regulamentos lidos.</p>
 *
 * <p>Se a calibração do TCC mudar, é aqui que se atualiza.</p>
 */
public final class ParametrosDoTcc {

    public static final double PHI0 = -0.050754;
    public static final double PHI1 = 0.573253;
    public static final double PHI2 = -0.1;
    public static final double MU_URGENCIA = -1.6094379124341003; // log(0,2): mediana de θ = 0,2
    public static final double SIGMA_URGENCIA = 0.5;
    public static final double A_LIQUIDEZ = 2.0;
    public static final double B_LIQUIDEZ = 5.0;
    public static final double LIQUIDEZ_MAXIMA = 0.6;
    public static final double TETO_EMBUTIDO = 0.3;
    public static final double RECOLOCACAO = 1.0;
    public static final int ATRASO_PARA_EXCLUSAO = 3;
    public static final double VAGAS_SORTEIO = 1.0;
    public static final int VAGAS_EXCLUIDAS = 1;
    public static final double TETO_RESTITUICAO = 0.15843;
    public static final double[] CORTES_DE_IDADE = {0.1, 0.2, 1.0 / 3.0, 0.5, 2.0 / 3.0, 10.0};
    public static final double[] RISCOS_POR_IDADE = {0.03797, 0.02408, 0.01542, 0.00769, 0.0037, 0.00137};

    private ParametrosDoTcc() {
    }

    /** Configuração calibrada para um grupo de N cotas e T assembleias. */
    public static ConfiguracaoGrupo configuracao(int cotas, int prazo, boolean sorteioDaSobra) {
        return new ConstrutorDeConfiguracao()
                .cotas(cotas)
                .prazo(prazo)
                .vagasSorteio(VAGAS_SORTEIO)
                .riscoPorIdade(CORTES_DE_IDADE, RISCOS_POR_IDADE)
                .recolocacao(RECOLOCACAO)
                .atrasoParaExclusao(ATRASO_PARA_EXCLUSAO)
                .urgencia(MU_URGENCIA, SIGMA_URGENCIA)
                .liquidez(A_LIQUIDEZ, B_LIQUIDEZ, LIQUIDEZ_MAXIMA)
                .politicaDeLance(PHI0, PHI1, PHI2)
                .tetoEmbutido(TETO_EMBUTIDO)
                .sorteioDeExcluidasSeparado(VAGAS_EXCLUIDAS, TETO_RESTITUICAO)
                .sorteioDaSobra(sorteioDaSobra)
                .construir();
    }

    public static ConfiguracaoGrupo configuracao(int cotas, int prazo) {
        return configuracao(cotas, prazo, true);
    }
}
