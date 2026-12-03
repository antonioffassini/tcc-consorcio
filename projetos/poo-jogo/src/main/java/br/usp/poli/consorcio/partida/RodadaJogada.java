package br.usp.poli.consorcio.partida;

import br.usp.poli.consorcio.dominio.grupo.ResultadoAssembleia;
import br.usp.poli.consorcio.dominio.valor.Lance;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Objeto de valor: uma rodada do jogo, ou seja, uma assembleia vista pelo jogador. */
public final class RodadaJogada {

    private final ResultadoAssembleia resultado;
    private final Lance lanceOfertado;
    private final boolean contemplado;
    private final double caixaDepois;
    private final List<String> dicas;
    private final Imprevisto imprevisto;

    public RodadaJogada(ResultadoAssembleia resultado, Lance lanceOfertado, boolean contemplado,
                        double caixaDepois, List<String> dicas, Imprevisto imprevisto) {
        this.imprevisto = imprevisto;
        this.resultado = resultado;
        this.lanceOfertado = lanceOfertado;
        this.contemplado = contemplado;
        this.caixaDepois = caixaDepois;
        this.dicas = Collections.unmodifiableList(new ArrayList<>(dicas));
    }

    public ResultadoAssembleia getResultado() {
        return resultado;
    }

    public int getAssembleia() {
        return resultado.getAssembleia();
    }

    public Lance getLanceOfertado() {
        return lanceOfertado;
    }

    public boolean isContemplado() {
        return contemplado;
    }

    public double getCaixaDepois() {
        return caixaDepois;
    }

    public List<String> getDicas() {
        return dicas;
    }

    /** Carta de imprevisto que saiu nesta rodada, ou {@code null}. */
    public Imprevisto getImprevisto() {
        return imprevisto;
    }
}
