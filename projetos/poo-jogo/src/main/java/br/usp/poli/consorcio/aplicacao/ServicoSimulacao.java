package br.usp.poli.consorcio.aplicacao;

import br.usp.poli.consorcio.aplicacao.porta.entrada.CompararRegras;
import br.usp.poli.consorcio.aplicacao.porta.entrada.SimularGrupo;
import br.usp.poli.consorcio.dominio.aleatorio.FabricaDeGeradores;
import br.usp.poli.consorcio.dominio.assembleia.CatalogoDeRegras;
import br.usp.poli.consorcio.dominio.assembleia.RegraContemplacao;
import br.usp.poli.consorcio.dominio.grupo.ConfiguracaoGrupo;
import br.usp.poli.consorcio.partida.Cenario;
import br.usp.poli.consorcio.pesquisa.ComparacaoDeRegra;
import br.usp.poli.consorcio.pesquisa.EsquemaDocking;
import br.usp.poli.consorcio.pesquisa.Momentos;
import br.usp.poli.consorcio.pesquisa.ParametrosDoTcc;
import br.usp.poli.consorcio.pesquisa.ResultadoSimulacao;
import br.usp.poli.consorcio.pesquisa.Simulacao;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Os casos de uso de simulação: docking com o TCC e comparação de regras (modo regulador). */
public class ServicoSimulacao implements SimularGrupo, CompararRegras {

    private final FabricaDeGeradores geradores;

    public ServicoSimulacao(FabricaDeGeradores geradores) {
        this.geradores = geradores;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> simular(Map<String, Object> entrada, boolean comSeries) {
        Map<String, Object> parametros = (Map<String, Object>) entrada.getOrDefault("parametros", new LinkedHashMap<>());
        ConfiguracaoGrupo configuracao = EsquemaDocking.configuracaoDe(parametros);
        String mecanismo = String.valueOf(entrada.getOrDefault("mecanismo", "M0"));
        double beta = ((Number) entrada.getOrDefault("beta", 1.0)).doubleValue();
        RegraContemplacao regra = EsquemaDocking.regraDe(mecanismo, beta);
        Object h = entrada.get("horizonte");
        Integer horizonte = h == null ? null : ((Number) h).intValue();

        List<Long> sementes = new ArrayList<>();
        Object lista = entrada.get("sementes");
        if (lista == null) {
            sementes.add(0L);
        } else {
            for (Object s : (List<Object>) lista) {
                sementes.add(((Number) s).longValue());
            }
        }

        List<Map<String, Object>> porSemente = new ArrayList<>();
        for (long semente : sementes) {
            ResultadoSimulacao r = Simulacao.rodar(configuracao, regra, geradores.criar(semente), semente, horizonte);
            porSemente.add(Momentos.calcular(r, comSeries));
        }

        Map<String, Object> eco = new LinkedHashMap<>(entrada);
        eco.put("parametros", EsquemaDocking.parametrosDe(configuracao));
        eco.put("versao", EsquemaDocking.VERSAO);

        Map<String, Object> saida = new LinkedHashMap<>();
        saida.put("versao", EsquemaDocking.VERSAO);
        saida.put("implementacao", "java");
        saida.put("entrada", eco);
        saida.put("por_semente", porSemente);
        saida.put("agregado", Momentos.agregar(porSemente));
        return saida;
    }

    @Override
    public List<ComparacaoDeRegra> comparar(String idCenario, int replicas) {
        Cenario cenario = Cenario.porId(idCenario);
        ConfiguracaoGrupo configuracao = ParametrosDoTcc.configuracao(cenario.getCotas(), cenario.getPrazo());
        List<ComparacaoDeRegra> tabela = new ArrayList<>();
        for (RegraContemplacao regra : CatalogoDeRegras.todas()) {
            List<ResultadoSimulacao> resultados = new ArrayList<>();
            for (long semente = 0; semente < replicas; semente++) {
                // mesmas sementes em todas as regras: a diferença vem da regra, não da sorte
                resultados.add(Simulacao.rodar(configuracao, regra, geradores.criar(semente), semente, null));
            }
            tabela.add(ComparacaoDeRegra.resumir(regra, resultados));
        }
        return tabela;
    }
}
