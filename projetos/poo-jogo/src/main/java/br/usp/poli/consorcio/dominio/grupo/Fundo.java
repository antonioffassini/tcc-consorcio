package br.usp.poli.consorcio.dominio.grupo;

import br.usp.poli.consorcio.dominio.valor.Valor;

/**
 * Fundo comum do grupo (Lei 11.795, art. 25): recebe as parcelas e os lances e paga créditos
 * e restituições.
 *
 * <p>Entidade interna do agregado: só o {@code Grupo} mexe nele (os métodos que mudam o saldo
 * não são públicos). Garante duas invariantes:</p>
 * <ul>
 *   <li><b>I1</b> — saldo ≥ 0: {@link #debitar} recusa valor acima do saldo (Lei, art. 23:
 *       só se contempla havendo recursos);</li>
 *   <li><b>I2</b> — entradas − saídas = saldo: o saldo só muda por {@link #creditar} e
 *       {@link #debitar}, que também somam nos contadores.</li>
 * </ul>
 */
public class Fundo {

    private Valor saldo = Valor.ZERO;
    private Valor entradas = Valor.ZERO;
    private Valor saidas = Valor.ZERO;

    void creditar(Valor valor) {
        if (valor.emFracao() < -Valor.EPS) {
            throw new RegraDeNegocioViolada("Crédito negativo no fundo: " + valor);
        }
        saldo = saldo.mais(valor);
        entradas = entradas.mais(valor);
    }

    void debitar(Valor valor) {
        if (!cobre(valor)) {
            throw new RegraDeNegocioViolada("I1: o fundo não cobre " + valor + " (saldo " + saldo + ")");
        }
        saldo = saldo.menos(valor);
        saidas = saidas.mais(valor);
    }

    /** O fundo tem recursos para pagar este valor? (com a tolerância do motor) */
    public boolean cobre(Valor valor) {
        return saldo.emFracao() + Valor.EPS >= valor.emFracao();
    }

    public Valor getSaldo() {
        return saldo;
    }

    public Valor getEntradas() {
        return entradas;
    }

    public Valor getSaidas() {
        return saidas;
    }

    /** Invariante I2, para os testes. */
    public boolean conservacaoFecha() {
        double diferenca = entradas.emFracao() - saidas.emFracao() - saldo.emFracao();
        return Math.abs(diferenca) <= 1e-9 * Math.max(1.0, entradas.emFracao());
    }
}
