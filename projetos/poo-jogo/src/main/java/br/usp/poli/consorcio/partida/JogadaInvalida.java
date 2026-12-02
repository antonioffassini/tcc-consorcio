package br.usp.poli.consorcio.partida;

/**
 * Jogada que as regras do jogo não permitem (lance maior que o caixa, embutido acima do teto,
 * partida já terminada). A mensagem é escrita para o jogador ler.
 */
public class JogadaInvalida extends RuntimeException {

    public JogadaInvalida(String mensagem) {
        super(mensagem);
    }
}
