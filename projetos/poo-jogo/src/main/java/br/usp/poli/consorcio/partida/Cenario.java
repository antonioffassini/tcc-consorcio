package br.usp.poli.consorcio.partida;

import java.util.ArrayList;
import java.util.List;

/**
 * Objeto de valor: a situação de vida que o jogador assume. É aqui que entram os reais: o
 * núcleo só conhece frações do crédito.
 *
 * <p>Os três personagens diferem no que o mecanismo mais distingue: liquidez (caixa para
 * lance) e urgência (até quando precisa do imóvel). Os valores em reais são escolhas do jogo,
 * não números do TCC.</p>
 */
public final class Cenario {

    private final String id;
    private final String personagem;
    private final String historia;
    private final double valorDaCarta;
    private final double caixaInicial;
    private final double sobraMensal;
    private final double aluguelMensal;
    private final int prazoDeUrgencia;
    private final int cotas;
    private final int prazo;

    public Cenario(String id, String personagem, String historia, double valorDaCarta, double caixaInicial,
                   double sobraMensal, double aluguelMensal, int prazoDeUrgencia, int cotas, int prazo) {
        if (valorDaCarta <= 0 || caixaInicial < 0 || sobraMensal < 0 || aluguelMensal < 0) {
            throw new IllegalArgumentException("Valores do cenário não podem ser negativos");
        }
        if (prazoDeUrgencia < 1 || prazoDeUrgencia > prazo) {
            throw new IllegalArgumentException("A urgência precisa vencer dentro do prazo do grupo");
        }
        this.id = id;
        this.personagem = personagem;
        this.historia = historia;
        this.valorDaCarta = valorDaCarta;
        this.caixaInicial = caixaInicial;
        this.sobraMensal = sobraMensal;
        this.aluguelMensal = aluguelMensal;
        this.prazoDeUrgencia = prazoDeUrgencia;
        this.cotas = cotas;
        this.prazo = prazo;
    }

    public static List<Cenario> catalogo() {
        List<Cenario> lista = new ArrayList<>();
        lista.add(new Cenario("ana", "Ana, professora",
                "Ana paga aluguel e quer sair dele antes do segundo filho nascer, em uns três anos. "
                        + "Tem pouco guardado, mas consegue separar um pouco todo mês.",
                240_000, 12_000, 900, 1_800, 36, 240, 120));
        lista.add(new Cenario("bruno", "Bruno, comerciante",
                "Bruno vendeu um ponto comercial e tem dinheiro na mão. O contrato de aluguel da loja "
                        + "nova vence em um ano e ele quer o imóvel próprio até lá.",
                240_000, 90_000, 3_000, 2_500, 12, 240, 120));
        lista.add(new Cenario("carla", "Carla, autônoma",
                "Carla tem uma reserva média e renda que oscila. Quer o imóvel em até dois anos, "
                        + "mas sem ficar sem colchão para os meses fracos.",
                240_000, 36_000, 1_500, 2_000, 24, 240, 120));
        return lista;
    }

    public static Cenario porId(String id) {
        for (Cenario c : catalogo()) {
            if (c.id.equalsIgnoreCase(id)) {
                return c;
            }
        }
        throw new IllegalArgumentException("Cenário desconhecido: " + id + " (use ana, bruno ou carla)");
    }

    public String getId() {
        return id;
    }

    public String getPersonagem() {
        return personagem;
    }

    public String getHistoria() {
        return historia;
    }

    public double getValorDaCarta() {
        return valorDaCarta;
    }

    public double getCaixaInicial() {
        return caixaInicial;
    }

    /** O que sobra no mês depois do aluguel, da parcela e das despesas: vai para o caixa. */
    public double getSobraMensal() {
        return sobraMensal;
    }

    /** O custo de esperar: o aluguel que se paga enquanto não se tem o imóvel. */
    public double getAluguelMensal() {
        return aluguelMensal;
    }

    /** Assembleia até a qual o jogador precisa do crédito. */
    public int getPrazoDeUrgencia() {
        return prazoDeUrgencia;
    }

    public int getCotas() {
        return cotas;
    }

    public int getPrazo() {
        return prazo;
    }
}
