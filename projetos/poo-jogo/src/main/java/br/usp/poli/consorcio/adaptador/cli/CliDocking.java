package br.usp.poli.consorcio.adaptador.cli;

import br.usp.poli.consorcio.aplicacao.porta.entrada.SimularGrupo;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.io.IOException;
import java.util.Map;

/**
 * Adaptador de entrada: a linha de comando do docking. Lê o JSON {@code docking-1}, chama o
 * caso de uso {@link SimularGrupo} e grava a saída no mesmo formato que
 * {@code src/sim/docking.py}.
 *
 * <pre>
 *   java -jar consorcio-jogo.jar docking entrada.json saida.json [--series]
 * </pre>
 */
public class CliDocking {

    private final SimularGrupo simularGrupo;
    private final ObjectMapper json = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

    public CliDocking(SimularGrupo simularGrupo) {
        this.simularGrupo = simularGrupo;
    }

    public void executar(String[] argumentos) throws IOException {
        if (argumentos.length < 2) {
            System.err.println("Uso: docking entrada.json saida.json [--series]");
            System.exit(2);
        }
        File entrada = new File(argumentos[0]);
        File saida = new File(argumentos[1]);
        boolean series = argumentos.length > 2 && argumentos[2].equals("--series");
        Map<String, Object> resultado = rodar(json.readValue(entrada, new TypeReference<Map<String, Object>>() { }), series);
        json.writeValue(saida, resultado);
        System.out.println("Docking gravado em " + saida.getPath());
    }

    /** Separado de {@link #executar} para o teste rodar sem arquivo. */
    public Map<String, Object> rodar(Map<String, Object> entrada, boolean series) {
        return simularGrupo.simular(entrada, series);
    }
}
