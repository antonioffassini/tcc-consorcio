package br.usp.poli.consorcio.partida;

/** Conquistas do fim da partida. Cada uma reforça uma escolha que o jogo quer ensinar. */
public enum Medalha {
    PACIENTE("Paciente", "Foi contemplado por sorteio, sem gastar com lance."),
    CIRURGICO("Cirúrgico", "Venceu por lance com menos de 1 ponto acima do maior lance que perdeu."),
    NO_PRAZO("No prazo", "Recebeu o imóvel antes de a urgência vencer."),
    CARTA_CHEIA("Carta cheia", "Foi contemplado sem usar lance embutido: recebeu o crédito inteiro."),
    RESILIENTE("Resiliente", "Passou por 3 ou mais imprevistos ruins e chegou lá."),
    POUPADOR("Poupador", "Terminou com mais caixa do que começou.");

    private final String titulo;
    private final String descricao;

    Medalha(String titulo, String descricao) {
        this.titulo = titulo;
        this.descricao = descricao;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }
}
