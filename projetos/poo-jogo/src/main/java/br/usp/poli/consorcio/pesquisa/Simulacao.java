package br.usp.poli.consorcio.pesquisa;

import br.usp.poli.consorcio.dominio.aleatorio.GeradorAleatorio;
import br.usp.poli.consorcio.dominio.assembleia.RegraContemplacao;
import br.usp.poli.consorcio.dominio.comportamento.PoliticaLance;
import br.usp.poli.consorcio.dominio.grupo.ConfiguracaoGrupo;
import br.usp.poli.consorcio.dominio.grupo.Grupo;

/**
 * Roda um grupo inteiro só com consorciados simulados: é o equivalente a
 * {@code simula()} do motor Python, construído com o agregado do núcleo.
 */
public final class Simulacao {

    private Simulacao() {
    }

    /**
     * @param horizonte número de assembleias a rodar; {@code null} = vida inteira do grupo
     *        (e então o grupo é encerrado e os excluídos restituídos)
     */
    public static ResultadoSimulacao rodar(ConfiguracaoGrupo configuracao, RegraContemplacao regra,
                                           GeradorAleatorio rng, long semente, Integer horizonte) {
        int prazo = configuracao.getPrazo();
        int h = horizonte == null ? prazo : Math.min(prazo, horizonte);
        Grupo grupo = Grupo.constituir("SIM-" + semente, configuracao, regra, rng);
        PoliticaLance politica = configuracao.criarPoliticaDeLanceDosBots();
        ResultadoSimulacao resultado = new ResultadoSimulacao(semente, h);
        for (int i = 0; i < h; i++) {
            resultado.registrar(grupo.realizarAssembleia(politica, rng));
        }
        if (h == prazo) {
            grupo.encerrar();
        }
        resultado.concluir(grupo);
        return resultado;
    }
}
