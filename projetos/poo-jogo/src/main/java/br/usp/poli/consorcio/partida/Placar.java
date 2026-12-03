package br.usp.poli.consorcio.partida;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Objeto de valor: a pontuação no fim da partida. "Ganhar" é palavra do contexto Partida; o
 * núcleo não sabe o que é isso.
 *
 * <pre>
 *   pontos = 1000
 *          − 8 por assembleia até o bem            (esperar custa)
 *          + 400 se recebeu dentro do prazo de urgência
 *          + 1000 × caixa final / valor da carta   (liquidez preservada vale)
 *          − 1000 × embutido usado                 (embutido = bem menor)
 * </pre>
 *
 * A fórmula é do jogo, escolhida para que as três lições apareçam no placar: esperar tem
 * custo, liquidez tem valor e o embutido reduz o crédito. As medalhas não somam pontos:
 * reconhecem escolhas (veja {@link Medalha}).
 */
public final class Placar {

    private final int pontos;
    private final int assembleiaDoBem;
    private final boolean dentroDoPrazo;
    private final double caixaFinal;
    private final double aluguelPago;
    private final double lancesPagos;
    private final double creditoRecebido;
    private final String veredito;
    private final List<Medalha> medalhas;

    private Placar(int pontos, int assembleiaDoBem, boolean dentroDoPrazo, double caixaFinal, double aluguelPago,
                   double lancesPagos, double creditoRecebido, String veredito, List<Medalha> medalhas) {
        this.medalhas = Collections.unmodifiableList(new ArrayList<>(medalhas));
        this.pontos = pontos;
        this.assembleiaDoBem = assembleiaDoBem;
        this.dentroDoPrazo = dentroDoPrazo;
        this.caixaFinal = caixaFinal;
        this.aluguelPago = aluguelPago;
        this.lancesPagos = lancesPagos;
        this.creditoRecebido = creditoRecebido;
        this.veredito = veredito;
    }

    static Placar calcular(Cenario cenario, boolean contemplado, int assembleiaDoBem, double embutidoUsado,
                           double caixaFinal, double aluguelPago, double lancesPagos, double creditoRecebido) {
        boolean noPrazo = contemplado && assembleiaDoBem <= cenario.getPrazoDeUrgencia();
        double pontos = 1000
                - 8.0 * assembleiaDoBem
                + (noPrazo ? 400 : 0)
                + 1000.0 * caixaFinal / cenario.getValorDaCarta()
                - 1000.0 * embutidoUsado;
        int total = (int) Math.max(0, Math.round(pontos));
        String veredito;
        if (!contemplado) {
            veredito = "O grupo acabou antes de você ser contemplado.";
        } else if (noPrazo) {
            veredito = "Você conseguiu o imóvel dentro do prazo.";
        } else {
            veredito = "Você conseguiu o imóvel, mas depois do que precisava.";
        }
        return new Placar(total, assembleiaDoBem, noPrazo, caixaFinal, aluguelPago, lancesPagos, creditoRecebido,
                veredito, new ArrayList<Medalha>());
    }

    /** O mesmo placar com as medalhas da partida (objeto de valor: devolve uma cópia nova). */
    Placar comMedalhas(List<Medalha> conquistadas) {
        return new Placar(pontos, assembleiaDoBem, dentroDoPrazo, caixaFinal, aluguelPago, lancesPagos,
                creditoRecebido, veredito, conquistadas);
    }

    public List<Medalha> getMedalhas() {
        return medalhas;
    }

    public int getPontos() {
        return pontos;
    }

    public int getAssembleiaDoBem() {
        return assembleiaDoBem;
    }

    public boolean isDentroDoPrazo() {
        return dentroDoPrazo;
    }

    public double getCaixaFinal() {
        return caixaFinal;
    }

    public double getAluguelPago() {
        return aluguelPago;
    }

    public double getLancesPagos() {
        return lancesPagos;
    }

    public double getCreditoRecebido() {
        return creditoRecebido;
    }

    public String getVeredito() {
        return veredito;
    }
}
