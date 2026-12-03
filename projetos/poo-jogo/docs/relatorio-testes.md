---
title: "Relatório de testes de software"
subtitle: "Consórcio: espera ou lance? — Laboratório de Programação Orientada a Objetos, Escola Politécnica da USP"
author: "Pedro Freitas Fassini e Antônio Freitas Fassini"
date: "Dezembro de 2026"
---

# 1 Introdução

O jogo é construído sobre um simulador do mecanismo de contemplação, e o valor pedagógico do jogo depende de esse simulador estar correto: uma regra de assembleia implementada de forma errada ensinaria o jogador de forma errada. Por isso, a estratégia de testes concentrou o esforço no núcleo do domínio e nas regras que a Lei 11.795/2008 e a Resolução BCB 285/2023 impõem ao grupo de consórcio. Este relatório descreve a estratégia adotada, as ferramentas, o que foi coberto e o que ficou fora dos testes automatizados, e apresenta as evidências de execução.

# 2 Estratégia

A modelagem segundo o *Domain-Driven Design* orientou a estratégia de duas maneiras. A primeira é que o modelo de domínio do seminário enumera as invariantes do agregado `Grupo`, numeradas de I1 a I8: o saldo do fundo nunca é negativo (I1), as entradas menos as saídas igualam o saldo (I2), o número de vagas ocupadas não ultrapassa o número de cotas (I3), o sorteio precede o lance (I4), só concorre ao sorteio a cota não contemplada ou excluída (I5), só dá lance a cota não contemplada (I6), nenhuma cota é contemplada duas vezes (I7) e a cota excluída é restituída no máximo uma vez, com valor não superior ao que pagou (I8). Essas invariantes funcionaram como especificação dos testes, e cada uma tem ao menos um teste que a verifica. Vernon (2013) recomenda que o agregado seja desenhado em torno das invariantes do negócio, e testá-las diretamente é a forma mais objetiva de confirmar que o desenho as protege.

A segunda é que a arquitetura de portas e adaptadores permite testar o domínio sem servidor, sem banco de dados e sem aleatoriedade descontrolada. Cockburn (2005) apresenta essa possibilidade como um dos objetivos do padrão. Como o gerador de números aleatórios é uma porta (`GeradorAleatorio`), os testes podem usar uma semente fixa ou um gerador que devolve números escolhidos pelo teste, e o resultado de cada teste é reprodutível.

Os testes estão organizados em quatro níveis. Os testes unitários verificam objetos isolados: os objetos de valor, o `Fundo`, a `Cota` e cada regra de sorteio e de lance. Os testes de integração verificam o agregado `Grupo` executando assembleias completas com todas as suas partes, a `Partida` do contexto do jogo, os serviços de aplicação com os adaptadores em memória e o formato de troca com o TCC. Os testes de aceitação verificam casos cujo resultado é conhecido de antemão a partir do próprio domínio, como a espera média de (T + 1)/2 em um grupo sem lances nem inadimplência. Um teste de arquitetura verifica a regra de dependência entre as camadas.

Durante todo o desenvolvimento seguiu-se a regra de que, quando um teste falha, corrige-se o código e não o teste.

# 3 Ferramentas

Os testes foram escritos com JUnit 5 (Jupiter) e são executados pelo Maven Surefire, tanto localmente, com `mvn test`, quanto na construção da imagem publicada: o `Dockerfile` executa `mvn package`, que roda todos os testes antes de gerar o arquivo executável, de modo que uma versão com teste falho não é publicada. A cobertura é medida pelo JaCoCo, que gera o relatório em `target/site/jacoco/index.html`.

Para a aleatoriedade, os testes usam o adaptador de produção (`GeradorSplittable`) com sementes fixas, nos testes estatísticos, e o dublê `GeradorRoteirizado`, que devolve em sequência os números indicados pelo teste, nos testes que precisam controlar um sorteio específico. Para a verificação da equivalência com o simulador do TCC, usou-se o próprio simulador em Python como oráculo externo.

# 4 Casos de teste

O projeto tem 52 testes distribuídos em oito classes. A seguir, descreve-se o que cada classe verifica.

`dominio/valor/ObjetosDeValorTest` (7 testes) verifica a igualdade por valor, a imutabilidade, a rejeição de números não finitos e negativos e o uso da tolerância numérica nos objetos de valor.

`dominio/grupo/FundoECotaTest` (7 testes) verifica que o fundo recusa um débito maior que o saldo (I1) e conserva o dinheiro (I2), que a parcela é limitada ao saldo devedor, que uma cota não é contemplada duas vezes (I7), que o lance reduz o saldo devedor sem que o embutido conte como valor pago, e o ciclo completo de uma cota inadimplente que é excluída e depois restituída uma única vez (I8).

`dominio/grupo/GrupoTest` (7 testes) contém os testes de maior valor. O primeiro é um caso de resposta conhecida: em um grupo com N = T, sem lances e sem inadimplência, a arrecadação de cada mês é exatamente uma carta, de modo que ocorre exatamente uma contemplação por assembleia e a espera média é (T + 1)/2. O segundo verifica a invariante I4: com todos os participantes ofertando 50% e a arrecadação mensal igual a uma carta, o sorteio consome o recurso antes do lance, e nenhum lance vence. O terceiro executa grupos completos com os parâmetros calibrados do TCC, nas cinco regras de contemplação e em cinco sementes, e verifica a cada assembleia as invariantes I1, I3 e I8, e ao fim a I2. Os demais verificam que o ranking dos lances de cada assembleia é decrescente e coerente com o número de contemplações por lance, que a mesma semente produz o mesmo grupo, que o grupo não realiza assembleias além do prazo nem é encerrado antes dele, e que uma configuração inválida não pode ser construída.

`dominio/assembleia/RegrasDeLanceTest` (8 testes) verifica as regras de lance com valores calculados à mão, registrados nos comentários de cada teste. Na regra vigente, em que cada vencedor paga o próprio lance, verifica-se que vencem os maiores lances enquanto o saldo cobre, o desempate pelo menor número de cota, a ausência de vencedores sem saldo e o efeito do lance mínimo. Na regra de preço uniforme, verifica-se que todos os vencedores pagam o maior lance recusado, o caso com vários vencedores, o lance mínimo e o uso do dinheiro próprio antes do embutido.

`dominio/assembleia/SorteioTest` (4 testes) verifica que o sorteio uniforme, em cem mil sorteios entre cinco cotas, atribui a cada uma frequência de 20% com tolerância de um ponto percentual, além do cálculo dos pesos do sorteio ponderado, da escolha pelo peso acumulado, com o gerador roteirizado, e da escolha da faixa de risco pela idade do grupo.

`partida/PartidaTest` (12 testes) verifica o contexto do jogo. Em partidas completas, verifica que o caixa final é igual ao inicial somado às sobras mensais e ao efeito das cartas de imprevisto e subtraído dos lances pagos, que o caixa nunca fica negativo e que a cota do jogador nunca é excluída. Verifica também que o embutido reduz o crédito recebido, que jogadas inválidas são rejeitadas, que a contemplação por sorteio concede as medalhas correspondentes, que as cartas de imprevisto não alteram a sequência aleatória do grupo, que todas as cartas aparecem com frequência semelhante, e o termômetro de lances com valores conhecidos.

`aplicacao/CasosDeUsoTest` (4 testes) verifica os serviços de aplicação com os adaptadores em memória: a publicação dos eventos ao jogar uma assembleia, o formato `docking-1` com as mesmas chaves da implementação em Python e o fechamento entre entradas, saídas e saldo, a rejeição de parâmetros desconhecidos, e a comparação das cinco regras no modo regulador.

`arquitetura/DependenciasTest` (3 testes) lê as declarações `import` do código-fonte e verifica que o domínio não importa nenhuma outra camada nem biblioteca externa, que os contextos do jogo e da pesquisa não importam a aplicação nem os adaptadores, e que a aplicação não importa os adaptadores.

A Listagem 1 mostra o teste de resposta conhecida da espera média.

**Listagem 1 — Teste da espera média em grupo sem lance e sem inadimplência**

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

# 5 Defeito encontrado durante o desenvolvimento

Um defeito foi encontrado na execução manual do jogo e merece registro. Na primeira versão das cartas de imprevisto, o baralho sorteava um número para decidir se sairia uma carta e, em seguida, outro número para escolher qual. Em uma partida de teste, sete cartas sorteadas pertenciam a apenas dois dos onze tipos. A investigação mostrou que, com sementes pequenas e próximas, os primeiros números produzidos pelo gerador `SplittableRandom` do Java apresentavam correlação entre si, de modo que o primeiro sorteio influenciava o segundo. A correção passou a usar um único número para as duas decisões. Em seguida, escreveu-se o teste `PartidaTest.todasAsCartasSaemComChanceParecida`, que sorteia cartas em trezentas partidas e verifica que a chance de sair carta e a frequência de cada uma estão dentro da tolerância, para impedir que o defeito retorne.

# 6 Equivalência com o simulador do TCC

O núcleo do domínio é uma reimplementação, em Java, do simulador em Python do TCC. Para verificar a reimplementação, a mesma entrada no formato `docking-1` foi executada nos dois simuladores, com trinta sementes por caso, em quatro configurações: o protótipo, com N = 600, T = 200, risco mensal de 0,5% e regra vigente, e o modelo calibrado, com N = 300 e T = 150, sob as regras M0, M1 e M2. Para cada indicador produzido pelo simulador em Python (contemplações por sorteio e por lance, restituições, fração das contemplações por lance, média e desvio da espera, lances livres e embutidos, entradas, saídas, saldo final e número de cotas), compararam-se as médias das trinta réplicas de cada implementação. Nenhuma diferença ultrapassou dois erros-padrão, e a maior foi de 1,88. Como os geradores aleatórios das duas linguagens são diferentes, a comparação é entre distribuições, e não entre valores idênticos. Essa verificação foi feita manualmente durante o desenvolvimento e não integra o `mvn test`, porque depende do interpretador Python e da biblioteca NumPy.

# 7 O que ficou fora dos testes automatizados

O adaptador web (`ServidorWeb` e `VisaoDaPartida`) não tem teste automatizado. Ele foi verificado manualmente, chamando todas as rotas da API e conferindo os códigos de resposta e o conteúdo, e a interface foi verificada no navegador com partidas completas. A justificativa é que o adaptador apenas traduz requisições em chamadas aos casos de uso, que têm teste; um teste de API exigiria iniciar o servidor durante o teste. Pela mesma razão, o adaptador de terminal e a página em JavaScript não têm testes automatizados. Desempenho e concorrência não foram testados: uma partida é processada em milissegundos, e o repositório em memória é sincronizado, mas não houve teste de carga.

# 8 Evidências de execução

A evidência principal é o log da construção da aplicação no serviço Render, que executa `mvn package` e, portanto, todos os testes antes de publicar. A Figura 1 reproduz o trecho do log da construção publicada em 3 de dezembro de 2026 (versão `7adca06` do repositório): as oito classes de teste foram executadas, com 52 testes, nenhuma falha e nenhum erro.

**Figura 1 — Resumo da execução dos testes na construção publicada**

![](evidencias/render-tests-run-2026-12-03.png)

Fonte: log de deploy do serviço Render, 3 dez. 2026.

A cobertura foi medida pelo JaCoCo na mesma construção, e o resumo é impresso no log ao final do `mvn package`, como mostra a Figura 2. No conjunto do código, os testes executam 70,2% das instruções e 62,9% dos ramos; no pacote `dominio`, 83,6% das instruções e 75,4% dos ramos. A diferença é coerente com a estratégia da seção 2: o esforço de teste está concentrado no domínio, enquanto os adaptadores de entrada (servidor web, terminal), que não têm testes automatizados pelas razões da seção 7, reduzem a cobertura total.

**Figura 2 — Resumo da cobertura de testes na construção publicada**

![](evidencias/render-cobertura-2026-12-03.png)

Fonte: log de deploy do serviço Render, 3 dez. 2026.

O relatório completo do JaCoCo, por pacote e por classe, é obtido localmente com o script `scripts/gerar-evidencias.ps1` (ou `.sh`), que executa `mvn clean test` e copia para `docs/evidencias/` o log, os relatórios do Surefire e o relatório do JaCoCo.

Registra-se ainda que, durante o desenvolvimento, o repositório Maven Central não estava acessível no ambiente de trabalho. Nesse período, os testes foram executados com uma implementação mínima da API do JUnit escrita apenas para esse fim, fora do projeto; o registro dessa execução está em `docs/evidencias/execucao-preliminar-2026-12-01.txt`. Ele não substitui as evidências acima.

# Referências

COCKBURN, Alistair. *Hexagonal architecture*. 2005. Disponível em: https://alistair.cockburn.us/hexagonal-architecture/. Acesso em: 2 dez. 2026.

VERNON, Vaughn. *Implementing Domain-Driven Design*. [*S. l.*]: Addison-Wesley, 2013.
