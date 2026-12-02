package br.usp.poli.consorcio.dominio.aleatorio;

/**
 * Cria um gerador a partir de uma semente. A aplicação recebe esta fábrica pronta, sem
 * saber qual gerador concreto está do outro lado (padrão Factory).
 */
public interface FabricaDeGeradores {

    GeradorAleatorio criar(long semente);
}
