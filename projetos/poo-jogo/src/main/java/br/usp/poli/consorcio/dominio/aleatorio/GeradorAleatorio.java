package br.usp.poli.consorcio.dominio.aleatorio;

/**
 * Porta de saída do domínio: a fonte de números aleatórios.
 *
 * <p>O sorteio é regra de núcleo (Lei 11.795, art. 22), mas o gerador é tecnologia. Por isso
 * a interface fica dentro do domínio e a implementação fica fora, num adaptador. Isso
 * permite semente fixa nos testes, um gerador "roteirizado" para testar o sorteio e a troca
 * do gerador sem tocar no domínio.</p>
 */
public interface GeradorAleatorio {

    /** Número uniforme em [0, 1). */
    double proximoDouble();

    /** Inteiro uniforme em [0, limite). */
    int proximoInteiro(int limite);

    /** Normal padrão: média 0, desvio 1. */
    double normalPadrao();
}
