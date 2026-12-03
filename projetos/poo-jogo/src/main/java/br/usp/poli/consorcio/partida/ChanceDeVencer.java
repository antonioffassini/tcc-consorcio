package br.usp.poli.consorcio.partida;

/** Leitura do termômetro do lance, para a tela. */
public enum ChanceDeVencer {
    SEM_DADOS("ainda sem histórico"),
    BAIXA("baixa"),
    MEDIA("média"),
    ALTA("alta");

    private final String rotulo;

    ChanceDeVencer(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
