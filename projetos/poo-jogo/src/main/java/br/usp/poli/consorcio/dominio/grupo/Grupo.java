package br.usp.poli.consorcio.dominio.grupo;

import br.usp.poli.consorcio.dominio.aleatorio.Distribuicoes;
import br.usp.poli.consorcio.dominio.aleatorio.GeradorAleatorio;
import br.usp.poli.consorcio.dominio.assembleia.OfertaDeLance;
import br.usp.poli.consorcio.dominio.assembleia.RegraContemplacao;
import br.usp.poli.consorcio.dominio.assembleia.SorteioUniforme;
import br.usp.poli.consorcio.dominio.assembleia.Vencedor;
import br.usp.poli.consorcio.dominio.cobranca.PoliticaExclusao;
import br.usp.poli.consorcio.dominio.comportamento.PoliticaLance;
import br.usp.poli.consorcio.dominio.evento.AssembleiaRealizada;
import br.usp.poli.consorcio.dominio.evento.Canal;
import br.usp.poli.consorcio.dominio.evento.CotaContemplada;
import br.usp.poli.consorcio.dominio.evento.CotaExcluida;
import br.usp.poli.consorcio.dominio.evento.CotaInadimplente;
import br.usp.poli.consorcio.dominio.evento.CotaRestituida;
import br.usp.poli.consorcio.dominio.evento.EventoDominio;
import br.usp.poli.consorcio.dominio.evento.Finalidade;
import br.usp.poli.consorcio.dominio.evento.GrupoEncerrado;
import br.usp.poli.consorcio.dominio.evento.VagaRecolocada;
import br.usp.poli.consorcio.dominio.valor.Lance;
import br.usp.poli.consorcio.dominio.valor.NumeroCota;
import br.usp.poli.consorcio.dominio.valor.Perfil;
import br.usp.poli.consorcio.dominio.valor.Valor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Raiz do agregado: o grupo de consórcio (Lei 11.795, art. 3º).
 *
 * <p><b>Por que um agregado só.</b> A contemplação depende de haver dinheiro no fundo
 * (art. 23) e muda, ao mesmo tempo, a situação da cota e o saldo do fundo. Para essas duas
 * coisas mudarem juntas, sob as mesmas invariantes, cotas e fundo ficam dentro da mesma
 * fronteira de consistência, e toda mudança passa por aqui. Quem está fora não segura
 * referência para o {@code Fundo} nem chama {@code cota.contemplar...}: pede uma
 * assembleia ao grupo.</p>
 *
 * <p><b>A assembleia</b> é um porte de {@code simula()} em {@code src/sim/grupo.py}, na
 * mesma ordem:</p>
 * <ol>
 *   <li>arrecadação das parcelas;</li>
 *   <li>sorteio (vem antes do lance: invariante I4, Res. BCB 285, art. 12, I);</li>
 *   <li>lance com o saldo que sobrou;</li>
 *   <li>sorteio da sobra, se a regra ou o contrato mandarem;</li>
 *   <li>inadimplência, exclusão e recolocação de vagas;</li>
 *   <li>rendimento do fundo (opcional).</li>
 * </ol>
 *
 * <p><b>Ajuste à invariante I3 do rascunho de 15/11.</b> Com recolocação, a vaga de uma
 * excluída passa a um novo consorciado, que recebe um número de cota novo; a excluída
 * continua na lista porque ainda concorre à restituição. O que fica fixo é o número de vagas
 * com vínculo (não contempladas, inadimplentes e contempladas): nunca passa de N.</p>
 */
public class Grupo {

    /** De onde vem a cota sorteada: as três "urnas" do motor Python. */
    private enum Urna { ATIVAS_E_EXCLUIDAS, SO_ATIVAS, SO_EXCLUIDAS }

    private final String codigo;
    private final ConfiguracaoGrupo configuracao;
    private final PoliticaExclusao politicaExclusao;
    private final List<Cota> cotas = new ArrayList<>();
    private final Fundo fundo = new Fundo();
    private RegraContemplacao regra;
    private int assembleiasRealizadas = 0;
    private boolean encerrado = false;

    // contadores da assembleia em andamento (zerados no início de cada uma)
    private int sorteiosDoMes;
    private int lancesDoMes;
    private int restituicoesDoMes;
    private List<EventoDominio> eventosDoMes;
    private List<OfertaApurada> ofertasDoMes;
    private Valor saldoAntesDoLance;

    private Grupo(String codigo, ConfiguracaoGrupo configuracao, RegraContemplacao regra,
                  PoliticaExclusao politicaExclusao) {
        this.codigo = codigo;
        this.configuracao = configuracao;
        this.regra = regra;
        this.politicaExclusao = politicaExclusao;
    }

    // ================================================================== constituição

    /**
     * Constitui o grupo (Lei 11.795, art. 16): cria as N cotas, sorteia o perfil de cada
     * consorciado e deixa o fundo vazio. Primeiro sorteia todas as urgências, depois todas as
     * liquidezes, como o motor Python.
     */
    public static Grupo constituir(String codigo, ConfiguracaoGrupo configuracao, RegraContemplacao regra,
                                   PoliticaExclusao politicaExclusao, GeradorAleatorio rng) {
        Grupo grupo = new Grupo(codigo, configuracao, regra, politicaExclusao);
        Valor parcela = Valor.de(1.0 / configuracao.getPrazo());
        grupo.adicionarCotas(configuracao.getCotas(), 1, parcela, rng);
        return grupo;
    }

    /** Atalho: usa a política de exclusão descrita na própria configuração. */
    public static Grupo constituir(String codigo, ConfiguracaoGrupo configuracao, RegraContemplacao regra,
                                   GeradorAleatorio rng) {
        return constituir(codigo, configuracao, regra, configuracao.criarPoliticaDeExclusao(), rng);
    }

    private List<Cota> adicionarCotas(int quantidade, int assembleiaDeEntrada, Valor parcela, GeradorAleatorio rng) {
        double[] urgencias = new double[quantidade];
        for (int i = 0; i < quantidade; i++) {
            urgencias[i] = Distribuicoes.lognormal(rng, configuracao.getMuUrgencia(), configuracao.getSigmaUrgencia());
        }
        double[] liquidezes = new double[quantidade];
        for (int i = 0; i < quantidade; i++) {
            liquidezes[i] = Distribuicoes.beta(rng, configuracao.getALiquidez(), configuracao.getBLiquidez())
                    * configuracao.getLiquidezMaxima();
        }
        List<Cota> novas = new ArrayList<>();
        for (int i = 0; i < quantidade; i++) {
            NumeroCota numero = new NumeroCota(cotas.size() + 1);
            Cota cota = new Cota(numero, new Perfil(urgencias[i], liquidezes[i]), assembleiaDeEntrada, parcela);
            cotas.add(cota);
            novas.add(cota);
        }
        return novas;
    }

    // ================================================================== assembleia

    /**
     * Realiza a próxima assembleia.
     *
     * @param politica como cada cota oferta lance (consorciados simulados e, no jogo, o jogador)
     * @param rng gerador de números aleatórios
     */
    public ResultadoAssembleia realizarAssembleia(PoliticaLance politica, GeradorAleatorio rng) {
        if (encerrado || assembleiasRealizadas >= configuracao.getPrazo()) {
            throw new RegraDeNegocioViolada("O grupo " + codigo + " já realizou todas as assembleias");
        }
        int a = assembleiasRealizadas + 1;
        sorteiosDoMes = 0;
        lancesDoMes = 0;
        restituicoesDoMes = 0;
        eventosDoMes = new ArrayList<>();
        ofertasDoMes = new ArrayList<>();

        int ativas = arrecadar();
        boolean sorteioNaoRealizado = sortear(a, rng);
        saldoAntesDoLance = fundo.getSaldo();
        Valor menorLance = apurarLances(a, politica);
        sortearSobra(a, rng);
        cobrarEExcluir(a, rng);
        renderFundo();

        assembleiasRealizadas = a;
        eventosDoMes.add(new AssembleiaRealizada(a, sorteiosDoMes, lancesDoMes, restituicoesDoMes, fundo.getSaldo()));
        return new ResultadoAssembleia(a, sorteiosDoMes, lancesDoMes, restituicoesDoMes, ativas,
                fundo.getSaldo(), sorteioNaoRealizado, menorLance, eventosDoMes, ofertasDoMes, saldoAntesDoLance);
    }

    /** Passo 1. Cada cota que paga entrega a parcela ao fundo. Devolve o número de ativas (critério Bacen). */
    private int arrecadar() {
        int pagantes = 0;
        int emAtraso = 0;
        Valor arrecadado = Valor.ZERO;
        for (Cota cota : cotas) {
            if (cota.pagaNesteMes()) {
                pagantes++;
                arrecadado = arrecadado.mais(cota.pagarParcela());
            } else if (cota.getSituacao().emAtraso()) {
                emAtraso++;
            }
        }
        fundo.creditar(arrecadado);
        return pagantes + emAtraso;
    }

    /** Passo 2. Sorteios previstos e, se o contrato separa, sorteio das excluídas. Devolve se faltou dinheiro. */
    private boolean sortear(int a, GeradorAleatorio rng) {
        int vagas = (int) configuracao.getVagasSorteio();
        double resto = configuracao.getVagasSorteio() - vagas;
        if (resto > 1e-12 && rng.proximoDouble() < resto) {
            vagas++;
        }
        boolean separado = configuracao.isSorteioDeExcluidasSeparado();
        boolean faltouDinheiro = vagas > 0 && !fundo.cobre(Valor.CREDITO) && existeNaoContemplada();

        Urna urna = separado ? Urna.SO_ATIVAS : Urna.ATIVAS_E_EXCLUIDAS;
        for (int i = 0; i < vagas; i++) {
            if (!sortearUma(a, urna, Double.POSITIVE_INFINITY, rng)) {
                break; // como o motor: na primeira falha, acabam os sorteios do mês
            }
        }

        if (separado) {
            double restituido = 0;
            int feitas = 0;
            while (true) {
                double limite = feitas < configuracao.getVagasDeExcluidas()
                        ? Double.POSITIVE_INFINITY
                        : configuracao.getTetoDeRestituicao() - restituido;
                double antes = fundo.getSaldo().emFracao();
                if (!sortearUma(a, Urna.SO_EXCLUIDAS, limite, rng)) {
                    break;
                }
                restituido += antes - fundo.getSaldo().emFracao();
                feitas++;
            }
        }
        return faltouDinheiro;
    }

    /**
     * Uma extração. Devolve falso se não houve contemplação: urna vazia, fundo sem recursos
     * para o custo (Lei, art. 23) ou custo acima do limite.
     */
    private boolean sortearUma(int a, Urna urna, double limite, GeradorAleatorio rng) {
        List<Cota> elegiveis = elegiveis(urna);
        if (elegiveis.isEmpty()) {
            return false;
        }
        Cota sorteada;
        if (urna == Urna.SO_EXCLUIDAS) {
            sorteada = new SorteioUniforme().sortear(elegiveis, a, rng); // excluídas entre si: uniforme
        } else {
            sorteada = regra.getRegraSorteio().sortear(elegiveis, a, rng);
        }
        if (sorteada == null) {
            return false;
        }
        Valor custo = sorteada.getSituacao().custoDeContemplacao(sorteada);
        if (!fundo.cobre(custo) || custo.emFracao() > limite + Valor.EPS) {
            return false;
        }
        fundo.debitar(custo);
        if (sorteada.getSituacao().concorreComoAtiva()) {
            sorteada.contemplarPorSorteio(a);
            sorteiosDoMes++;
            eventosDoMes.add(new CotaContemplada(sorteada.getNumero(), a, Canal.SORTEIO, Finalidade.CREDITO,
                    Lance.NENHUM, custo));
        } else {
            sorteada.restituirPorSorteio(a);
            restituicoesDoMes++;
            eventosDoMes.add(new CotaContemplada(sorteada.getNumero(), a, Canal.SORTEIO, Finalidade.RESTITUICAO,
                    Lance.NENHUM, custo));
        }
        return true;
    }

    private List<Cota> elegiveis(Urna urna) {
        List<Cota> lista = new ArrayList<>();
        for (Cota cota : cotas) {
            SituacaoCota s = cota.getSituacao();
            boolean entra;
            if (urna == Urna.SO_ATIVAS) {
                entra = s.concorreComoAtiva();
            } else if (urna == Urna.SO_EXCLUIDAS) {
                entra = s.concorreComoExcluida();
            } else {
                entra = s.concorreAoSorteio();
            }
            if (entra) {
                lista.add(cota);
            }
        }
        return lista;
    }

    private boolean existeNaoContemplada() {
        for (Cota cota : cotas) {
            if (cota.getSituacao().concorreComoAtiva()) {
                return true;
            }
        }
        return false;
    }

    /** Passo 3. Coleta as ofertas, pede a apuração à regra e aplica o resultado no fundo e nas cotas. */
    private Valor apurarLances(int a, PoliticaLance politica) {
        List<OfertaDeLance> ofertas = new ArrayList<>();
        for (Cota cota : cotas) {
            if (cota.getSituacao().podeDarLance() && cota.getDevedor().positivo()) {
                ofertas.add(new OfertaDeLance(cota, politica.ofertar(cota, a, configuracao.getPrazo())));
            }
        }
        if (ofertas.isEmpty()) {
            return Valor.ZERO;
        }
        List<Vencedor> vencedores = regra.getRegraLance().apurar(fundo.getSaldo(), ofertas);
        double menor = Double.POSITIVE_INFINITY;
        for (Vencedor v : vencedores) {
            Lance usado = v.getUsado();
            Valor saida = Valor.CREDITO.menos(usado.getEmbutido());
            fundo.creditar(usado.getLivre());   // o lance livre entra no fundo...
            fundo.debitar(saida);               // ...e o crédito (menos o embutido) sai
            v.getCota().contemplarPorLance(a, usado);
            lancesDoMes++;
            menor = Math.min(menor, v.getOfertado().total());
            eventosDoMes.add(new CotaContemplada(v.getCota().getNumero(), a, Canal.LANCE, Finalidade.CREDITO, usado, saida));
        }
        registrarOfertas(ofertas, vencedores);
        return vencedores.isEmpty() ? Valor.ZERO : Valor.de(menor);
    }

    /** Guarda todas as ofertas, da maior para a menor, marcando as vencedoras (só leitura; não muda a apuração). */
    private void registrarOfertas(List<OfertaDeLance> ofertas, List<Vencedor> vencedores) {
        List<OfertaDeLance> ordenadas = new ArrayList<>(ofertas);
        ordenadas.sort((x, y) -> Double.compare(y.total(), x.total()));
        for (OfertaDeLance oferta : ordenadas) {
            boolean venceu = false;
            for (Vencedor v : vencedores) {
                if (v.getCota() == oferta.getCota()) {
                    venceu = true;
                }
            }
            ofertasDoMes.add(new OfertaApurada(oferta.getCota().getNumero(), oferta.getLance(), venceu));
        }
    }

    /** Passo 4. Se a regra ou o contrato mandarem, o que sobrou para cartas inteiras vai a sorteio. */
    private void sortearSobra(int a, GeradorAleatorio rng) {
        boolean sorteiaSobra = regra.isSorteioDaSobraObrigatorio() || configuracao.isSorteioDaSobra();
        if (!sorteiaSobra) {
            return;
        }
        Urna urna = configuracao.isSorteioDeExcluidasSeparado() ? Urna.SO_ATIVAS : Urna.ATIVAS_E_EXCLUIDAS;
        while (fundo.cobre(Valor.CREDITO) && sortearUma(a, urna, Double.POSITIVE_INFINITY, rng)) {
            // continua sorteando enquanto houver dinheiro para uma carta
        }
    }

    /** Passo 5. Inadimplência, exclusão e recolocação de vagas. */
    private void cobrarEExcluir(int a, GeradorAleatorio rng) {
        int prazo = configuracao.getPrazo();
        int atraso = configuracao.getAtrasoParaExclusao();
        int quantasAntes = cotas.size(); // cotas criadas agora por recolocação não entram neste mês

        if (atraso > 0) {
            List<Cota> vencidas = new ArrayList<>();
            for (int i = 0; i < quantasAntes; i++) {
                Cota cota = cotas.get(i);
                if (cota.getSituacao().emAtraso() && a - cota.getAssembleiaDeInadimplencia() >= atraso) {
                    cota.excluir(a);
                    eventosDoMes.add(new CotaExcluida(cota.getNumero(), a));
                    vencidas.add(cota);
                }
            }
            if (a < prazo) {
                recolocar(vencidas, a, rng);
            }
        }

        if (a < prazo) {
            List<Cota> deixaramDePagar = new ArrayList<>();
            for (int i = 0; i < quantasAntes; i++) {
                Cota cota = cotas.get(i);
                if (cota.getSituacao().podeFicarInadimplente() && cota.getDevedor().positivo()
                        && politicaExclusao.deixaDePagar(cota, a, prazo, rng)) {
                    deixaramDePagar.add(cota);
                }
            }
            for (Cota cota : deixaramDePagar) {
                if (atraso > 0) {
                    cota.deixarDePagar(a);
                    eventosDoMes.add(new CotaInadimplente(cota.getNumero(), a));
                } else {
                    cota.excluir(a);
                    eventosDoMes.add(new CotaExcluida(cota.getNumero(), a));
                }
            }
            if (atraso == 0) {
                recolocar(deixaramDePagar, a, rng);
            }
        }
    }

    /** Cada vaga que sai é ocupada por um novo consorciado com probabilidade ρ. */
    private void recolocar(List<Cota> sairam, int a, GeradorAleatorio rng) {
        if (configuracao.getRecolocacao() <= 0 || sairam.isEmpty()) {
            return;
        }
        int novas = 0;
        for (int i = 0; i < sairam.size(); i++) {
            if (rng.proximoDouble() < configuracao.getRecolocacao()) {
                novas++;
            }
        }
        if (novas == 0) {
            return;
        }
        // entra na próxima assembleia e paga o crédito inteiro nos meses que faltam
        Valor parcela = Valor.de(1.0 / (configuracao.getPrazo() - a));
        for (Cota nova : adicionarCotas(novas, a + 1, parcela, rng)) {
            eventosDoMes.add(new VagaRecolocada(nova.getNumero(), a));
        }
    }

    /** Passo 6. Rendimento real do saldo (só na análise de sensibilidade; padrão zero). */
    private void renderFundo() {
        double taxa = configuracao.getRendimentoDoFundo();
        if (taxa != 0 && fundo.getSaldo().emFracao() > 0) {
            fundo.creditar(fundo.getSaldo().vezes(taxa));
        }
    }

    // ================================================================== encerramento

    /**
     * Encerra o grupo depois da última assembleia: as excluídas (e inadimplentes) que não
     * foram sorteadas recebem o que pagaram, limitado ao saldo (Lei 11.795, arts. 30 a 32).
     */
    public List<EventoDominio> encerrar() {
        if (encerrado) {
            throw new RegraDeNegocioViolada("O grupo " + codigo + " já foi encerrado");
        }
        if (assembleiasRealizadas < configuracao.getPrazo()) {
            throw new RegraDeNegocioViolada("O grupo só se encerra depois da última assembleia");
        }
        List<EventoDominio> eventos = new ArrayList<>();
        int prazo = configuracao.getPrazo();
        for (Cota cota : cotas) {
            if (cota.getSituacao().restituiNoEncerramento()) {
                double valor = Math.max(0.0, Math.min(cota.getPago().emFracao(), fundo.getSaldo().emFracao()));
                fundo.debitar(Valor.de(valor));
                cota.restituirNoEncerramento(prazo);
                eventos.add(new CotaRestituida(cota.getNumero(), prazo, Valor.de(valor)));
            }
        }
        encerrado = true;
        eventos.add(new GrupoEncerrado(prazo, fundo.getSaldo()));
        return eventos;
    }

    /** Modo regulador do jogo: troca a regra de contemplação a partir da próxima assembleia. */
    public void trocarRegra(RegraContemplacao novaRegra) {
        if (encerrado) {
            throw new RegraDeNegocioViolada("Grupo encerrado não troca de regra");
        }
        this.regra = novaRegra;
    }

    // ================================================================== consultas

    public String getCodigo() {
        return codigo;
    }

    public ConfiguracaoGrupo getConfiguracao() {
        return configuracao;
    }

    public RegraContemplacao getRegra() {
        return regra;
    }

    public int getPrazo() {
        return configuracao.getPrazo();
    }

    public int getAssembleiasRealizadas() {
        return assembleiasRealizadas;
    }

    public boolean fezTodasAsAssembleias() {
        return assembleiasRealizadas >= configuracao.getPrazo();
    }

    public boolean isEncerrado() {
        return encerrado;
    }

    public Valor getSaldo() {
        return fundo.getSaldo();
    }

    public Valor getEntradas() {
        return fundo.getEntradas();
    }

    public Valor getSaidas() {
        return fundo.getSaidas();
    }

    /** Invariante I2 (entradas − saídas = saldo). */
    public boolean conservacaoFecha() {
        return fundo.conservacaoFecha();
    }

    /** Cópia somente leitura da lista de cotas. */
    public List<Cota> getCotas() {
        return Collections.unmodifiableList(new ArrayList<>(cotas));
    }

    public Cota getCota(NumeroCota numero) {
        int indice = numero.comoInteiro() - 1;
        if (indice < 0 || indice >= cotas.size()) {
            throw new IllegalArgumentException("Não existe " + numero + " no grupo " + codigo);
        }
        return cotas.get(indice);
    }

    /** Vagas com vínculo: não contempladas, inadimplentes e contempladas. Nunca passa de N. */
    public int vagasComVinculo() {
        int n = 0;
        for (Cota cota : cotas) {
            if (cota.getSituacao().ocupaVaga()) {
                n++;
            }
        }
        return n;
    }
}
