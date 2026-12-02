package br.usp.poli.consorcio.adaptador.terminal;

import br.usp.poli.consorcio.aplicacao.porta.entrada.IniciarPartida;
import br.usp.poli.consorcio.aplicacao.porta.entrada.JogarAssembleia;
import br.usp.poli.consorcio.dominio.assembleia.CatalogoDeRegras;
import br.usp.poli.consorcio.dominio.assembleia.RegraContemplacao;
import br.usp.poli.consorcio.partida.Cenario;
import br.usp.poli.consorcio.partida.JogadaInvalida;
import br.usp.poli.consorcio.partida.Partida;
import br.usp.poli.consorcio.partida.Placar;
import br.usp.poli.consorcio.partida.RodadaJogada;

import java.util.List;
import java.util.Scanner;

/**
 * Adaptador de entrada: o jogo no terminal. Usa os mesmos casos de uso da versão web; só a
 * forma de perguntar e mostrar muda.
 */
public class JogoNoTerminal {

    private final IniciarPartida iniciarPartida;
    private final JogarAssembleia jogarAssembleia;
    private final Scanner entrada = new Scanner(System.in);

    public JogoNoTerminal(IniciarPartida iniciarPartida, JogarAssembleia jogarAssembleia) {
        this.iniciarPartida = iniciarPartida;
        this.jogarAssembleia = jogarAssembleia;
    }

    public void jogar() {
        System.out.println("=== Consórcio: espera ou lance? ===\n");
        List<Cenario> cenarios = Cenario.catalogo();
        for (int i = 0; i < cenarios.size(); i++) {
            Cenario c = cenarios.get(i);
            System.out.printf("%d) %s — %s%n", i + 1, c.getPersonagem(), c.getHistoria());
        }
        Cenario cenario = cenarios.get(lerInteiro("Escolha o personagem: ", 1, cenarios.size()) - 1);

        List<RegraContemplacao> regras = CatalogoDeRegras.todas();
        System.out.println();
        for (int i = 0; i < regras.size(); i++) {
            System.out.printf("%d) %s — %s%n", i + 1, regras.get(i).getNome(), regras.get(i).getExplicacao());
        }
        RegraContemplacao regra = regras.get(lerInteiro("Escolha a regra (1 = a vigente): ", 1, regras.size()) - 1);

        Partida partida = iniciarPartida.iniciar(cenario.getId(), regra.getNome(), null);
        System.out.printf("%nVocê é a cota 1 de um grupo de %d cotas, %d assembleias, carta de R$ %,.0f.%n",
                cenario.getCotas(), cenario.getPrazo(), cenario.getValorDaCarta());

        while (!partida.terminou()) {
            mostrarPainel(partida);
            double livre = lerNumero("Lance livre em % da carta (0 = só esperar o sorteio): ");
            double embutido = 0;
            if (livre > 0) {
                embutido = lerNumero("Lance embutido em % da carta (0 = nenhum): ");
            }
            try {
                RodadaJogada rodada = jogarAssembleia.jogar(partida.getId(), livre, embutido);
                mostrarRodada(rodada);
            } catch (JogadaInvalida e) {
                System.out.println("  ! " + e.getMessage());
            }
        }
        mostrarPlacar(partida.placar());
    }

    private void mostrarPainel(Partida p) {
        System.out.printf("%n--- Assembleia %d de %d ---%n", p.getGrupo().getAssembleiasRealizadas() + 1, p.getGrupo().getPrazo());
        System.out.printf("Seu caixa: R$ %,.2f (até %.1f%% de lance livre)%n", p.getCaixa(), p.lanceLivreMaximo() * 100);
        System.out.printf("Seu saldo devedor: %.1f%% da carta | Aluguel pago até agora: R$ %,.0f%n",
                p.getCotaDoJogador().getDevedor().emFracao() * 100, p.getAluguelPago());
        if (p.ultimoLanceVencedor() > 0) {
            System.out.printf("Último menor lance vencedor: %.1f%%%n", p.ultimoLanceVencedor() * 100);
        }
        System.out.printf("Sua urgência vence na assembleia %d.%n", p.getCenario().getPrazoDeUrgencia());
    }

    private void mostrarRodada(RodadaJogada r) {
        System.out.printf("  Assembleia %d: %d por sorteio, %d por lance, %d restituições.%n",
                r.getAssembleia(), r.getResultado().getContemplacoesPorSorteio(),
                r.getResultado().getContemplacoesPorLance(), r.getResultado().getRestituicoes());
        if (r.isContemplado()) {
            System.out.println("  *** Você foi contemplado! ***");
        }
        for (String dica : r.getDicas()) {
            System.out.println("  > " + dica);
        }
    }

    private void mostrarPlacar(Placar placar) {
        System.out.println("\n=== Fim de jogo ===");
        System.out.println(placar.getVeredito());
        System.out.printf("Assembleia em que recebeu: %d%n", placar.getAssembleiaDoBem());
        System.out.printf("Aluguel pago: R$ %,.0f | Lances pagos: R$ %,.0f | Caixa final: R$ %,.0f | Crédito recebido: R$ %,.0f%n",
                placar.getAluguelPago(), placar.getLancesPagos(), placar.getCaixaFinal(), placar.getCreditoRecebido());
        System.out.printf("PONTOS: %d%n", placar.getPontos());
    }

    private int lerInteiro(String pergunta, int minimo, int maximo) {
        while (true) {
            System.out.print(pergunta);
            String linha = entrada.nextLine().trim();
            try {
                int v = Integer.parseInt(linha);
                if (v >= minimo && v <= maximo) {
                    return v;
                }
            } catch (NumberFormatException e) {
                // pergunta de novo
            }
            System.out.printf("Digite um número de %d a %d.%n", minimo, maximo);
        }
    }

    private double lerNumero(String pergunta) {
        while (true) {
            System.out.print(pergunta);
            String linha = entrada.nextLine().trim().replace(',', '.');
            if (linha.isEmpty()) {
                return 0;
            }
            try {
                double v = Double.parseDouble(linha);
                if (v >= 0) {
                    return v;
                }
            } catch (NumberFormatException e) {
                // pergunta de novo
            }
            System.out.println("Digite um número maior ou igual a zero.");
        }
    }
}
