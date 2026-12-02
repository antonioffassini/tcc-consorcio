package br.usp.poli.consorcio.adaptador.web;

import br.usp.poli.consorcio.dominio.evento.CotaContemplada;
import br.usp.poli.consorcio.dominio.evento.EventoDominio;
import br.usp.poli.consorcio.dominio.grupo.Cota;
import br.usp.poli.consorcio.dominio.grupo.Grupo;
import br.usp.poli.consorcio.partida.Cenario;
import br.usp.poli.consorcio.partida.Partida;
import br.usp.poli.consorcio.partida.Placar;
import br.usp.poli.consorcio.partida.RodadaJogada;
import br.usp.poli.consorcio.pesquisa.ComparacaoDeRegra;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Traduz objetos do modelo em mapas simples, que viram JSON para a tela. É o único lugar que
 * decide o formato da API: o modelo não sabe que existe JSON.
 */
final class VisaoDaPartida {

    private VisaoDaPartida() {
    }

    static Map<String, Object> de(Partida p) {
        Cenario c = p.getCenario();
        Grupo g = p.getGrupo();
        Cota minha = p.getCotaDoJogador();

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.getId());
        m.put("semente", p.getSemente());
        m.put("estado", p.getEstado().name());
        m.put("personagem", c.getPersonagem());
        m.put("historia", c.getHistoria());
        m.put("valorDaCarta", c.getValorDaCarta());
        m.put("prazoDeUrgencia", c.getPrazoDeUrgencia());
        m.put("aluguelMensal", c.getAluguelMensal());
        m.put("sobraMensal", c.getSobraMensal());
        m.put("regra", g.getRegra().getNome());
        m.put("explicacaoDaRegra", g.getRegra().getExplicacao());
        m.put("assembleiasRealizadas", g.getAssembleiasRealizadas());
        m.put("prazo", g.getPrazo());
        m.put("cotas", g.getConfiguracao().getCotas());
        m.put("caixa", p.getCaixa());
        m.put("lanceLivreMaximo", p.lanceLivreMaximo() * 100);
        m.put("tetoEmbutido", g.getConfiguracao().getTetoEmbutido() * 100);
        m.put("devedor", minha.getDevedor().emFracao() * 100);
        m.put("parcela", minha.getParcela().emReais(c.getValorDaCarta()));
        m.put("saldoDoFundo", g.getSaldo().emFracao() * 100);
        m.put("ultimoLanceVencedor", p.ultimoLanceVencedor() * 100);
        m.put("aluguelPago", p.getAluguelPago());

        List<Double> historicoLances = new ArrayList<>();
        for (RodadaJogada r : p.getRodadas()) {
            historicoLances.add(r.getResultado().getMenorLanceVencedor().emFracao() * 100);
        }
        m.put("historicoMenorLance", historicoLances);

        List<RodadaJogada> rodadas = p.getRodadas();
        if (!rodadas.isEmpty()) {
            m.put("ultimaRodada", rodada(rodadas.get(rodadas.size() - 1)));
        }
        if (p.terminou()) {
            m.put("placar", placar(p.placar()));
        }
        return m;
    }

    private static Map<String, Object> rodada(RodadaJogada r) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("assembleia", r.getAssembleia());
        m.put("contemplado", r.isContemplado());
        m.put("sorteios", r.getResultado().getContemplacoesPorSorteio());
        m.put("lances", r.getResultado().getContemplacoesPorLance());
        m.put("restituicoes", r.getResultado().getRestituicoes());
        m.put("menorLanceVencedor", r.getResultado().getMenorLanceVencedor().emFracao() * 100);
        m.put("lanceOfertado", r.getLanceOfertado().total() * 100);
        m.put("dicas", r.getDicas());
        List<String> eventos = new ArrayList<>();
        for (EventoDominio e : r.getResultado().getEventos()) {
            if (e instanceof CotaContemplada) {
                eventos.add(e.descricao());
            }
        }
        m.put("contemplacoes", eventos);
        return m;
    }

    private static Map<String, Object> placar(Placar p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("pontos", p.getPontos());
        m.put("veredito", p.getVeredito());
        m.put("assembleiaDoBem", p.getAssembleiaDoBem());
        m.put("dentroDoPrazo", p.isDentroDoPrazo());
        m.put("caixaFinal", p.getCaixaFinal());
        m.put("aluguelPago", p.getAluguelPago());
        m.put("lancesPagos", p.getLancesPagos());
        m.put("creditoRecebido", p.getCreditoRecebido());
        return m;
    }

    static Map<String, Object> comparacao(ComparacaoDeRegra c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("regra", c.getRegra());
        m.put("explicacao", c.getExplicacao());
        m.put("replicas", c.getReplicas());
        m.put("esperaMedia", c.getEsperaMedia());
        m.put("esperaMenosLiquidos", c.getEsperaMenosLiquidos());
        m.put("esperaMaisLiquidos", c.getEsperaMaisLiquidos());
        m.put("esperaMenosUrgentes", c.getEsperaMenosUrgentes());
        m.put("esperaMaisUrgentes", c.getEsperaMaisUrgentes());
        m.put("fracaoPorLance", c.getFracaoPorLance() * 100);
        m.put("lanceMedioVencedor", c.getLanceMedioVencedor() * 100);
        return m;
    }
}
