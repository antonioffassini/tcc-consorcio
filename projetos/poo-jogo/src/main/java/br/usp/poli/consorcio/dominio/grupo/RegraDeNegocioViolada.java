package br.usp.poli.consorcio.dominio.grupo;

/**
 * Lançada quando alguém pede ao domínio algo que a norma ou uma invariante proíbe: debitar
 * mais do que o fundo tem (I1), contemplar duas vezes a mesma cota (I7), dar lance com cota
 * já contemplada (I6) etc. Se ela aparecer, há um erro no chamador, não um caso a tratar.
 */
public class RegraDeNegocioViolada extends RuntimeException {

    public RegraDeNegocioViolada(String mensagem) {
        super(mensagem);
    }
}
