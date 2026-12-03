package br.usp.poli.consorcio.aplicacao;

import br.usp.poli.consorcio.aplicacao.porta.entrada.ConsultarPartida;
import br.usp.poli.consorcio.aplicacao.porta.entrada.IniciarPartida;
import br.usp.poli.consorcio.aplicacao.porta.entrada.JogarAssembleia;
import br.usp.poli.consorcio.aplicacao.porta.entrada.TrocarRegra;
import br.usp.poli.consorcio.aplicacao.porta.saida.PublicadorEventos;
import br.usp.poli.consorcio.aplicacao.porta.saida.RepositorioPartida;
import br.usp.poli.consorcio.dominio.aleatorio.FabricaDeGeradores;
import br.usp.poli.consorcio.dominio.assembleia.CatalogoDeRegras;
import br.usp.poli.consorcio.dominio.assembleia.RegraContemplacao;
import br.usp.poli.consorcio.dominio.evento.EventoDominio;
import br.usp.poli.consorcio.dominio.grupo.ConfiguracaoGrupo;
import br.usp.poli.consorcio.partida.BaralhoDeImprevistos;
import br.usp.poli.consorcio.partida.Cenario;
import br.usp.poli.consorcio.partida.Partida;
import br.usp.poli.consorcio.partida.RodadaJogada;
import br.usp.poli.consorcio.pesquisa.ParametrosDoTcc;

import java.util.UUID;

/**
 * Os casos de uso do jogo. Cada método faz sempre o mesmo roteiro: carrega a partida pelo
 * repositório, pede a ação ao modelo, publica os eventos e salva. Regra de negócio não mora
 * aqui; mora no domínio.
 */
public class ServicoPartida implements IniciarPartida, JogarAssembleia, TrocarRegra, ConsultarPartida {

    /** Semente das cartas = semente do grupo + este número (as duas sequências ficam independentes). */
    private static final long DESLOCAMENTO_DOS_IMPREVISTOS = 1_000_003L;

    private final RepositorioPartida repositorio;
    private final PublicadorEventos publicador;
    private final FabricaDeGeradores geradores;

    public ServicoPartida(RepositorioPartida repositorio, PublicadorEventos publicador, FabricaDeGeradores geradores) {
        this.repositorio = repositorio;
        this.publicador = publicador;
        this.geradores = geradores;
    }

    @Override
    public Partida iniciar(String idCenario, String nomeRegra, Long semente) {
        Cenario cenario = Cenario.porId(idCenario);
        RegraContemplacao regra = CatalogoDeRegras.porNome(nomeRegra);
        long s = semente != null ? semente : Math.abs(UUID.randomUUID().getMostSignificantBits() % 1_000_000);
        ConfiguracaoGrupo configuracao = ParametrosDoTcc.configuracao(cenario.getCotas(), cenario.getPrazo());
        String id = UUID.randomUUID().toString().substring(0, 8);
        // dois geradores: um para o grupo e outro para as cartas de imprevisto
        Partida partida = Partida.comecar(id, cenario, configuracao, regra, geradores.criar(s),
                geradores.criar(s + DESLOCAMENTO_DOS_IMPREVISTOS), BaralhoDeImprevistos.padrao(), s);
        repositorio.salvar(partida);
        return partida;
    }

    @Override
    public RodadaJogada jogar(String idPartida, double lanceLivrePercentual, double lanceEmbutidoPercentual) {
        Partida partida = buscar(idPartida);
        RodadaJogada rodada = partida.jogar(lanceLivrePercentual / 100.0, lanceEmbutidoPercentual / 100.0);
        for (EventoDominio evento : rodada.getResultado().getEventos()) {
            publicador.publicar(evento);
        }
        repositorio.salvar(partida);
        return rodada;
    }

    @Override
    public void trocarRegra(String idPartida, String nomeRegra) {
        Partida partida = buscar(idPartida);
        partida.trocarRegra(CatalogoDeRegras.porNome(nomeRegra));
        repositorio.salvar(partida);
    }

    @Override
    public Partida buscar(String idPartida) {
        Partida partida = repositorio.buscar(idPartida);
        if (partida == null) {
            throw new IllegalArgumentException("Partida não encontrada: " + idPartida);
        }
        return partida;
    }
}
