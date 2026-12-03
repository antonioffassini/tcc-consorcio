package br.usp.poli.consorcio.adaptador.web;

import br.usp.poli.consorcio.dominio.evento.Canal;
import br.usp.poli.consorcio.dominio.evento.CotaContemplada;
import br.usp.poli.consorcio.dominio.evento.EventoDominio;
import br.usp.poli.consorcio.dominio.evento.Finalidade;
import br.usp.poli.consorcio.dominio.grupo.Cota;
import br.usp.poli.consorcio.dominio.grupo.Grupo;
import br.usp.poli.consorcio.dominio.grupo.OfertaApurada;
import br.usp.poli.consorcio.partida.Cenario;
import br.usp.poli.consorcio.partida.Imprevisto;
import br.usp.poli.consorcio.partida.Medalha;
import br.usp.poli.consorcio.partida.Partida;
import br.usp.poli.consorcio.partida.Placar;
import br.usp.poli.consorcio.partida.ReguaDeLances;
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
        m.put("cenario", c.getId());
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
        m.put("aluguelAtual", p.getAluguelMensal());
        m.put("caixaInicial", c.getCaixaInicial());

        ReguaDeLances regua = p.reguaDeLances();
        Map<String, Object> termometro = new LinkedHashMap<>();
        termometro.put("amostras", regua.getAmostras());
        termometro.put("mediana", regua.getMediana() * 100);
        termometro.put("maximo", regua.getMaximo() * 100);
        m.put("termometro", termometro);

        List<Double> historicoLances = new ArrayList<>();
        for (RodadaJogada r : p.getRodadas()) {
            historicoLances.add(r.getResultado().getMenorLanceVencedor().emFracao() * 100);
        }
        m.put("historicoMenorLance", historicoLances);

        List<RodadaJogada> rodadas = p.getRodadas();
        if (!rodadas.isEmpty()) {
            Map<String, Object> ultima = rodada(rodadas.get(rodadas.size() - 1));
            ultima.put("posicaoDoJogador", p.posicaoNoUltimoRanking());
            m.put("ultimaRodada", ultima);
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
        List<Integer> sorteadas = new ArrayList<>();
        for (EventoDominio e : r.getResultado().getEventos()) {
            if (e instanceof CotaContemplada) {
                eventos.add(e.descricao());
                CotaContemplada c = (CotaContemplada) e;
                if (c.getCanal() == Canal.SORTEIO && c.getFinalidade() == Finalidade.CREDITO) {
                    sorteadas.add(c.getCota().comoInteiro());
                }
            }
        }
        m.put("sorteadas", sorteadas);
        m.put("contemplacoes", eventos);
        m.put("saldoAntesDoLance", r.getResultado().getSaldoAntesDoLance().emFracao() * 100);
        m.put("totalDeOfertas", r.getResultado().getOfertas().size());

        // os 5 maiores lances, para o jogador ver a assembleia "por dentro"
        List<Map<String, Object>> ranking = new ArrayList<>();
        List<OfertaApurada> ofertas = r.getResultado().getOfertas();
        for (int i = 0; i < ofertas.size() && i < 5; i++) {
            ranking.add(oferta(ofertas.get(i), i + 1));
        }
        for (int i = 5; i < ofertas.size(); i++) { // o lance do jogador, se ficou fora dos 5
            if (ofertas.get(i).getCota().equals(Partida.COTA_DO_JOGADOR) && ofertas.get(i).total() > 0) {
                ranking.add(oferta(ofertas.get(i), i + 1));
            }
        }
        m.put("ranking", ranking);

        Imprevisto carta = r.getImprevisto();
        if (carta != null) {
            Map<String, Object> im = new LinkedHashMap<>();
            im.put("titulo", carta.getTitulo());
            im.put("licao", carta.getLicao());
            im.put("tipo", carta.getTipo().name());
            im.put("mesesDeSobra", carta.getMesesDeSobra());
            im.put("reajusteDoAluguel", carta.getReajusteDoAluguel() * 100);
            m.put("imprevisto", im);
        }
        return m;
    }

    private static Map<String, Object> oferta(OfertaApurada o, int posicao) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("posicao", posicao);
        m.put("cota", o.getCota().comoInteiro());
        m.put("lance", o.total() * 100);
        m.put("venceu", o.isVenceu());
        m.put("jogador", o.getCota().equals(Partida.COTA_DO_JOGADOR));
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
        List<Map<String, Object>> medalhas = new ArrayList<>();
        for (Medalha medalha : p.getMedalhas()) {
            Map<String, Object> md = new LinkedHashMap<>();
            md.put("id", medalha.name());
            md.put("titulo", medalha.getTitulo());
            md.put("descricao", medalha.getDescricao());
            medalhas.add(md);
        }
        m.put("medalhas", medalhas);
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
