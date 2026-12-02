package br.usp.poli.consorcio.adaptador.web;

import br.usp.poli.consorcio.aplicacao.porta.entrada.CompararRegras;
import br.usp.poli.consorcio.aplicacao.porta.entrada.ConsultarPartida;
import br.usp.poli.consorcio.aplicacao.porta.entrada.IniciarPartida;
import br.usp.poli.consorcio.aplicacao.porta.entrada.JogarAssembleia;
import br.usp.poli.consorcio.aplicacao.porta.entrada.TrocarRegra;
import br.usp.poli.consorcio.dominio.assembleia.CatalogoDeRegras;
import br.usp.poli.consorcio.dominio.assembleia.RegraContemplacao;
import br.usp.poli.consorcio.partida.Cenario;
import br.usp.poli.consorcio.partida.JogadaInvalida;
import br.usp.poli.consorcio.partida.Partida;
import br.usp.poli.consorcio.pesquisa.ComparacaoDeRegra;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Adaptador de entrada: o jogo na web. Usa o servidor HTTP que já vem no JDK
 * ({@code com.sun.net.httpserver}), sem framework, e serve a página em
 * {@code src/main/resources/web/}.
 *
 * <pre>
 *   GET  /api/cenarios                    personagens
 *   GET  /api/regras                      regras M0 a M4
 *   POST /api/partidas                    {cenario, regra, semente?} → partida
 *   GET  /api/partidas/{id}               partida
 *   POST /api/partidas/{id}/assembleia    {lanceLivre, lanceEmbutido} (em %) → partida
 *   POST /api/partidas/{id}/regra         {regra} → partida (modo regulador)
 *   POST /api/comparar                    {cenario, replicas?} → tabela das regras
 * </pre>
 */
public class ServidorWeb {

    private final IniciarPartida iniciarPartida;
    private final JogarAssembleia jogarAssembleia;
    private final TrocarRegra trocarRegra;
    private final ConsultarPartida consultarPartida;
    private final CompararRegras compararRegras;
    private final ObjectMapper json = new ObjectMapper();

    public ServidorWeb(IniciarPartida iniciarPartida, JogarAssembleia jogarAssembleia, TrocarRegra trocarRegra,
                       ConsultarPartida consultarPartida, CompararRegras compararRegras) {
        this.iniciarPartida = iniciarPartida;
        this.jogarAssembleia = jogarAssembleia;
        this.trocarRegra = trocarRegra;
        this.consultarPartida = consultarPartida;
        this.compararRegras = compararRegras;
    }

    public void iniciar(int porta) throws IOException {
        HttpServer servidor = HttpServer.create(new InetSocketAddress(porta), 0);
        servidor.createContext("/api/", this::tratarApi);
        servidor.createContext("/", this::tratarArquivo);
        servidor.start();
        System.out.println("Jogo no ar: http://localhost:" + porta);
    }

    // ------------------------------------------------------------------ API

    private void tratarApi(HttpExchange troca) throws IOException {
        try {
            String metodo = troca.getRequestMethod();
            String[] partes = troca.getRequestURI().getPath().split("/"); // "", "api", ...
            Object resposta = rotear(metodo, partes, troca);
            responderJson(troca, 200, resposta);
        } catch (JogadaInvalida | IllegalArgumentException e) {
            responderJson(troca, 400, erro(e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            responderJson(troca, 500, erro("Erro interno: " + e.getMessage()));
        }
    }

    private Object rotear(String metodo, String[] partes, HttpExchange troca) throws IOException {
        String recurso = partes.length > 2 ? partes[2] : "";

        if (metodo.equals("GET") && recurso.equals("cenarios")) {
            return cenarios();
        }
        if (metodo.equals("GET") && recurso.equals("regras")) {
            return regras();
        }
        if (metodo.equals("POST") && recurso.equals("comparar")) {
            Map<String, Object> corpo = lerCorpo(troca);
            int replicas = numero(corpo, "replicas", 20).intValue();
            List<Map<String, Object>> tabela = new ArrayList<>();
            for (ComparacaoDeRegra c : compararRegras.comparar(texto(corpo, "cenario", "ana"), Math.min(replicas, 100))) {
                tabela.add(VisaoDaPartida.comparacao(c));
            }
            return tabela;
        }
        if (recurso.equals("partidas")) {
            if (partes.length == 3 && metodo.equals("POST")) {
                Map<String, Object> corpo = lerCorpo(troca);
                Number semente = numero(corpo, "semente", null);
                Partida p = iniciarPartida.iniciar(texto(corpo, "cenario", "ana"), texto(corpo, "regra", "M0"),
                        semente == null ? null : semente.longValue());
                return VisaoDaPartida.de(p);
            }
            if (partes.length == 4 && metodo.equals("GET")) {
                return VisaoDaPartida.de(consultarPartida.buscar(partes[3]));
            }
            if (partes.length == 5 && metodo.equals("POST") && partes[4].equals("assembleia")) {
                Map<String, Object> corpo = lerCorpo(troca);
                jogarAssembleia.jogar(partes[3], numero(corpo, "lanceLivre", 0).doubleValue(),
                        numero(corpo, "lanceEmbutido", 0).doubleValue());
                return VisaoDaPartida.de(consultarPartida.buscar(partes[3]));
            }
            if (partes.length == 5 && metodo.equals("POST") && partes[4].equals("regra")) {
                Map<String, Object> corpo = lerCorpo(troca);
                trocarRegra.trocarRegra(partes[3], texto(corpo, "regra", "M0"));
                return VisaoDaPartida.de(consultarPartida.buscar(partes[3]));
            }
        }
        throw new IllegalArgumentException("Rota desconhecida: " + metodo + " " + troca.getRequestURI().getPath());
    }

    private List<Map<String, Object>> cenarios() {
        List<Map<String, Object>> lista = new ArrayList<>();
        for (Cenario c : Cenario.catalogo()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", c.getId());
            m.put("personagem", c.getPersonagem());
            m.put("historia", c.getHistoria());
            m.put("valorDaCarta", c.getValorDaCarta());
            m.put("caixaInicial", c.getCaixaInicial());
            m.put("prazoDeUrgencia", c.getPrazoDeUrgencia());
            lista.add(m);
        }
        return lista;
    }

    private List<Map<String, Object>> regras() {
        List<Map<String, Object>> lista = new ArrayList<>();
        for (RegraContemplacao r : CatalogoDeRegras.todas()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("nome", r.getNome());
            m.put("explicacao", r.getExplicacao());
            m.put("tecnica", r.descricaoTecnica());
            lista.add(m);
        }
        return lista;
    }

    // ------------------------------------------------------------------ arquivos da página

    private void tratarArquivo(HttpExchange troca) throws IOException {
        String caminho = troca.getRequestURI().getPath();
        if (caminho.equals("/")) {
            caminho = "/index.html";
        }
        if (caminho.contains("..")) {
            responder(troca, 404, "text/plain", "não encontrado".getBytes(StandardCharsets.UTF_8));
            return;
        }
        InputStream arquivo = getClass().getResourceAsStream("/web" + caminho);
        if (arquivo == null) {
            responder(troca, 404, "text/plain", "não encontrado".getBytes(StandardCharsets.UTF_8));
            return;
        }
        byte[] bytes;
        try {
            bytes = arquivo.readAllBytes();
        } finally {
            arquivo.close();
        }
        responder(troca, 200, tipo(caminho), bytes);
    }

    private static String tipo(String caminho) {
        if (caminho.endsWith(".html")) return "text/html; charset=utf-8";
        if (caminho.endsWith(".css")) return "text/css; charset=utf-8";
        if (caminho.endsWith(".js")) return "application/javascript; charset=utf-8";
        return "application/octet-stream";
    }

    // ------------------------------------------------------------------ utilitários

    private Map<String, Object> lerCorpo(HttpExchange troca) throws IOException {
        byte[] bytes = troca.getRequestBody().readAllBytes();
        if (bytes.length == 0) {
            return new LinkedHashMap<>();
        }
        return json.readValue(bytes, new TypeReference<Map<String, Object>>() { });
    }

    private void responderJson(HttpExchange troca, int status, Object corpo) throws IOException {
        responder(troca, status, "application/json; charset=utf-8", json.writeValueAsBytes(corpo));
    }

    private static void responder(HttpExchange troca, int status, String tipo, byte[] corpo) throws IOException {
        troca.getResponseHeaders().set("Content-Type", tipo);
        troca.sendResponseHeaders(status, corpo.length);
        OutputStream saida = troca.getResponseBody();
        saida.write(corpo);
        saida.close();
    }

    private static Map<String, Object> erro(String mensagem) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("erro", mensagem);
        return m;
    }

    private static Number numero(Map<String, Object> corpo, String chave, Number padrao) {
        Object v = corpo.get(chave);
        if (v == null || v.toString().isEmpty()) {
            return padrao;
        }
        if (v instanceof Number) {
            return (Number) v;
        }
        return Double.parseDouble(v.toString().replace(',', '.'));
    }

    private static String texto(Map<String, Object> corpo, String chave, String padrao) {
        Object v = corpo.get(chave);
        return v == null ? padrao : v.toString();
    }
}
