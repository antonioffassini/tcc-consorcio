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
                CatalogoDeRegras.porNome(regra), new GeradorSplittable(semente), semente);
    }

    @Test
    void partidaSoEsperandoTerminaEOCaixaSoCresce() {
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
        assertEquals(c.getCaixaInicial() + naoContemplado * c.getSobraMensal(), p.getCaixa(), 1e-6);
        assertEquals(naoContemplado * c.getAluguelMensal(), p.getAluguelPago(), 1e-6);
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
            double esperado = c.getCaixaInicial() + naoContemplado * c.getSobraMensal() - p.getLancesPagos();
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
    void modoReguladorTrocaARegra() {
        Partida p = nova("ana", "M0", 4);
        p.esperar();
        p.trocarRegra(CatalogoDeRegras.m3());
        assertEquals("M3", p.getGrupo().getRegra().getNome());
    }
}
