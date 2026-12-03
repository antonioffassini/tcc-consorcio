package br.usp.poli.consorcio.dominio.grupo;

import br.usp.poli.consorcio.adaptador.aleatorio.GeradorSplittable;
import br.usp.poli.consorcio.dominio.aleatorio.GeradorAleatorio;
import br.usp.poli.consorcio.dominio.assembleia.CatalogoDeRegras;
import br.usp.poli.consorcio.dominio.assembleia.RegraContemplacao;
import br.usp.poli.consorcio.dominio.comportamento.PoliticaLance;
import br.usp.poli.consorcio.dominio.evento.CotaContemplada;
import br.usp.poli.consorcio.dominio.evento.EventoDominio;
import br.usp.poli.consorcio.dominio.evento.Finalidade;
import br.usp.poli.consorcio.dominio.valor.Valor;
import br.usp.poli.consorcio.pesquisa.ParametrosDoTcc;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Casos de resposta conhecida do TCC e invariantes do agregado. */
class GrupoTest {

    /** Grupo sem lance e sem inadimplência, com N = T: arrecada exatamente uma carta por mês. */
    private ConfiguracaoGrupo semLanceNemInadimplencia(int n) {
        return new ConstrutorDeConfiguracao().cotas(n).prazo(n).politicaDeLance(0, 0, 0).construir();
    }

    @Test
    void esperaMediaEhTMaisUmSobreDois() {
        int t = 40;
        ConfiguracaoGrupo cfg = semLanceNemInadimplencia(t);
        GeradorAleatorio rng = new GeradorSplittable(3);
        Grupo grupo = Grupo.constituir("G", cfg, CatalogoDeRegras.m0(), rng);
        PoliticaLance politica = cfg.criarPoliticaDeLanceDosBots();
        for (int a = 1; a <= t; a++) {
            ResultadoAssembleia r = grupo.realizarAssembleia(politica, rng);
            assertEquals(1, r.getContemplacoesPorSorteio(), "uma carta por mês na assembleia " + a);
            assertEquals(0, r.getContemplacoesPorLance());
        }
        double soma = 0;
        for (Cota cota : grupo.getCotas()) {
            assertTrue(cota.foiContemplada(), "todo mundo em dia é contemplado");
            soma += cota.espera();
        }
        assertEquals((t + 1) / 2.0, soma / t, 1e-12);
    }

    @Test
    void sorteioVemAntesDoLance_I4() {
        // 10 cotas, 10 meses: a arrecadação de cada mês é exatamente uma carta. Todo mundo
        // oferece 50%. Se o lance viesse antes, ele levaria; como o sorteio vem antes, não sobra nada.
        ConfiguracaoGrupo cfg = new ConstrutorDeConfiguracao().cotas(10).prazo(10)
                .liquidez(2, 5, 1.0).politicaDeLance(0.5, 0, 0).construir();
        GeradorAleatorio rng = new GeradorSplittable(5);
        Grupo grupo = Grupo.constituir("G", cfg, CatalogoDeRegras.m0(), rng);
        ResultadoAssembleia r = grupo.realizarAssembleia(cfg.criarPoliticaDeLanceDosBots(), rng);
        assertEquals(1, r.getContemplacoesPorSorteio());
        assertEquals(0, r.getContemplacoesPorLance());
    }

    @Test
    void conservacaoERestricoesEmTodasAsRegras() {
        ConfiguracaoGrupo cfg = ParametrosDoTcc.configuracao(120, 60);
        for (RegraContemplacao regra : CatalogoDeRegras.todas()) {
            for (long semente = 0; semente < 5; semente++) {
                GeradorAleatorio rng = new GeradorSplittable(semente);
                Grupo grupo = Grupo.constituir("G", cfg, regra, rng);
                PoliticaLance politica = cfg.criarPoliticaDeLanceDosBots();
                while (!grupo.fezTodasAsAssembleias()) {
                    ResultadoAssembleia r = grupo.realizarAssembleia(politica, rng);
                    assertTrue(r.getSaldo().emFracao() >= -Valor.EPS, "I1 em " + regra.getNome());
                    assertTrue(grupo.vagasComVinculo() <= cfg.getCotas(), "vagas em " + regra.getNome());
                    for (EventoDominio e : r.getEventos()) {
                        if (e instanceof CotaContemplada) {
                            CotaContemplada c = (CotaContemplada) e;
                            if (c.getFinalidade() == Finalidade.RESTITUICAO) {
                                double pago = grupo.getCota(c.getCota()).getPago().emFracao();
                                assertTrue(c.getPagoPeloFundo().emFracao() <= pago + Valor.EPS, "I8");
                            }
                        }
                    }
                }
                grupo.encerrar();
                assertTrue(grupo.conservacaoFecha(), "I2 em " + regra.getNome() + ", semente " + semente);
                assertTrue(grupo.getSaldo().emFracao() >= -Valor.EPS);
            }
        }
    }

    @Test
    void rankingDosLancesBateComAApuracao() {
        ConfiguracaoGrupo cfg = ParametrosDoTcc.configuracao(120, 60);
        GeradorAleatorio rng = new GeradorSplittable(4);
        Grupo grupo = Grupo.constituir("G", cfg, CatalogoDeRegras.m0(), rng);
        PoliticaLance politica = cfg.criarPoliticaDeLanceDosBots();
        for (int i = 0; i < 20; i++) {
            ResultadoAssembleia r = grupo.realizarAssembleia(politica, rng);
            int vencedores = 0;
            double anterior = Double.POSITIVE_INFINITY;
            for (OfertaApurada o : r.getOfertas()) {
                assertTrue(o.total() <= anterior, "ranking em ordem decrescente");
                anterior = o.total();
                if (o.isVenceu()) {
                    vencedores++;
                    assertTrue(o.total() >= r.getMaiorLancePerdedor().emFracao() - Valor.EPS,
                            "no pay-as-bid, quem vence ofertou pelo menos o maior perdedor");
                }
            }
            assertEquals(r.getContemplacoesPorLance(), vencedores);
        }
    }

    @Test
    void mesmaSementeMesmoGrupo() {
        ConfiguracaoGrupo cfg = ParametrosDoTcc.configuracao(100, 50);
        double[] saldos = new double[2];
        for (int i = 0; i < 2; i++) {
            GeradorAleatorio rng = new GeradorSplittable(42);
            Grupo grupo = Grupo.constituir("G", cfg, CatalogoDeRegras.m0(), rng);
            while (!grupo.fezTodasAsAssembleias()) {
                grupo.realizarAssembleia(cfg.criarPoliticaDeLanceDosBots(), rng);
            }
            saldos[i] = grupo.getEntradas().emFracao();
        }
        assertEquals(saldos[0], saldos[1], 0.0);
    }

    @Test
    void naoPassaDoPrazoNemEncerraAntes() {
        ConfiguracaoGrupo cfg = semLanceNemInadimplencia(3);
        GeradorAleatorio rng = new GeradorSplittable(1);
        Grupo grupo = Grupo.constituir("G", cfg, CatalogoDeRegras.m0(), rng);
        assertThrows(RegraDeNegocioViolada.class, grupo::encerrar);
        for (int i = 0; i < 3; i++) {
            grupo.realizarAssembleia(cfg.criarPoliticaDeLanceDosBots(), rng);
        }
        assertThrows(RegraDeNegocioViolada.class,
                () -> grupo.realizarAssembleia(cfg.criarPoliticaDeLanceDosBots(), rng));
        grupo.encerrar();
        assertThrows(RegraDeNegocioViolada.class, grupo::encerrar);
    }

    @Test
    void configuracaoInvalidaNaoExiste() {
        assertThrows(IllegalArgumentException.class, () -> new ConstrutorDeConfiguracao().cotas(0).construir());
        assertThrows(IllegalArgumentException.class, () -> new ConstrutorDeConfiguracao().riscoMensal(1.5).construir());
    }
}
