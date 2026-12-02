package br.usp.poli.consorcio.dominio.grupo;

import br.usp.poli.consorcio.dominio.evento.Canal;
import br.usp.poli.consorcio.dominio.valor.Lance;
import br.usp.poli.consorcio.dominio.valor.NumeroCota;
import br.usp.poli.consorcio.dominio.valor.Perfil;
import br.usp.poli.consorcio.dominio.valor.Valor;

/**
 * Entidade: uma posição no grupo (Res. BCB 285, art. 8º). No modelo, uma cota por
 * consorciado.
 *
 * <p>A identidade é o {@link NumeroCota}. O resto muda ao longo da vida do grupo: situação,
 * saldo devedor, quanto já pagou. Os métodos que mudam o estado são de pacote: quem os chama
 * é o {@code Grupo}, a raiz do agregado. Ninguém de fora contempla uma cota diretamente.</p>
 *
 * <p>Todas as assembleias são numeradas a partir de 1.</p>
 */
public class Cota {

    private final NumeroCota numero;
    private final Perfil perfil;
    private final int assembleiaDeEntrada;
    private final Valor parcela;

    private SituacaoCota situacao = new NaoContemplada();
    private Valor devedor = Valor.CREDITO;
    private Valor pago = Valor.ZERO;

    private int assembleiaDeContemplacao = 0;
    private Canal canalDeContemplacao = null;
    private Lance lanceVencedor = Lance.NENHUM;
    private int assembleiaDeInadimplencia = 0;
    private int assembleiaDeExclusao = 0;
    private int assembleiaDeRestituicao = 0;

    Cota(NumeroCota numero, Perfil perfil, int assembleiaDeEntrada, Valor parcela) {
        this.numero = numero;
        this.perfil = perfil;
        this.assembleiaDeEntrada = assembleiaDeEntrada;
        this.parcela = parcela;
    }

    // ------------------------------------------------------------------ comportamento

    /** Paga neste mês se a situação manda pagar e ainda há saldo devedor. */
    boolean pagaNesteMes() {
        return situacao.pagaParcela() && devedor.positivo();
    }

    /** Paga a parcela fixa, limitada ao saldo devedor. Devolve quanto pagou. */
    Valor pagarParcela() {
        if (!pagaNesteMes()) {
            return Valor.ZERO;
        }
        Valor valor = parcela.menorEntre(devedor);
        devedor = devedor.menos(valor);
        pago = pago.mais(valor);
        return valor;
    }

    void contemplarPorSorteio(int assembleia) {
        exigir(situacao.concorreComoAtiva(), "só cota não contemplada recebe crédito por sorteio (I5, I7)");
        situacao = new Contemplada();
        assembleiaDeContemplacao = assembleia;
        canalDeContemplacao = Canal.SORTEIO;
    }

    /**
     * Contempla por lance. O lance livre é dinheiro que entra (conta como pago); o livre e o
     * embutido juntos abatem o saldo devedor: lance é antecipação de parcelas (Res. BCB 285,
     * art. 12, par. único).
     */
    void contemplarPorLance(int assembleia, Lance usado) {
        exigir(situacao.podeDarLance(), "só cota não contemplada dá lance (I6, I7)");
        exigir(usado.total() <= devedor.emFracao() + Valor.EPS, "lance acima do saldo devedor (I6)");
        devedor = devedor.menos(Valor.de(usado.total()));
        pago = pago.mais(usado.getLivre());
        situacao = new Contemplada();
        assembleiaDeContemplacao = assembleia;
        canalDeContemplacao = Canal.LANCE;
        lanceVencedor = usado;
    }

    /** Excluída sorteada recebe o que pagou (Lei 11.795, art. 30). Invariante I8: uma vez só. */
    void restituirPorSorteio(int assembleia) {
        exigir(situacao.concorreComoExcluida(), "só cota excluída recebe restituição por sorteio (I8)");
        situacao = new Restituida();
        assembleiaDeRestituicao = assembleia;
    }

    void deixarDePagar(int assembleia) {
        exigir(situacao.podeFicarInadimplente(), "só cota não contemplada fica inadimplente no modelo");
        situacao = new Inadimplente();
        assembleiaDeInadimplencia = assembleia;
    }

    void excluir(int assembleia) {
        exigir(situacao.podeSerExcluida(), "cota " + situacao.nome() + " não pode ser excluída");
        situacao = new Excluida();
        assembleiaDeExclusao = assembleia;
    }

    void restituirNoEncerramento(int assembleia) {
        exigir(situacao.restituiNoEncerramento(), "cota " + situacao.nome() + " não tem restituição a receber");
        situacao = new Restituida();
        assembleiaDeRestituicao = assembleia;
    }

    private void exigir(boolean condicao, String regra) {
        if (!condicao) {
            throw new RegraDeNegocioViolada(numero + ": " + regra);
        }
    }

    // ------------------------------------------------------------------ consultas

    public boolean foiContemplada() {
        return assembleiaDeContemplacao > 0;
    }

    /**
     * Meses entre a entrada e a contemplação, contando a assembleia da contemplação
     * ({@code espera = t + 1 - entrada} no motor Python). −1 se não foi contemplada.
     */
    public int espera() {
        if (!foiContemplada()) {
            return -1;
        }
        return assembleiaDeContemplacao - assembleiaDeEntrada + 1;
    }

    public NumeroCota getNumero() {
        return numero;
    }

    public Perfil getPerfil() {
        return perfil;
    }

    public SituacaoCota getSituacao() {
        return situacao;
    }

    public Valor getDevedor() {
        return devedor;
    }

    public Valor getPago() {
        return pago;
    }

    public Valor getParcela() {
        return parcela;
    }

    public int getAssembleiaDeEntrada() {
        return assembleiaDeEntrada;
    }

    public int getAssembleiaDeContemplacao() {
        return assembleiaDeContemplacao;
    }

    public Canal getCanalDeContemplacao() {
        return canalDeContemplacao;
    }

    public Lance getLanceVencedor() {
        return lanceVencedor;
    }

    public int getAssembleiaDeInadimplencia() {
        return assembleiaDeInadimplencia;
    }

    public int getAssembleiaDeExclusao() {
        return assembleiaDeExclusao;
    }

    public int getAssembleiaDeRestituicao() {
        return assembleiaDeRestituicao;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cota)) return false;
        return numero.equals(((Cota) o).numero);
    }

    @Override
    public int hashCode() {
        return numero.hashCode();
    }

    @Override
    public String toString() {
        return numero + " [" + situacao.nome() + ", devedor " + devedor + "]";
    }
}
