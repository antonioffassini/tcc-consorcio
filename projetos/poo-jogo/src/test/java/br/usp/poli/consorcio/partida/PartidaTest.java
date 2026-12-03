package br.usp.poli.consorcio.partida;

import br.usp.poli.consorcio.adaptador.aleatorio.GeradorSplittable;
import br.usp.poli.consorcio.dominio.assembleia.CatalogoDeRegras;
import br.usp.poli.consorcio.dominio.grupo.Cota;
import br.usp.poli.consorcio.pesquisa.ParametrosDoTcc;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PartidaTest {

    private Partida nova(String cenario, String regra, long semente) {
        Cenario c = Cenario.porId(cenario);
        return Partida.comecar("t", c, ParametrosDoTcc.configuracao(c.getCotas(), c.getPrazo()),
                CatalogoDeRegras.porNome(regra), new GeradorSplittable(semente), new GeradorSplittable(semente + 99),
                BaralhoDeImprevistos.padrao(), semente);
    }

    @Test
    void partidaSoEsperandoTerminaEOCaixaFecha() {
        Partida p = nova("ana", "M0", 7);
        int meses = 0;
        while (!p.terminou()) {
            p.esperar();
            meses++;
            Cota minha = p.getCotaDoJogador();
            assertFalse(minha.getSituacao().emAtraso(), "a cota do jogador não fica inadimplente");
            assertFalse(minha.getSituacao().concorreComoExcluida(), "a cota do jogador não é excluída");
        }
        Cenario c = p.getCenario();
        int naoContemplado = p.getEstado() == EstadoPartida.CONTEMPLADO ? meses - 1 : meses;
        // caixa = inicial + sobras + efeito das cartas de imprevisto (sem lance, nada sai por lance)
        assertEquals(c.getCaixaInicial() + naoContemplado * c.getSobraMensal() + p.getSaldoDosImprevistos(),
                p.getCaixa(), 1e-6);
        assertTrue(p.getCaixa() >= 0, "caixa nunca fica negativo");
        // o aluguel só sobe (carta de reajuste), nunca desce
        assertTrue(p.getAluguelPago() >= naoContemplado * c.getAluguelMensal() - 1e-6);
        assertNotNull(p.placar());
    }

    @Test
    void lanceVencedorSaiDoCaixaEOResto() {
        for (String regra : new String[] {"M0", "M2", "M3"}) {
            Partida p = nova("bruno", regra, 3);
            int meses = 0;
            while (!p.terminou()) {
                p.jogar(p.lanceLivreMaximo(), 0);
                meses++;
            }
            Cenario c = p.getCenario();
            int naoContemplado = p.getEstado() == EstadoPartida.CONTEMPLADO ? meses - 1 : meses;
            double esperado = c.getCaixaInicial() + naoContemplado * c.getSobraMensal()
                    + p.getSaldoDosImprevistos() - p.getLancesPagos();
            assertEquals(esperado, p.getCaixa(), 1e-6);
            assertTrue(p.getCaixa() >= -1e-6, "caixa nunca fica negativo");
            if (p.foiContempladoPorLance()) {
                double livre = p.getCotaDoJogador().getLanceVencedor().getLivre().emFracao();
                assertEquals(livre * c.getValorDaCarta(), p.getLancesPagos(), 1e-6);
            }
        }
    }

    @Test
    void embutidoReduzOCredito() {
        Partida p = nova("ana", "M0", 11);
        while (!p.terminou()) {
            p.jogar(0, 0.30);
        }
        if (p.foiContempladoPorLance()) {
            double emb = p.getCotaDoJogador().getLanceVencedor().getEmbutido().emFracao();
            assertEquals((1 - emb) * p.getCenario().getValorDaCarta(), p.getCreditoRecebido(), 1e-6);
            assertTrue(p.getCreditoRecebido() < p.getCenario().getValorDaCarta());
        } else {
            assertEquals(p.getCenario().getValorDaCarta(), p.getCreditoRecebido(), 1e-6);
        }
    }

    @Test
    void jogadasInvalidas() {
        Partida p = nova("ana", "M0", 1);
        assertThrows(JogadaInvalida.class, () -> p.jogar(0.5, 0)); // caixa da Ana: 5% da carta
        assertThrows(JogadaInvalida.class, () -> p.jogar(0, 0.31)); // teto do embutido: 30%
        assertThrows(JogadaInvalida.class, () -> p.jogar(-0.01, 0));
        assertThrows(JogadaInvalida.class, p::placar); // partida em andamento
    }

    @Test
    void depoisDoFimNaoSeJoga() {
        Partida p = nova("carla", "M1", 2);
        while (!p.terminou()) {
            p.esperar();
        }
        assertThrows(JogadaInvalida.class, p::esperar);
    }

    @Test
    void contempladoPorSorteioGanhaAMedalhaPaciente() {
        for (long semente = 0; semente < 20; semente++) {
            Partida p = nova("ana", "M0", semente);
            while (!p.terminou()) {
                p.esperar();
            }
            if (p.getEstado() == EstadoPartida.CONTEMPLADO) {
                assertTrue(p.placar().getMedalhas().contains(Medalha.PACIENTE));
                assertTrue(p.placar().getMedalhas().contains(Medalha.CARTA_CHEIA)); // sorteio não usa embutido
                assertFalse(p.placar().getMedalhas().contains(Medalha.CIRURGICO));
            }
        }
    }

    @Test
    void imprevistosSaemEAfetamOCaixaSemDeixarNegativo() {
        int cartas = 0;
        for (long semente = 0; semente < 10; semente++) {
            Partida p = nova("ana", "M0", semente);
            double caixaAntes = p.getCaixa();
            while (!p.terminou()) {
                RodadaJogada r = p.esperar();
                if (r.getImprevisto() != null) {
                    cartas++;
                    if (!r.isContemplado()) {
                        double esperado = Math.max(0, caixaAntes + p.getCenario().getSobraMensal()
                                + r.getImprevisto().efeitoNoCaixa(p.getCenario().getSobraMensal()));
                        assertEquals(esperado, p.getCaixa(), 1e-6);
                    }
                }
                caixaAntes = p.getCaixa();
                assertTrue(p.getCaixa() >= 0);
            }
        }
        assertTrue(cartas > 0, "em 10 partidas inteiras sai pelo menos uma carta");
    }

    @Test
    void todasAsCartasSaemComChanceParecida() {
        // defeito encontrado em 01/12: com dois sorteios seguidos, quase só saíam 2 das 11 cartas
        BaralhoDeImprevistos baralho = BaralhoDeImprevistos.padrao();
        int n = baralho.getCartas().size();
        int[] vezes = new int[n];
        int total = 0;
        for (long semente = 0; semente < 300; semente++) {
            GeradorSplittable rng = new GeradorSplittable(semente + 1_000_003L);
            for (int i = 0; i < 40; i++) {
                Imprevisto carta = baralho.talvezSortear(rng);
                if (carta != null) {
                    vezes[baralho.getCartas().indexOf(carta)]++;
                    total++;
                }
            }
        }
        assertEquals(BaralhoDeImprevistos.CHANCE_POR_ASSEMBLEIA, total / (300.0 * 40), 0.02);
        for (int v : vezes) {
            assertEquals(1.0 / n, v / (double) total, 0.03);
        }
    }

    @Test
    void cartasNaoMudamOGrupo() {
        // mesma semente do grupo, sementes diferentes para as cartas: a 1ª assembleia é igual
        Cenario c = Cenario.porId("carla");
        Partida a = Partida.comecar("a", c, ParametrosDoTcc.configuracao(c.getCotas(), c.getPrazo()),
                CatalogoDeRegras.m0(), new GeradorSplittable(5), new GeradorSplittable(1), BaralhoDeImprevistos.padrao(), 5);
        Partida b = Partida.comecar("b", c, ParametrosDoTcc.configuracao(c.getCotas(), c.getPrazo()),
                CatalogoDeRegras.m0(), new GeradorSplittable(5), new GeradorSplittable(2), BaralhoDeImprevistos.padrao(), 5);
        RodadaJogada ra = a.esperar();
        RodadaJogada rb = b.esperar();
        assertEquals(ra.getResultado().getSaldo(), rb.getResultado().getSaldo());
        assertEquals(ra.getResultado().getContemplacoesPorLance(), rb.getResultado().getContemplacoesPorLance());
    }

    @Test
    void termometroDoLance() {
        Partida p = nova("carla", "M0", 8);
        assertEquals(ChanceDeVencer.SEM_DADOS, p.reguaDeLances().avaliar(0.10));
        for (int i = 0; i < 6 && !p.terminou(); i++) {
            p.esperar();
        }
        ReguaDeLances regua = p.reguaDeLances();
        if (regua.getAmostras() > 0) {
            assertTrue(regua.getMediana() <= regua.getMaximo());
            assertEquals(ChanceDeVencer.ALTA, regua.avaliar(regua.getMaximo()));
            assertEquals(ChanceDeVencer.BAIXA, regua.avaliar(0.0));
        }
    }

    @Test
    void reguaComValoresConhecidos() {
        ReguaDeLances r = ReguaDeLances.dos(java.util.Arrays.asList(0.10, 0.20, 0.12));
        assertEquals(0.12, r.getMediana(), 1e-12);
        assertEquals(0.20, r.getMaximo(), 1e-12);
        assertEquals(ChanceDeVencer.BAIXA, r.avaliar(0.11));
        assertEquals(ChanceDeVencer.MEDIA, r.avaliar(0.15));
        assertEquals(ChanceDeVencer.ALTA, r.avaliar(0.20));
    }

    @Test
    void modoReguladorTrocaARegra() {
        Partida p = nova("ana", "M0", 4);
        p.esperar();
        p.trocarRegra(CatalogoDeRegras.m3());
        assertEquals("M3", p.getGrupo().getRegra().getNome());
    }
}
