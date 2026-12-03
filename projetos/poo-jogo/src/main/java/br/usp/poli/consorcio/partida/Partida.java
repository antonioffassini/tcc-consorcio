package br.usp.poli.consorcio.partida;

import br.usp.poli.consorcio.dominio.aleatorio.GeradorAleatorio;
import br.usp.poli.consorcio.dominio.assembleia.RegraContemplacao;
import br.usp.poli.consorcio.dominio.cobranca.ExclusaoProtegendoCota;
import br.usp.poli.consorcio.dominio.cobranca.PoliticaExclusao;
import br.usp.poli.consorcio.dominio.comportamento.DecisaoJogador;
import br.usp.poli.consorcio.dominio.evento.Canal;
import br.usp.poli.consorcio.dominio.grupo.ConfiguracaoGrupo;
import br.usp.poli.consorcio.dominio.grupo.Cota;
import br.usp.poli.consorcio.dominio.grupo.Grupo;
import br.usp.poli.consorcio.dominio.grupo.OfertaApurada;
import br.usp.poli.consorcio.dominio.grupo.ResultadoAssembleia;
import br.usp.poli.consorcio.dominio.valor.Lance;
import br.usp.poli.consorcio.dominio.valor.NumeroCota;
import br.usp.poli.consorcio.dominio.valor.Valor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Entidade e raiz do contexto Partida: um jogador, num cenário, dentro de um grupo de
 * consórcio simulado.
 *
 * <p>A partida fala a língua do jogo — caixa em reais, aluguel, urgência, rodada, placar — e
 * usa o núcleo como cliente: pede assembleias ao {@link Grupo} e lê o resultado. A cota do
 * jogador é a de número 1; as outras são consorciados simulados com o comportamento calibrado
 * no TCC.</p>
 *
 * <p>Regras do jogo (não da lei):</p>
 * <ul>
 *   <li>a parcela é paga com a renda e não aparece no caixa; o caixa recebe o que sobra no mês;</li>
 *   <li>em cada assembleia sem contemplação pode sair uma carta de imprevisto, que mexe no caixa
 *       ou no aluguel (o caixa nunca fica negativo);</li>
 *   <li>o lance livre sai do caixa só se vencer; o embutido sai da carta;</li>
 *   <li>a cota do jogador não sofre inadimplência por sorteio de risco;</li>
 *   <li>a partida termina quando o jogador é contemplado.</li>
 * </ul>
 */
public class Partida {

    public static final NumeroCota COTA_DO_JOGADOR = new NumeroCota(1);

    private final String id;
    private final Cenario cenario;
    private final long semente;
    private final Grupo grupo;
    private final DecisaoJogador decisao;
    private final GeradorAleatorio rng;
    private final GeradorAleatorio rngDosImprevistos;
    private final BaralhoDeImprevistos baralho;
    private final List<RodadaJogada> rodadas = new ArrayList<>();

    private double caixa;
    private double aluguelMensal;
    private double aluguelPago = 0;
    private double saldoDosImprevistos = 0;
    private int imprevistosRuins = 0;
    private double margemDoLanceVencedor = Double.NaN;
    private double lancesPagos = 0;
    private double creditoRecebido = 0;
    private EstadoPartida estado = EstadoPartida.EM_ANDAMENTO;

    private Partida(String id, Cenario cenario, long semente, Grupo grupo, DecisaoJogador decisao,
                    GeradorAleatorio rng, GeradorAleatorio rngDosImprevistos, BaralhoDeImprevistos baralho) {
        this.id = id;
        this.cenario = cenario;
        this.semente = semente;
        this.grupo = grupo;
        this.decisao = decisao;
        this.rng = rng;
        this.rngDosImprevistos = rngDosImprevistos;
        this.baralho = baralho;
        this.caixa = cenario.getCaixaInicial();
        this.aluguelMensal = cenario.getAluguelMensal();
    }

    /**
     * Monta o grupo do jogo: as cotas simuladas seguem a política calibrada; a cota 1 é do jogador.
     *
     * @param rng gerador do grupo (sorteios, perfis, inadimplência)
     * @param rngDosImprevistos gerador separado para as cartas, para que elas não alterem a
     *        sequência do grupo: com a mesma semente, o grupo é o mesmo com ou sem cartas
     */
    public static Partida comecar(String id, Cenario cenario, ConfiguracaoGrupo configuracao, RegraContemplacao regra,
                                  GeradorAleatorio rng, GeradorAleatorio rngDosImprevistos,
                                  BaralhoDeImprevistos baralho, long semente) {
        PoliticaExclusao exclusao = new ExclusaoProtegendoCota(configuracao.criarPoliticaDeExclusao(), COTA_DO_JOGADOR);
        Grupo grupo = Grupo.constituir("JOGO-" + id, configuracao, regra, exclusao, rng);
        DecisaoJogador decisao = new DecisaoJogador(COTA_DO_JOGADOR, configuracao.criarPoliticaDeLanceDosBots());
        return new Partida(id, cenario, semente, grupo, decisao, rng, rngDosImprevistos, baralho);
    }

    /**
     * Joga uma assembleia.
     *
     * @param livre lance com dinheiro próprio, em fração do crédito (0,10 = 10%)
     * @param embutido lance embutido, em fração do crédito
     */
    public RodadaJogada jogar(double livre, double embutido) {
        if (estado != EstadoPartida.EM_ANDAMENTO) {
            throw new JogadaInvalida("A partida já terminou.");
        }
        if (livre < 0 || embutido < 0) {
            throw new JogadaInvalida("Lance não pode ser negativo.");
        }
        double livreEmReais = livre * cenario.getValorDaCarta();
        if (livreEmReais > caixa + 0.005) {
            throw new JogadaInvalida(String.format(
                    "Seu caixa é de R$ %,.2f: não dá para oferecer R$ %,.2f de lance livre.", caixa, livreEmReais));
        }
        double teto = grupo.getConfiguracao().getTetoEmbutido();
        if (embutido > teto + Valor.EPS) {
            throw new JogadaInvalida(String.format("O contrato limita o lance embutido a %.0f%% da carta.", teto * 100));
        }

        Cota minha = getCotaDoJogador();
        Valor devedorAntes = minha.getDevedor();
        Lance ofertado = Lance.de(livre, embutido);

        decisao.definirLance(ofertado);
        ResultadoAssembleia resultado = grupo.realizarAssembleia(decisao, rng);
        decisao.definirLance(Lance.NENHUM);

        boolean contemplado = minha.foiContemplada() && minha.getAssembleiaDeContemplacao() == resultado.getAssembleia();
        Imprevisto imprevisto = null;
        if (contemplado) {
            Lance usado = minha.getLanceVencedor(); // Lance.NENHUM se foi por sorteio
            double pago = usado.getLivre().emReais(cenario.getValorDaCarta());
            caixa -= pago;
            lancesPagos += pago;
            creditoRecebido = (1.0 - usado.getEmbutido().emFracao()) * cenario.getValorDaCarta();
            if (minha.getCanalDeContemplacao() == Canal.LANCE) {
                margemDoLanceVencedor = ofertado.total() - resultado.getMaiorLancePerdedor().emFracao();
            }
            estado = EstadoPartida.CONTEMPLADO;
        } else {
            aluguelPago += aluguelMensal;
            caixa += cenario.getSobraMensal();
            imprevisto = baralho.talvezSortear(rngDosImprevistos);
            if (imprevisto != null) {
                aplicar(imprevisto);
            }
            if (grupo.fezTodasAsAssembleias()) {
                grupo.encerrar();
                estado = EstadoPartida.GRUPO_ENCERRADO;
            }
        }

        List<String> dicas = Professor.comentar(this, resultado, devedorAntes, ofertado, contemplado);
        RodadaJogada rodada = new RodadaJogada(resultado, ofertado, contemplado, caixa, dicas, imprevisto);
        rodadas.add(rodada);
        return rodada;
    }

    /** Aplica a carta: mexe no caixa (sem deixá-lo negativo) e, se for o caso, no aluguel. */
    private void aplicar(Imprevisto imprevisto) {
        double antes = caixa;
        caixa = Math.max(0, caixa + imprevisto.efeitoNoCaixa(cenario.getSobraMensal()));
        saldoDosImprevistos += caixa - antes;
        aluguelMensal = aluguelMensal * (1 + imprevisto.getReajusteDoAluguel());
        if (imprevisto.getTipo() == TipoDeImprevisto.RUIM) {
            imprevistosRuins++;
        }
    }

    /** Joga sem lance: espera o sorteio. */
    public RodadaJogada esperar() {
        return jogar(0, 0);
    }

    /** Modo regulador: troca a regra de contemplação a partir da próxima assembleia. */
    public void trocarRegra(RegraContemplacao novaRegra) {
        if (estado != EstadoPartida.EM_ANDAMENTO) {
            throw new JogadaInvalida("A partida já terminou.");
        }
        grupo.trocarRegra(novaRegra);
    }

    /** Placar, só depois que a partida termina. */
    public Placar placar() {
        if (estado == EstadoPartida.EM_ANDAMENTO) {
            throw new JogadaInvalida("O placar sai quando a partida termina.");
        }
        Cota minha = getCotaDoJogador();
        boolean contemplado = estado == EstadoPartida.CONTEMPLADO;
        int assembleiaDoBem = contemplado ? minha.getAssembleiaDeContemplacao() : grupo.getPrazo();
        double embutido = contemplado ? minha.getLanceVencedor().getEmbutido().emFracao() : 0;
        Placar placar = Placar.calcular(cenario, contemplado, assembleiaDoBem, embutido, caixa, aluguelPago,
                lancesPagos, creditoRecebido);
        return placar.comMedalhas(medalhas(contemplado, placar.isDentroDoPrazo(), embutido));
    }

    /** As conquistas da partida (só depois que ela termina). */
    private List<Medalha> medalhas(boolean contemplado, boolean noPrazo, double embutido) {
        List<Medalha> lista = new ArrayList<>();
        if (!contemplado) {
            return lista;
        }
        Canal canal = getCotaDoJogador().getCanalDeContemplacao();
        if (canal == Canal.SORTEIO) {
            lista.add(Medalha.PACIENTE);
        }
        if (canal == Canal.LANCE && margemDoLanceVencedor < 0.01) {
            lista.add(Medalha.CIRURGICO);
        }
        if (noPrazo) {
            lista.add(Medalha.NO_PRAZO);
        }
        if (embutido <= Valor.EPS) {
            lista.add(Medalha.CARTA_CHEIA);
        }
        if (imprevistosRuins >= 3) {
            lista.add(Medalha.RESILIENTE);
        }
        if (caixa >= cenario.getCaixaInicial()) {
            lista.add(Medalha.POUPADOR);
        }
        return lista;
    }

    /** Termômetro do lance: compara com os menores lances vencedores das últimas assembleias. */
    public ReguaDeLances reguaDeLances() {
        List<Double> cortes = new ArrayList<>();
        for (int i = rodadas.size() - 1; i >= 0 && cortes.size() < ReguaDeLances.JANELA; i--) {
            double corte = rodadas.get(i).getResultado().getMenorLanceVencedor().emFracao();
            if (corte > 0) {
                cortes.add(0, corte);
            }
        }
        return ReguaDeLances.dos(cortes);
    }

    /** Posição do lance do jogador no ranking da última assembleia (1 = maior); 0 se ele não ofertou. */
    public int posicaoNoUltimoRanking() {
        if (rodadas.isEmpty()) {
            return 0;
        }
        List<OfertaApurada> ofertas = rodadas.get(rodadas.size() - 1).getResultado().getOfertas();
        for (int i = 0; i < ofertas.size(); i++) {
            if (ofertas.get(i).getCota().equals(COTA_DO_JOGADOR) && ofertas.get(i).total() > 0) {
                return i + 1;
            }
        }
        return 0;
    }

    // ------------------------------------------------------------------ consultas para a tela

    public Cota getCotaDoJogador() {
        return grupo.getCota(COTA_DO_JOGADOR);
    }

    /** Maior lance livre que o caixa permite, em fração do crédito, limitado ao saldo devedor. */
    public double lanceLivreMaximo() {
        double peloCaixa = caixa / cenario.getValorDaCarta();
        return Math.max(0, Math.min(peloCaixa, getCotaDoJogador().getDevedor().emFracao()));
    }

    /** Menor lance vencedor da última assembleia em que alguém venceu por lance; zero se nunca houve. */
    public double ultimoLanceVencedor() {
        for (int i = rodadas.size() - 1; i >= 0; i--) {
            double v = rodadas.get(i).getResultado().getMenorLanceVencedor().emFracao();
            if (v > 0) {
                return v;
            }
        }
        return 0;
    }

    public boolean foiContempladoPorLance() {
        return estado == EstadoPartida.CONTEMPLADO && getCotaDoJogador().getCanalDeContemplacao() == Canal.LANCE;
    }

    public String getId() {
        return id;
    }

    public Cenario getCenario() {
        return cenario;
    }

    public long getSemente() {
        return semente;
    }

    public Grupo getGrupo() {
        return grupo;
    }

    public double getCaixa() {
        return caixa;
    }

    public double getAluguelPago() {
        return aluguelPago;
    }

    /** Aluguel atual (muda se sair a carta de reajuste). */
    public double getAluguelMensal() {
        return aluguelMensal;
    }

    /** Soma do que as cartas de imprevisto tiraram ou puseram no caixa. */
    public double getSaldoDosImprevistos() {
        return saldoDosImprevistos;
    }

    public int getImprevistosRuins() {
        return imprevistosRuins;
    }

    public double getLancesPagos() {
        return lancesPagos;
    }

    public double getCreditoRecebido() {
        return creditoRecebido;
    }

    public EstadoPartida getEstado() {
        return estado;
    }

    public boolean terminou() {
        return estado != EstadoPartida.EM_ANDAMENTO;
    }

    public List<RodadaJogada> getRodadas() {
        return Collections.unmodifiableList(rodadas);
    }
}
