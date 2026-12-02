package br.usp.poli.consorcio.dominio.aleatorio;

/**
 * Distribuições usadas para sortear o perfil dos consorciados, escritas sobre a porta
 * {@link GeradorAleatorio}.
 *
 * <p>No motor Python: urgência θ ~ lognormal(μ, σ) e liquidez λ ~ Beta(a, b) × λ_max
 * ({@code src/sim/grupo.py}). Os algoritmos aqui não são os do numpy; por isso o docking com
 * o TCC compara distribuições e não números idênticos (MODELO-DOMINIO.md §7).</p>
 */
public final class Distribuicoes {

    private Distribuicoes() {
        // só métodos estáticos
    }

    public static double lognormal(GeradorAleatorio rng, double mu, double sigma) {
        return Math.exp(mu + sigma * rng.normalPadrao());
    }

    /** Beta(a, b) a partir de duas Gamas: X / (X + Y). */
    public static double beta(GeradorAleatorio rng, double a, double b) {
        double x = gama(rng, a);
        double y = gama(rng, b);
        return x / (x + y);
    }

    /**
     * Gama com escala 1, pelo método de rejeição de Marsaglia e Tsang. Para forma menor que 1
     * usa o truque de sortear Gama(forma + 1) e multiplicar por U^(1/forma).
     */
    public static double gama(GeradorAleatorio rng, double forma) {
        if (forma <= 0) {
            throw new IllegalArgumentException("Forma da Gama precisa ser positiva: " + forma);
        }
        if (forma < 1) {
            double u = rng.proximoDouble();
            return gama(rng, forma + 1) * Math.pow(u, 1.0 / forma);
        }
        double d = forma - 1.0 / 3.0;
        double c = 1.0 / Math.sqrt(9.0 * d);
        while (true) {
            double x;
            double v;
            do {
                x = rng.normalPadrao();
                v = 1.0 + c * x;
            } while (v <= 0);
            v = v * v * v;
            double u = rng.proximoDouble();
            if (u < 1 - 0.0331 * x * x * x * x) {
                return d * v;
            }
            if (Math.log(u) < 0.5 * x * x + d * (1 - v + Math.log(v))) {
                return d * v;
            }
        }
    }
}
