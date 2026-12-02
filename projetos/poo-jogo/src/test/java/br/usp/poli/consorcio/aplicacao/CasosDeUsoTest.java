package br.usp.poli.consorcio.aplicacao;

import br.usp.poli.consorcio.adaptador.aleatorio.GeradorSplittable;
import br.usp.poli.consorcio.adaptador.cli.CliDocking;
import br.usp.poli.consorcio.adaptador.memoria.RepositorioPartidaEmMemoria;
import br.usp.poli.consorcio.dominio.evento.AssembleiaRealizada;
import br.usp.poli.consorcio.dominio.evento.EventoDominio;
import br.usp.poli.consorcio.partida.Partida;
import br.usp.poli.consorcio.pesquisa.ComparacaoDeRegra;
import br.usp.poli.consorcio.pesquisa.EsquemaDocking;
import br.usp.poli.consorcio.pesquisa.Momentos;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Casos de uso de ponta a ponta, com os adaptadores de memória. */
class CasosDeUsoTest {

    @Test
    void partidaPeloServicoPublicaEventos() {
        List<EventoDominio> publicados = new ArrayList<>();
        ServicoPartida servico = new ServicoPartida(new RepositorioPartidaEmMemoria(), publicados::add,
                GeradorSplittable.fabrica());
        Partida p = servico.iniciar("carla", "M0", 9L);
        servico.jogar(p.getId(), 0, 0);
        assertTrue(publicados.get(publicados.size() - 1) instanceof AssembleiaRealizada);
        assertEquals(1, servico.buscar(p.getId()).getGrupo().getAssembleiasRealizadas());
        assertThrows(IllegalArgumentException.class, () -> servico.buscar("nao-existe"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void dockingDevolveOFormatoDoPython() {
        Map<String, Object> parametros = new LinkedHashMap<>();
        parametros.put("N", 120);
        parametros.put("T", 60);
        parametros.put("h", 0.005);
        Map<String, Object> entrada = new LinkedHashMap<>();
        entrada.put("versao", "docking-1");
        entrada.put("parametros", parametros);
        entrada.put("mecanismo", "M2");
        entrada.put("sementes", Arrays.asList(0, 1, 2));

        Map<String, Object> saida = new CliDocking(new ServicoSimulacao(GeradorSplittable.fabrica())).rodar(entrada, true);
        assertEquals("docking-1", saida.get("versao"));
        assertEquals("java", saida.get("implementacao"));
        List<Map<String, Object>> porSemente = (List<Map<String, Object>>) saida.get("por_semente");
        assertEquals(3, porSemente.size());
        for (Map<String, Object> linha : porSemente) {
            for (String momento : Momentos.NOMES) {
                assertTrue(linha.containsKey(momento), "falta " + momento);
            }
            double entradas = ((Number) linha.get("entradas")).doubleValue();
            double saidas = ((Number) linha.get("saidas")).doubleValue();
            double saldo = ((Number) linha.get("saldo_final")).doubleValue();
            assertEquals(entradas, saidas + saldo, 1e-9);
            assertNotNull(linha.get("series"));
        }
        Map<String, Object> agregado = (Map<String, Object>) saida.get("agregado");
        assertEquals(3, ((Map<String, Object>) agregado.get("frac_lance")).get("n"));
        Map<String, Object> eco = (Map<String, Object>) ((Map<String, Object>) saida.get("entrada")).get("parametros");
        assertEquals(EsquemaDocking.CAMPOS.size() - 5, eco.size()); // sem gamma_* e mist_*, que não foram portados
    }

    @Test
    void dockingRecusaParametroDesconhecidoEFormaNaoPortada() {
        Map<String, Object> p = new LinkedHashMap<>();
        p.put("N_errado", 10);
        assertThrows(IllegalArgumentException.class, () -> EsquemaDocking.configuracaoDe(p));
        Map<String, Object> g = new LinkedHashMap<>();
        g.put("theta_dist", "gamma");
        assertThrows(IllegalArgumentException.class, () -> EsquemaDocking.configuracaoDe(g));
    }

    @Test
    void comparacaoTrazAsCincoRegras() {
        List<ComparacaoDeRegra> tabela = new ServicoSimulacao(GeradorSplittable.fabrica()).comparar("ana", 3);
        assertEquals(5, tabela.size());
        assertEquals("M0", tabela.get(0).getRegra());
        for (ComparacaoDeRegra c : tabela) {
            assertTrue(c.getEsperaMedia() > 0);
        }
    }
}
