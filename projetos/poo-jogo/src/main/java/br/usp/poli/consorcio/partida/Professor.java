package br.usp.poli.consorcio.partida;

import br.usp.poli.consorcio.dominio.evento.Canal;
import br.usp.poli.consorcio.dominio.grupo.Cota;
import br.usp.poli.consorcio.dominio.grupo.ResultadoAssembleia;
import br.usp.poli.consorcio.dominio.valor.Lance;
import br.usp.poli.consorcio.dominio.valor.Valor;

import java.util.ArrayList;
import java.util.List;

/**
 * Escreve as dicas de cada rodada: é a parte do jogo que transforma o que aconteceu na
 * assembleia em lição. Cada dica liga um fato da rodada a uma das quatro ideias do PLANO.md:
 *
 * <ol>
 *   <li>lance é antecipar parcelas, não pagar a mais;</li>
 *   <li>esperar tem custo, e quem tem liquidez fura a fila;</li>
 *   <li>todo mundo em dia acaba contemplado: o que está em jogo é o quando;</li>
 *   <li>a exclusão tem consequência real.</li>
 * </ol>
 *
 * No máximo três dicas por rodada, da mais importante para a menos.
 */
final class Professor {

    private static final int MAXIMO_DE_DICAS = 3;

    private Professor() {
    }

    static List<String> comentar(Partida partida, ResultadoAssembleia r, Valor devedorAntes,
                                 Lance ofertado, boolean contemplado) {
        List<String> dicas = new ArrayList<>();
        Cenario c = partida.getCenario();
        Cota minha = partida.getCotaDoJogador();

        if (contemplado && minha.getCanalDeContemplacao() == Canal.SORTEIO) {
            dicas.add("Você foi sorteado! O sorteio não custa nada a mais: quem fica em dia acaba "
                    + "contemplado. O que o lance compra é só o \"quando\".");
            if (ofertado.total() > 0) {
                dicas.add("Repare: o sorteio vem antes do lance (Res. BCB 285, art. 12, I). "
                        + "Como você foi sorteado, seu lance nem chegou a ser usado.");
            }
        }

        if (contemplado && minha.getCanalDeContemplacao() == Canal.LANCE) {
            Lance usado = minha.getLanceVencedor();
            double antes = devedorAntes.emFracao();
            double depois = minha.getDevedor().emFracao();
            int mesesAMenos = (int) Math.round(usado.total() / minha.getParcela().emFracao());
            dicas.add(String.format("Seu lance antecipou parcelas: o saldo devedor caiu de %.1f%% para %.1f%% "
                    + "do crédito. Você não pagou a mais; vai terminar de pagar cerca de %d meses antes.",
                    antes * 100, depois * 100, mesesAMenos));
            if (usado.getEmbutido().positivo()) {
                dicas.add(String.format("O embutido de %.1f%% saiu da sua própria carta: você recebe R$ %,.0f "
                        + "em vez de R$ %,.0f (Res. BCB 285, art. 13). Lance embutido reduz o crédito.",
                        usado.getEmbutido().emFracao() * 100, partida.getCreditoRecebido(), c.getValorDaCarta()));
            }
            if (usado.total() < ofertado.total() - Valor.EPS) {
                dicas.add(String.format("Nesta regra todos os vencedores pagam o mesmo preço: você ofereceu %.1f%%, "
                        + "mas usou só %.1f%%.", ofertado.total() * 100, usado.total() * 100));
            }
        }

        if (!contemplado) {
            double corte = r.getMenorLanceVencedor().emFracao();
            if (ofertado.total() > 0 && corte > 0) {
                dicas.add(String.format("Seu lance de %.1f%% não bastou: o menor lance vencedor foi %.1f%%. "
                        + "Nada saiu do seu caixa: o lance só é cobrado de quem vence.",
                        ofertado.total() * 100, corte * 100));
            } else if (ofertado.total() > 0) {
                dicas.add(String.format("Ninguém venceu por lance: depois do sorteio, o fundo tinha só %.0f%% de "
                        + "uma carta. Um lance alto só vence se a sobra mais o lance pagarem um crédito.",
                        r.getSaldo().emFracao() * 100));
            } else if (corte > 0) {
                double meuMaximo = partida.lanceLivreMaximo();
                dicas.add(String.format("Neste mês, um lance de %.1f%% bastou para ser contemplado. "
                        + "Com o seu caixa, você consegue oferecer até %.1f%% de lance livre.",
                        corte * 100, meuMaximo * 100));
            }
            if (r.getAssembleia() == c.getPrazoDeUrgencia()) {
                dicas.add("Seu prazo de urgência venceu nesta assembleia. Daqui em diante você já não "
                        + "ganha o bônus de prazo, e cada mês de aluguel continua pesando.");
            }
        }

        if (r.isSorteioNaoRealizado()) {
            dicas.add("Não houve sorteio de crédito: o fundo não tinha uma carta inteira. "
                    + "Só se contempla havendo recursos (Lei 11.795, art. 23).");
        }

        if (r.getRestituicoes() > 0 && primeiraRestituicao(partida)) {
            dicas.add("Uma cota excluída foi sorteada e recebeu de volta só o que tinha pago, sem o bem "
                    + "(Lei 11.795, art. 30). Quem sai do grupo perde o bem e ainda espera a vez de ser restituído.");
        }

        if (!contemplado && dicas.isEmpty() && r.getAssembleia() % 6 == 0) {
            dicas.add(String.format("Já são %d meses de aluguel: R$ %,.0f. Esperar também tem preço.",
                    r.getAssembleia(), partida.getAluguelPago()));
        }

        if (dicas.size() > MAXIMO_DE_DICAS) {
            return new ArrayList<>(dicas.subList(0, MAXIMO_DE_DICAS));
        }
        return dicas;
    }

    /** A dica da restituição só aparece na primeira vez, para não se repetir toda rodada. */
    private static boolean primeiraRestituicao(Partida partida) {
        for (RodadaJogada anterior : partida.getRodadas()) {
            if (anterior.getResultado().getRestituicoes() > 0) {
                return false;
            }
        }
        return true;
    }
}
