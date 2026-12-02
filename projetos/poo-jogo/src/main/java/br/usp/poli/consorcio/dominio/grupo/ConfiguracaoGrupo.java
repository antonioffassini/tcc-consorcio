package br.usp.poli.consorcio.dominio.grupo;

import br.usp.poli.consorcio.dominio.cobranca.PoliticaExclusao;
import br.usp.poli.consorcio.dominio.cobranca.RiscoConstante;
import br.usp.poli.consorcio.dominio.cobranca.RiscoPorIdade;
import br.usp.poli.consorcio.dominio.comportamento.PoliticaLance;
import br.usp.poli.consorcio.dominio.comportamento.PoliticaParametrica;

/**
 * Os parâmetros de um grupo: o que o contrato fixa (N, T, vagas de sorteio, embutido, destino
 * da sobra) e o que o modelo do TCC supõe sobre os consorciados (urgência, liquidez,
 * política de lance, risco de inadimplência).
 *
 * <p>Imutável: depois de construída, não muda. Monte com {@link ConstrutorDeConfiguracao}.
 * O construtor valida tudo; uma configuração inválida não chega a existir.</p>
 */
public final class ConfiguracaoGrupo {

    private final int cotas;
    private final int prazo;
    private final double vagasSorteio;
    private final double riscoMensal;
    private final double[] cortesDeIdade;
    private final double[] riscosPorIdade;
    private final double recolocacao;
    private final int atrasoParaExclusao;
    private final double muUrgencia;
    private final double sigmaUrgencia;
    private final double aLiquidez;
    private final double bLiquidez;
    private final double liquidezMaxima;
    private final double phi0;
    private final double phi1;
    private final double phi2;
    private final double tetoEmbutido;
    private final boolean sorteioDaSobra;
    private final boolean sorteioDeExcluidasSeparado;
    private final int vagasDeExcluidas;
    private final double tetoDeRestituicao;
    private final double rendimentoDoFundo;

    ConfiguracaoGrupo(ConstrutorDeConfiguracao c) {
        exigir(c.cotas > 0, "o grupo precisa de pelo menos uma cota");
        exigir(c.prazo >= 2, "o prazo precisa ter pelo menos duas assembleias");
        exigir(c.vagasSorteio >= 0, "vagas de sorteio não podem ser negativas");
        exigir(c.riscoMensal >= 0 && c.riscoMensal <= 1, "risco mensal entre 0 e 1");
        exigir(c.recolocacao >= 0 && c.recolocacao <= 1, "recolocação entre 0 e 1");
        exigir(c.atrasoParaExclusao >= 0, "atraso não pode ser negativo");
        exigir(c.sigmaUrgencia >= 0, "desvio da urgência não pode ser negativo");
        exigir(c.aLiquidez > 0 && c.bLiquidez > 0, "parâmetros da Beta precisam ser positivos");
        exigir(c.liquidezMaxima >= 0, "liquidez máxima não pode ser negativa");
        exigir(c.tetoEmbutido >= 0 && c.tetoEmbutido <= 1, "teto do embutido entre 0 e 1");
        exigir(c.vagasDeExcluidas >= 0, "vagas de excluídas não podem ser negativas");
        if (c.riscosPorIdade != null) {
            for (double h : c.riscosPorIdade) {
                exigir(h >= 0 && h <= 1, "riscos por idade entre 0 e 1");
            }
        }
        this.cotas = c.cotas;
        this.prazo = c.prazo;
        this.vagasSorteio = c.vagasSorteio;
        this.riscoMensal = c.riscoMensal;
        this.cortesDeIdade = c.cortesDeIdade == null ? null : c.cortesDeIdade.clone();
        this.riscosPorIdade = c.riscosPorIdade == null ? null : c.riscosPorIdade.clone();
        this.recolocacao = c.recolocacao;
        this.atrasoParaExclusao = c.atrasoParaExclusao;
        this.muUrgencia = c.muUrgencia;
        this.sigmaUrgencia = c.sigmaUrgencia;
        this.aLiquidez = c.aLiquidez;
        this.bLiquidez = c.bLiquidez;
        this.liquidezMaxima = c.liquidezMaxima;
        this.phi0 = c.phi0;
        this.phi1 = c.phi1;
        this.phi2 = c.phi2;
        this.tetoEmbutido = c.tetoEmbutido;
        this.sorteioDaSobra = c.sorteioDaSobra;
        this.sorteioDeExcluidasSeparado = c.sorteioDeExcluidasSeparado;
        this.vagasDeExcluidas = c.vagasDeExcluidas;
        this.tetoDeRestituicao = c.tetoDeRestituicao;
        this.rendimentoDoFundo = c.rendimentoDoFundo;
    }

    private static void exigir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new IllegalArgumentException("Configuração inválida: " + mensagem);
        }
    }

    // ------------------------------------------------------------------ fábricas

    /** A política de inadimplência que esta configuração descreve (padrão Factory). */
    public PoliticaExclusao criarPoliticaDeExclusao() {
        if (riscosPorIdade != null) {
            return new RiscoPorIdade(cortesDeIdade, riscosPorIdade);
        }
        return new RiscoConstante(riscoMensal);
    }

    /** A política de lance dos consorciados simulados (padrão Factory). */
    public PoliticaLance criarPoliticaDeLanceDosBots() {
        return new PoliticaParametrica(phi0, phi1, phi2, tetoEmbutido);
    }

    // ------------------------------------------------------------------ consultas

    public int getCotas() {
        return cotas;
    }

    public int getPrazo() {
        return prazo;
    }

    public double getVagasSorteio() {
        return vagasSorteio;
    }

    public double getRiscoMensal() {
        return riscoMensal;
    }

    public boolean temRiscoPorIdade() {
        return riscosPorIdade != null;
    }

    public double[] getCortesDeIdade() {
        return cortesDeIdade == null ? null : cortesDeIdade.clone();
    }

    public double[] getRiscosPorIdade() {
        return riscosPorIdade == null ? null : riscosPorIdade.clone();
    }

    public double getRecolocacao() {
        return recolocacao;
    }

    public int getAtrasoParaExclusao() {
        return atrasoParaExclusao;
    }

    public double getMuUrgencia() {
        return muUrgencia;
    }

    public double getSigmaUrgencia() {
        return sigmaUrgencia;
    }

    public double getALiquidez() {
        return aLiquidez;
    }

    public double getBLiquidez() {
        return bLiquidez;
    }

    public double getLiquidezMaxima() {
        return liquidezMaxima;
    }

    public double getPhi0() {
        return phi0;
    }

    public double getPhi1() {
        return phi1;
    }

    public double getPhi2() {
        return phi2;
    }

    public double getTetoEmbutido() {
        return tetoEmbutido;
    }

    public boolean isSorteioDaSobra() {
        return sorteioDaSobra;
    }

    public boolean isSorteioDeExcluidasSeparado() {
        return sorteioDeExcluidasSeparado;
    }

    public int getVagasDeExcluidas() {
        return vagasDeExcluidas;
    }

    public double getTetoDeRestituicao() {
        return tetoDeRestituicao;
    }

    public double getRendimentoDoFundo() {
        return rendimentoDoFundo;
    }
}
