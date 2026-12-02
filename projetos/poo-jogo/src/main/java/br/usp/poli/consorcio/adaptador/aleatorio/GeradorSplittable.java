package br.usp.poli.consorcio.adaptador.aleatorio;

import br.usp.poli.consorcio.dominio.aleatorio.FabricaDeGeradores;
import br.usp.poli.consorcio.dominio.aleatorio.GeradorAleatorio;

import java.util.SplittableRandom;

/**
 * Adaptador de saída: implementa a porta {@link GeradorAleatorio} com o
 * {@link SplittableRandom} do Java. Mesma semente, mesma sequência.
 */
public class GeradorSplittable implements GeradorAleatorio {

    private final SplittableRandom random;

    public GeradorSplittable(long semente) {
        this.random = new SplittableRandom(semente);
    }

    @Override
    public double proximoDouble() {
        return random.nextDouble();
    }

    @Override
    public int proximoInteiro(int limite) {
        return random.nextInt(limite);
    }

    @Override
    public double normalPadrao() {
        return random.nextGaussian();
    }

    /** A fábrica correspondente, para a aplicação criar geradores sem conhecer esta classe. */
    public static FabricaDeGeradores fabrica() {
        return new FabricaDeGeradores() {
            @Override
            public GeradorAleatorio criar(long semente) {
                return new GeradorSplittable(semente);
            }
        };
    }
}
