package br.usp.poli.consorcio.partida;

/**
 * Objeto de valor: uma carta de imprevisto, um acontecimento da vida que mexe na liquidez do
 * jogador. É a liquidez que decide quem consegue dar lance, por isso os imprevistos estão no
 * centro do que o jogo quer ensinar.
 *
 * <p>Os valores são medidos em "meses de sobra" do personagem, e não em reais fixos: um
 * imprevisto de 3 meses de sobra pesa o mesmo para a Ana e para o Bruno, proporcionalmente
 * ao que cada um consegue guardar.</p>
 */
public final class Imprevisto {

    private final String titulo;
    private final String licao;
    private final TipoDeImprevisto tipo;
    private final double mesesDeSobra;
    private final double reajusteDoAluguel;

    /**
     * @param mesesDeSobra efeito no caixa, em múltiplos da sobra mensal (negativo = despesa)
     * @param reajusteDoAluguel aumento permanente do aluguel (0,06 = 6%)
     */
    public Imprevisto(String titulo, String licao, TipoDeImprevisto tipo, double mesesDeSobra, double reajusteDoAluguel) {
        this.titulo = titulo;
        this.licao = licao;
        this.tipo = tipo;
        this.mesesDeSobra = mesesDeSobra;
        this.reajusteDoAluguel = reajusteDoAluguel;
    }

    /** Efeito no caixa, em reais, para um personagem com esta sobra mensal. */
    public double efeitoNoCaixa(double sobraMensal) {
        return mesesDeSobra * sobraMensal;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getLicao() {
        return licao;
    }

    public TipoDeImprevisto getTipo() {
        return tipo;
    }

    public double getMesesDeSobra() {
        return mesesDeSobra;
    }

    public double getReajusteDoAluguel() {
        return reajusteDoAluguel;
    }
}
