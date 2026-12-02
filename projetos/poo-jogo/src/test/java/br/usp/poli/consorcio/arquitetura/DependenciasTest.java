package br.usp.poli.consorcio.arquitetura;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A regra de dependência, verificada lendo os {@code import} do código-fonte: as setas só
 * apontam para dentro.
 *
 * <pre>
 *   adaptador → aplicacao → (partida, pesquisa) → dominio
 * </pre>
 *
 * O domínio não importa nada do projeto fora dele, nem biblioteca de terceiros. (É a versão
 * simples do que o ArchUnit faria.)
 */
class DependenciasTest {

    private static final Path FONTES = Paths.get("src", "main", "java", "br", "usp", "poli", "consorcio");
    private static final String BASE = "import br.usp.poli.consorcio.";

    @Test
    void dominioNaoDependeDeNadaDeFora() throws IOException {
        verificar("dominio", "aplicacao", "adaptador", "partida", "pesquisa");
        List<String> violacoes = procurar("dominio", "import com.", "import org.");
        assertTrue(violacoes.isEmpty(), "domínio importa biblioteca: " + violacoes);
    }

    @Test
    void contextosNaoDependemDaAplicacaoNemDosAdaptadores() throws IOException {
        verificar("partida", "aplicacao", "adaptador", "pesquisa");
        verificar("pesquisa", "aplicacao", "adaptador", "partida");
    }

    @Test
    void aplicacaoNaoDependeDosAdaptadores() throws IOException {
        verificar("aplicacao", "adaptador");
    }

    private void verificar(String pacote, String... proibidos) throws IOException {
        String[] imports = new String[proibidos.length];
        for (int i = 0; i < proibidos.length; i++) {
            imports[i] = BASE + proibidos[i] + ".";
        }
        List<String> violacoes = procurar(pacote, imports);
        assertTrue(violacoes.isEmpty(), pacote + " depende de camada externa: " + violacoes);
    }

    private List<String> procurar(String pacote, String... trechos) throws IOException {
        List<String> violacoes = new ArrayList<>();
        List<Path> arquivos = new ArrayList<>();
        try (Stream<Path> caminhos = Files.walk(FONTES.resolve(pacote))) {
            caminhos.filter(p -> p.toString().endsWith(".java")).forEach(arquivos::add);
        }
        assertTrue(!arquivos.isEmpty(), "nenhum arquivo em " + pacote);
        for (Path arquivo : arquivos) {
            for (String linha : Files.readAllLines(arquivo, StandardCharsets.UTF_8)) {
                for (String trecho : trechos) {
                    if (linha.startsWith(trecho)) {
                        violacoes.add(arquivo.getFileName() + ": " + linha);
                    }
                }
            }
        }
        return violacoes;
    }
}
