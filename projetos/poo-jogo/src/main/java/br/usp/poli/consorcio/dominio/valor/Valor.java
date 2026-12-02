package br.usp.poli.consorcio.dominio.valor;

/**
 * Objeto de valor: uma quantia de dinheiro medida em fração do crédito C.
 *
 * <p>Todo o modelo trabalha com C = 1 (a carta de crédito vale 1). Num grupo de 200 meses a
 * parcela vale 0,005; um lance de 30% vale 0,30. A conversão para reais só acontece na
 * camada do jogo, que conhece o valor da carta.</p>
 *
 * <p>Usamos {@code double}, e não {@code BigDecimal}, porque o motor de referência do TCC
 * (Python/numpy) também usa ponto flutuante: com as mesmas contas na mesma ordem, a
 * conservação do dinheiro fecha com a mesma tolerância nos dois lados
 * (MODELO-DOMINIO.md, §4.4).</p>
 *
 * <p>Como todo objeto de valor do DDD: é imutável, não tem identidade e dois valores com o
 * mesmo número são iguais.</p>
 */
public final class Valor {

    /** Tolerância numérica, a mesma constante {@code EPS} de {@code src/sim/grupo.py}. */
    public static final double EPS = 1e-9;

    public static final Valor ZERO = new Valor(0.0);

    /** O valor de uma carta de crédito inteira (C = 1). */
    public static final Valor CREDITO = new Valor(1.0);

    private final double fracao;

    private Valor(double fracao) {
        if (Double.isNaN(fracao) || Double.isInfinite(fracao)) {
            throw new IllegalArgumentException("Valor precisa ser um número finito: " + fracao);
        }
        this.fracao = fracao;
    }

    public static Valor de(double fracaoDoCredito) {
        return new Valor(fracaoDoCredito);
    }

    public double emFracao() {
        return fracao;
    }

    public double emReais(double valorDaCarta) {
        return fracao * valorDaCarta;
    }

    public Valor mais(Valor outro) {
        return new Valor(fracao + outro.fracao);
    }

    public Valor menos(Valor outro) {
        return new Valor(fracao - outro.fracao);
    }

    public Valor vezes(double fator) {
        return new Valor(fracao * fator);
    }

    public Valor menorEntre(Valor outro) {
        return fracao <= outro.fracao ? this : outro;
    }

    /** Verdadeiro se o valor é maior que zero, descontada a tolerância. */
    public boolean positivo() {
        return fracao > EPS;
    }

    public boolean maiorQue(Valor outro) {
        return fracao > outro.fracao + EPS;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Valor)) return false;
        return Double.compare(fracao, ((Valor) o).fracao) == 0;
    }

    @Override
    public int hashCode() {
        return Double.hashCode(fracao);
    }

    @Override
    public String toString() {
        return String.format("%.2f%% de C", fracao * 100);
    }
}
