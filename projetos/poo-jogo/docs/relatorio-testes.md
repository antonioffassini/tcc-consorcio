---
title: "Relatório de testes de software"
subtitle: "Consórcio: espera ou lance? — Laboratório de POO, EPUSP"
author: "Pedro Freitas Fassini e Antônio Freitas Fassini"
date: "01/12/2026"
---

# 1. Estratégia

O jogo é a "roupagem" de um simulador, e o que mais importa é o simulador estar certo: se a regra da assembleia estiver errada, o jogo ensina errado. Por isso a maior parte do esforço de teste está no núcleo do domínio, em três níveis:

| Nível | O que testa | Classes de teste |
|---|---|---|
| **Unitário** | um objeto isolado: objetos de valor, `Fundo`, `Cota`, cada regra de lance e de sorteio | `ObjetosDeValorTest`, `FundoECotaTest`, `RegrasDeLanceTest`, `SorteioTest` |
| **Integração** | o agregado `Grupo` rodando assembleias com todas as peças; a `Partida` inteira; os casos de uso com os adaptadores em memória; o formato de docking | `GrupoTest`, `PartidaTest`, `CasosDeUsoTest` |
| **Aceitação (resposta conhecida)** | casos em que o resultado certo se sabe de antemão, vindos do TCC: espera média (T + 1)/2, sorteio uniforme, sorteio antes do lance | `GrupoTest`, `SorteioTest` |
| **Arquitetura** | a regra de dependência entre camadas | `DependenciasTest` |

Dois princípios guiaram os testes:

1. **Invariantes, não só exemplos.** As invariantes do agregado (MODELO-DOMINIO.md, I1 a I8) são verificadas a cada assembleia em grupos completos, nas cinco regras de contemplação e em várias sementes (`GrupoTest.conservacaoERestricoesEmTodasAsRegras`).
2. **Se o teste falha, corrige-se o código, nunca o teste** (regra do projeto).

# 2. Ferramentas

| Ferramenta | Uso |
|---|---|
| JUnit 5 (Jupiter) 5.10 | escrita e execução dos testes |
| Maven Surefire 3.2 | execução no `mvn test` e no build do Docker (o deploy não sobe se um teste falhar) |
| JaCoCo 0.8.12 | cobertura de linhas e ramos (`target/site/jacoco/index.html`) |
| Dublê de teste `apoio/GeradorRoteirizado` | gerador aleatório que devolve números escolhidos pelo teste: permite testar o sorteio de forma determinística. Só é possível porque o domínio recebe o gerador por uma porta |
| Sementes fixas (`GeradorSplittable`) | testes estatísticos reprodutíveis |
| Simulador Python do TCC (`src/sim/docking.py`) | oráculo externo para o teste de equivalência (seção 5) |

# 3. Casos de teste

**45 testes em 8 classes.**

| Classe | Testes | O que verifica |
|---|---|---|
| `dominio/valor/ObjetosDeValorTest` | 7 | igualdade por valor, imutabilidade, recusa de `NaN` e de negativos, tolerância numérica |
| `dominio/grupo/FundoECotaTest` | 7 | I1 (fundo recusa débito acima do saldo), I2 (conservação), parcela limitada ao saldo, I7 (não contempla duas vezes), lance como antecipação (devedor cai, embutido não conta como pago), ciclo inadimplente → excluída → restituída e I8 |
| `dominio/grupo/GrupoTest` | 6 | **(T + 1)/2**: sem lance e sem inadimplência, com N = T, sai exatamente uma carta por mês e a espera média é (T + 1)/2; **I4**: todos ofertam 50%, a arrecadação é exatamente uma carta, e o sorteio leva o dinheiro antes do lance; **invariantes nas 5 regras × 5 sementes** com o modelo calibrado; mesma semente, mesmo grupo; não passa do prazo nem encerra antes; configuração inválida não existe |
| `dominio/assembleia/RegrasDeLanceTest` | 8 | pay-as-bid (maior vence enquanto o saldo cobre, desempate pelo menor número, sem saldo ninguém vence, lance mínimo); preço uniforme (todos pagam o primeiro lance recusado, vários vencedores, lance mínimo, dinheiro próprio antes do embutido). Valores calculados à mão nos comentários |
| `dominio/assembleia/SorteioTest` | 4 | sorteio uniforme: 100 mil sorteios entre 5 cotas, frequência de cada uma em 20% ± 1 ponto; peso do sorteio ponderado; escolha pelo acumulado com `GeradorRoteirizado`; faixas do risco por idade |
| `partida/PartidaTest` | 6 | partida inteira só esperando (caixa = inicial + sobras; aluguel = meses × aluguel; a cota do jogador nunca é excluída); com lance em M0, M2 e M3 (caixa = inicial + sobras − lances; nunca negativo); embutido reduz o crédito recebido; jogadas inválidas (lance maior que o caixa, embutido acima de 30%, negativo, placar antes do fim); não se joga depois do fim; troca de regra |
| `aplicacao/CasosDeUsoTest` | 4 | `ServicoPartida` com repositório em memória publica os eventos; `docking-1` devolve as chaves do Python e fecha entradas = saídas + saldo; recusa parâmetro desconhecido e forma de urgência não portada; modo regulador traz as 5 regras |
| `arquitetura/DependenciasTest` | 3 | o domínio não importa nada de fora (nem bibliotecas); os contextos não importam aplicação nem adaptadores; a aplicação não importa adaptadores |

Exemplo de teste de resposta conhecida (`GrupoTest`):

```java
@Test
void esperaMediaEhTMaisUmSobreDois() {
    int t = 40;
    ConfiguracaoGrupo cfg = semLanceNemInadimplencia(t);
    ...
    for (int a = 1; a <= t; a++) {
        ResultadoAssembleia r = grupo.realizarAssembleia(politica, rng);
        assertEquals(1, r.getContemplacoesPorSorteio(), "uma carta por mês na assembleia " + a);
    }
    ...
    assertEquals((t + 1) / 2.0, soma / t, 1e-12);
}
```

# 4. O que ficou fora do escopo dos testes automáticos

| Parte | Como foi verificada | Por que não automatizamos |
|---|---|---|
| `adaptador/web/ServidorWeb` e `VisaoDaPartida` (API HTTP) | manualmente: todas as rotas chamadas com `curl` (criar partida, jogar com lance válido e inválido, trocar regra, comparar regras), conferindo códigos 200 e 400 e o JSON | o adaptador só traduz; a lógica está nos casos de uso, que têm teste. Um teste de API exigiria subir o servidor no teste |
| Página (`index.html`, `app.js`) | manualmente, no navegador: partida completa, dicas, gráfico, placar, modo regulador | não há framework de teste de interface no projeto |
| `adaptador/terminal/JogoNoTerminal` | manualmente | entrada e saída de console |
| Desempenho e concorrência | não verificados | uma partida roda em milissegundos; o repositório em memória é `synchronized`, mas não há teste de carga |

# 5. Teste de equivalência com o simulador do TCC

O núcleo é um porte do simulador Python do TCC. Para verificar o porte, a mesma entrada no formato `docking-1` (exemplo em `exemplos/docking-entrada.json`) foi rodada nos dois lados, com 30 sementes por caso, em quatro configurações: a base do protótipo (N = 600, T = 200, risco mensal 0,5%, regra M0) e o modelo calibrado (N = 300, T = 150) sob M0, M1 e M2. Para cada indicador (contemplações por sorteio e por lance, restituições, fração por lance, espera média e desvio, lances livres e embutidos, entradas, saídas, saldo final, total de cotas), comparou-se a média das 30 réplicas Java com a das 30 Python.

**Resultado:** nenhuma diferença passou de 2 erros-padrão (a maior foi 1,88). Os geradores aleatórios são diferentes (PCG64 no numpy, `SplittableRandom` no Java), por isso a comparação é das distribuições, não número a número. Esse teste foi rodado à mão durante o desenvolvimento (30/11) e não faz parte do `mvn test`, porque depende do Python e do numpy.

# 6. Evidências de execução

**Evidência oficial (Maven):** gerada por `scripts/gerar-evidencias.ps1` (ou `.sh`), que roda `mvn clean test` e copia para `docs/evidencias/`:

- `mvn-test.log` — log completo do Maven, com o resumo `Tests run: 45, Failures: 0, Errors: 0, Skipped: 0`;
- `surefire/` — um relatório por classe de teste;
- `jacoco/index.html` — cobertura por pacote e por classe.

**Cobertura (JaCoCo):** [PREENCHER com os números de `docs/evidencias/jacoco/index.html` depois de rodar o script: cobertura de instruções e de ramos do total e do pacote `dominio`]

**Evidência preliminar:** `docs/evidencias/execucao-preliminar-2026-12-01.txt` — os mesmos 45 testes executados no ambiente de desenvolvimento, onde o repositório Maven Central estava inacessível. Ali as classes de teste foram compiladas contra uma implementação mínima da API do JUnit escrita só para isso, fora do projeto; resultado: 45 passaram, 0 falharam. Serve de registro, mas não substitui o log do Maven.
