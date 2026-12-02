package br.usp.poli.consorcio.dominio.evento;

import br.usp.poli.consorcio.dominio.valor.Valor;

/** Fim de uma assembleia: resumo para o painel do jogo e para as séries da pesquisa. */
public final class AssembleiaRealizada implements EventoDominio {

    private final int assembleia;
    private final int contemplacoesPorSorteio;
    private final int contemplacoesPorLance;
    private final int restituicoes;
    private final Valor saldo;

    public AssembleiaRealizada(int assembleia, int contemplacoesPorSorteio, int contemplacoesPorLance,
                               int restituicoes, Valor saldo) {
        this.assembleia = assembleia;
        this.contemplacoesPorSorteio = contemplacoesPorSorteio;
        this.contemplacoesPorLance = contemplacoesPorLance;
        this.restituicoes = restituicoes;
        this.saldo = saldo;
    }

    @Override
    public int getAssembleia() {
        return assembleia;
    }

    public int getContemplacoesPorSorteio() {
        return contemplacoesPorSorteio;
    }

    public int getContemplacoesPorLance() {
        return contemplacoesPorLance;
    }

    public int getRestituicoes() {
        return restituicoes;
    }

    public Valor getSaldo() {
        return saldo;
    }

    @Override
    public String descricao() {
        return String.format("Assembleia %d realizada: %d por sorteio, %d por lance, %d restituições; sobra no fundo %.2f%% do crédito.",
                assembleia, contemplacoesPorSorteio, contemplacoesPorLance, restituicoes, saldo.emFracao() * 100);
    }
}
