package br.usp.poli.consorcio.dominio.grupo;

import br.usp.poli.consorcio.dominio.evento.EventoDominio;
import br.usp.poli.consorcio.dominio.valor.Valor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Objeto de valor: o que aconteceu numa assembleia. É o que o {@code Grupo} devolve a quem
 * pediu a assembleia; o jogo mostra na tela e a pesquisa transforma em séries.
 */
public final class ResultadoAssembleia {

    private final int assembleia;
    private final int contemplacoesPorSorteio;
    private final int contemplacoesPorLance;
    private final int restituicoes;
    private final int ativas;
    private final Valor saldo;
    private final boolean sorteioNaoRealizado;
    private final Valor menorLanceVencedor;
    private final List<EventoDominio> eventos;

    ResultadoAssembleia(int assembleia, int contemplacoesPorSorteio, int contemplacoesPorLance,
                        int restituicoes, int ativas, Valor saldo, boolean sorteioNaoRealizado,
                        Valor menorLanceVencedor, List<EventoDominio> eventos) {
        this.assembleia = assembleia;
        this.contemplacoesPorSorteio = contemplacoesPorSorteio;
        this.contemplacoesPorLance = contemplacoesPorLance;
        this.restituicoes = restituicoes;
        this.ativas = ativas;
        this.saldo = saldo;
        this.sorteioNaoRealizado = sorteioNaoRealizado;
        this.menorLanceVencedor = menorLanceVencedor;
        this.eventos = Collections.unmodifiableList(new ArrayList<>(eventos));
    }

    public int getAssembleia() {
        return assembleia;
    }

    public int getContemplacoesPorSorteio() {
        return contemplacoesPorSorteio;
    }

    public int getContemplacoesPorLance() {
        return contemplacoesPorLance;
    }

    public int getContemplacoes() {
        return contemplacoesPorSorteio + contemplacoesPorLance;
    }

    public int getRestituicoes() {
        return restituicoes;
    }

    /**
     * Cotas ativas no sentido dos dados do Bacen: as que pagaram nesta assembleia mais as
     * inadimplentes ainda não excluídas (como {@code ativas} no motor Python).
     */
    public int getAtivas() {
        return ativas;
    }

    /** Saldo do fundo no fim da assembleia (a sobra que passa para o mês seguinte). */
    public Valor getSaldo() {
        return saldo;
    }

    /** Havia sorteio previsto e cota para sortear, mas o fundo não tinha uma carta inteira. */
    public boolean isSorteioNaoRealizado() {
        return sorteioNaoRealizado;
    }

    /** Menor lance (total ofertado) entre os vencedores desta assembleia; zero se ninguém venceu por lance. */
    public Valor getMenorLanceVencedor() {
        return menorLanceVencedor;
    }

    public List<EventoDominio> getEventos() {
        return eventos;
    }
}
