package br.usp.poli.consorcio.apoio;

import br.usp.poli.consorcio.dominio.aleatorio.GeradorAleatorio;

/**
 * Gerador de teste que devolve sempre os números que o teste mandou, em ordem e em ciclo.
 * Só é possível porque o domínio recebe o gerador por uma porta.
 */
public class GeradorRoteirizado implements GeradorAleatorio {

    private final double[] roteiro;
    private int posicao = 0;

    public GeradorRoteirizado(double... roteiro) {
        this.roteiro = roteiro;
    }

    @Override
    public double proximoDouble() {
        double v = roteiro[posicao % roteiro.length];
        posicao++;
        return v;
    }

    @Override
    public int proximoInteiro(int limite) {
        return (int) Math.min(limite - 1, Math.floor(proximoDouble() * limite));
    }

    @Override
    public double normalPadrao() {
        return 0.0;
    }
}
