package br.usp.poli.consorcio;

import br.usp.poli.consorcio.adaptador.aleatorio.GeradorSplittable;
import br.usp.poli.consorcio.adaptador.cli.CliDocking;
import br.usp.poli.consorcio.adaptador.log.PublicadorNoLog;
import br.usp.poli.consorcio.adaptador.memoria.RepositorioPartidaEmMemoria;
import br.usp.poli.consorcio.adaptador.terminal.JogoNoTerminal;
import br.usp.poli.consorcio.adaptador.web.ServidorWeb;
import br.usp.poli.consorcio.aplicacao.ServicoPartida;
import br.usp.poli.consorcio.aplicacao.ServicoSimulacao;
import br.usp.poli.consorcio.dominio.aleatorio.FabricaDeGeradores;

import java.util.Arrays;
import java.util.Locale;

/**
 * Ponto de entrada e "raiz de composição": o único lugar que conhece todas as peças e as
 * liga — adaptadores nas portas, portas nos serviços. Nenhuma outra classe faz {@code new}
 * de adaptador.
 *
 * <pre>
 *   java -jar consorcio-jogo.jar                      jogo web na porta 8080 (ou $PORT)
 *   java -jar consorcio-jogo.jar web 9000             jogo web na porta 9000
 *   java -jar consorcio-jogo.jar terminal             jogo no terminal
 *   java -jar consorcio-jogo.jar docking in.json out.json [--series]
 * </pre>
 */
public class Aplicacao {

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.forLanguageTag("pt-BR")); // "19,3%" e "R$ 37.500", não "19.3%" e "R$ 37,500"
        String modo = args.length > 0 ? args[0] : "web";
        FabricaDeGeradores geradores = GeradorSplittable.fabrica();
        ServicoSimulacao simulacao = new ServicoSimulacao(geradores);

        if (modo.equals("docking")) {
            new CliDocking(simulacao).executar(Arrays.copyOfRange(args, 1, args.length));
            return;
        }

        if (modo.equals("terminal")) {
            // no terminal, o log de eventos atrapalharia a leitura: o publicador não faz nada
            ServicoPartida partidas = new ServicoPartida(new RepositorioPartidaEmMemoria(), evento -> { }, geradores);
            new JogoNoTerminal(partidas, partidas).jogar();
            return;
        }

        ServicoPartida partidas = new ServicoPartida(new RepositorioPartidaEmMemoria(),
                new PublicadorNoLog(System.out, false), geradores);

        int porta = portaPadrao();
        if (args.length > 1) {
            porta = Integer.parseInt(args[1]);
        }
        new ServidorWeb(partidas, partidas, partidas, partidas, simulacao).iniciar(porta);
    }

    /** Serviços de hospedagem (Render, Railway) informam a porta pela variável PORT. */
    private static int portaPadrao() {
        String porta = System.getenv("PORT");
        return porta == null ? 8080 : Integer.parseInt(porta);
    }
}
