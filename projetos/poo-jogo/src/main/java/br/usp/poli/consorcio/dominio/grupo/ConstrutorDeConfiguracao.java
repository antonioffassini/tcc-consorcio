package br.usp.poli.consorcio.dominio.grupo;

/**
 * Monta uma {@link ConfiguracaoGrupo} passo a passo (padrão Builder).
 *
 * <p>São mais de vinte parâmetros, quase todos com um valor padrão. Um construtor com vinte
 * argumentos seria ilegível; com o Builder, quem monta escreve só o que muda:</p>
 *
 * <pre>
 *   ConfiguracaoGrupo cfg = new ConstrutorDeConfiguracao()
 *           .cotas(240).prazo(120)
 *           .riscoMensal(0.005)
 *           .construir();
 * </pre>
 *
 * Os padrões são os de {@code Parametros} em {@code src/sim/grupo.py} (o protótipo de 26/10),
 * para que o docking com o TCC use os mesmos valores quando o JSON não disser nada.
 */
public class ConstrutorDeConfiguracao {

    int cotas = 600;
    int prazo = 200;
    double vagasSorteio = 1.0;
    double riscoMensal = 0.0;
    double[] cortesDeIdade = null;
    double[] riscosPorIdade = null;
    double recolocacao = 0.0;
    int atrasoParaExclusao = 0;
    double muUrgencia = 0.0;
    double sigmaUrgencia = 0.5;
    double aLiquidez = 2.0;
    double bLiquidez = 5.0;
    double liquidezMaxima = 0.6;
    double phi0 = 0.10;
    double phi1 = 0.10;
    double phi2 = -0.10;
    double tetoEmbutido = 0.0;
    boolean sorteioDaSobra = false;
    boolean sorteioDeExcluidasSeparado = false;
    int vagasDeExcluidas = 1;
    double tetoDeRestituicao = 0.0;
    double rendimentoDoFundo = 0.0;

    /** N: número de cotas na formação do grupo. */
    public ConstrutorDeConfiguracao cotas(int n) {
        this.cotas = n;
        return this;
    }

    /** T: prazo, em assembleias (meses). */
    public ConstrutorDeConfiguracao prazo(int t) {
        this.prazo = t;
        return this;
    }

    /** κ: sorteios de ativas previstos por assembleia; parte fracionária vira sorteio extra com essa probabilidade. */
    public ConstrutorDeConfiguracao vagasSorteio(double kappa) {
        this.vagasSorteio = kappa;
        return this;
    }

    /** h: risco mensal constante de uma cota não contemplada deixar de pagar. */
    public ConstrutorDeConfiguracao riscoMensal(double h) {
        this.riscoMensal = h;
        this.cortesDeIdade = null;
        this.riscosPorIdade = null;
        return this;
    }

    /** Risco por faixa de idade do grupo (assembleia/prazo); substitui o risco constante. */
    public ConstrutorDeConfiguracao riscoPorIdade(double[] cortes, double[] riscos) {
        this.cortesDeIdade = cortes.clone();
        this.riscosPorIdade = riscos.clone();
        return this;
    }

    /** ρ: probabilidade de a vaga de uma excluída ser ocupada por um novo consorciado. */
    public ConstrutorDeConfiguracao recolocacao(double rho) {
        this.recolocacao = rho;
        return this;
    }

    /** Vencimentos sem pagamento até a exclusão (0 = exclusão imediata). */
    public ConstrutorDeConfiguracao atrasoParaExclusao(int vencimentos) {
        this.atrasoParaExclusao = vencimentos;
        return this;
    }

    /** Urgência θ ~ lognormal(μ, σ). */
    public ConstrutorDeConfiguracao urgencia(double mu, double sigma) {
        this.muUrgencia = mu;
        this.sigmaUrgencia = sigma;
        return this;
    }

    /** Liquidez λ ~ Beta(a, b) × λ_max. */
    public ConstrutorDeConfiguracao liquidez(double a, double b, double maxima) {
        this.aLiquidez = a;
        this.bLiquidez = b;
        this.liquidezMaxima = maxima;
        return this;
    }

    /** Parâmetros da política de lance dos consorciados simulados. */
    public ConstrutorDeConfiguracao politicaDeLance(double phi0, double phi1, double phi2) {
        this.phi0 = phi0;
        this.phi1 = phi1;
        this.phi2 = phi2;
        return this;
    }

    /** Teto do lance embutido, em fração do crédito (Res. BCB 285, art. 13). */
    public ConstrutorDeConfiguracao tetoEmbutido(double teto) {
        this.tetoEmbutido = teto;
        return this;
    }

    /** Cláusula do contrato: sortear novas vagas se, depois do lance, sobrar dinheiro para uma carta. */
    public ConstrutorDeConfiguracao sorteioDaSobra(boolean sim) {
        this.sorteioDaSobra = sim;
        return this;
    }

    /**
     * Sorteio de excluídas separado e posterior ao das ativas, com {@code vagas} restituições
     * garantidas (havendo saldo) e outras enquanto o total restituído na assembleia ficar
     * abaixo de {@code teto}. Se não for chamado, ativas e excluídas concorrem no mesmo sorteio.
     */
    public ConstrutorDeConfiguracao sorteioDeExcluidasSeparado(int vagas, double teto) {
        this.sorteioDeExcluidasSeparado = true;
        this.vagasDeExcluidas = vagas;
        this.tetoDeRestituicao = teto;
        return this;
    }

    /** Volta ao sorteio comum de ativas e excluídas. */
    public ConstrutorDeConfiguracao sorteioDeExcluidasComum() {
        this.sorteioDeExcluidasSeparado = false;
        return this;
    }

    /** Rendimento real mensal do saldo do fundo (base 0). */
    public ConstrutorDeConfiguracao rendimentoDoFundo(double taxa) {
        this.rendimentoDoFundo = taxa;
        return this;
    }

    public ConfiguracaoGrupo construir() {
        return new ConfiguracaoGrupo(this);
    }
}
