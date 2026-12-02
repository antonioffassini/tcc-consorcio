---
title: "Consórcio: espera ou lance? — Documentação do projeto"
subtitle: "Laboratório de Programação Orientada a Objetos — Escola Politécnica da USP"
author: "Pedro Freitas Fassini e Antônio Freitas Fassini"
date: "01/12/2026"
---

# 1. Visão geral

**Consórcio: espera ou lance?** é um jogo educacional web sobre o mecanismo de contemplação do consórcio brasileiro: como o grupo decide, a cada mês, quem recebe a carta de crédito — por sorteio ou por lance. O jogador assume um personagem que quer comprar um imóvel, entra num grupo de 240 consorciados simulados e decide, assembleia a assembleia, se espera o sorteio ou antecipa parcelas para tentar sair na frente.

Formato escolhido entre as duas frentes do enunciado: **jogo educacional** (item 2.1). O jogo roda num servidor web (backend em Java, frontend em HTML/CSS/JavaScript) e também no terminal.

| Item | Onde está |
|---|---|
| Código-fonte | `projetos/poo-jogo/` (projeto Maven, Java 21) |
| Aplicação no servidor | URL na seção 6 |
| Diagramas UML | `docs/uml/` (classes: 3 diagramas; casos de uso: 1) |
| Relatórios | `docs/relatorio-boas-praticas`, `docs/catalogo-padroes`, `docs/relatorio-testes`, `docs/relatorio-conceitos-poo` (`.md` e `.pdf`) |

**Equipe:** Pedro Freitas Fassini e Antônio Freitas Fassini. O enunciado pede grupos de 4 a 5 integrantes; o grupo de dois foi autorizado pelo professor como exceção.

# 2. O problema socioeconômico

O consórcio é uma forma de compra parcelada coletiva, regulada pela Lei 11.795/2008 e pelo Banco Central (Resolução BCB 285/2023). Um grupo de pessoas paga parcelas mensais para um fundo comum; a cada mês, o dinheiro arrecadado compra algumas cartas de crédito, distribuídas por **sorteio** e por **lance** (quem antecipa mais parcelas tem prioridade). Não há juros, e por isso o consórcio é muito usado por famílias de renda média e baixa para comprar carro, moto ou imóvel.

O sistema é grande e está crescendo. Segundo a Associação Brasileira de Administradoras de Consórcios (ABAC), o país chegou a **13 milhões de participantes ativos em maio de 2026**, e só o segmento de imóveis tinha 2,88 milhões de participantes em fevereiro de 2026 (fontes no fim desta seção).

O problema que o jogo ataca é de **educação financeira**: quem entra num consórcio costuma não entender o mecanismo que decide quando vai receber o bem. Quatro mal-entendidos são comuns e têm custo real:

1. **"Lance é pagar a mais."** Não é: o lance antecipa parcelas e reduz o saldo devedor (Res. BCB 285, art. 12, parágrafo único). Quem não entende isso deixa de usar uma reserva que poderia encurtar a espera.
2. **"Quem tem dinheiro sempre fura a fila."** Em parte é verdade, e o jogo mostra o quanto: a espera depende da liquidez. Mas todo mundo que paga em dia acaba contemplado; o que está em jogo é *quando*.
3. **"Lance embutido é de graça."** O embutido sai da própria carta (art. 13): quem usa recebe um crédito menor.
4. **"Desistir não custa nada."** A cota excluída perde o bem e só recebe de volta o que pagou, quando for sorteada ou no fim do grupo (Lei 11.795, art. 30).

**Público-alvo:** pessoas que estão pensando em entrar num consórcio, estudantes de ensino médio e superior em atividades de educação financeira, e educadores que queiram discutir regras de alocação (o "modo regulador" compara a regra atual com quatro alternativas).

**Origem do conteúdo.** O comportamento dos 239 consorciados simulados não foi inventado para o jogo: vem do modelo calibrado com dados públicos do Banco Central no Trabalho de Conclusão de Curso dos autores (avaliação computacional do mecanismo de contemplação, EPUSP, orientação do Prof. Paulo Sergio Cugnasca). O jogo e o TCC compartilham o domínio, mas não o código (o TCC é em Python).

Fontes: ABAC, dado citado em "Participantes ativos de consórcios automotivos se aproximam de 10 milhões", Autodata, 26/06/2026; ABAC, dado citado em "Participantes ativos do consórcio crescem 12,6% no bimestre", Estado de Minas, mar. 2026. Lei 11.795/2008; Resolução BCB 285/2023.

# 3. Como o jogo ensina

| Mecânica | O que o jogador aprende |
|---|---|
| **Caixa e aluguel.** O caixa cresce com a sobra mensal; enquanto não é contemplado, o jogador paga aluguel (o placar desconta). | Esperar tem custo. |
| **Lance livre e embutido.** O livre sai do caixa só se vencer; o embutido sai da carta. Depois de vencer, a dica mostra o saldo devedor antes e depois e quantos meses a menos de parcela. | Lance é antecipação; embutido reduz o crédito. |
| **Ordem da assembleia.** Primeiro o sorteio, depois o lance com o que sobrou no fundo. | Quando o jogador é sorteado, o lance nem é usado; um lance alto só vence se o fundo tiver dinheiro. |
| **Três personagens.** Ana (pouco caixa, precisa em 3 anos), Bruno (muito caixa, precisa em 1 ano), Carla (meio-termo, 2 anos). | A mesma regra trata pessoas diferentes de forma diferente. |
| **Dicas por rodada** (`Professor`), ligadas ao que aconteceu: o menor lance vencedor, a falta de dinheiro para o sorteio, a restituição de um excluído. | Ligar o fato à regra da lei. |
| **Placar**: 1000 − 8 por assembleia até o bem + 400 se dentro do prazo + caixa guardado − embutido usado. | Equilibrar velocidade e liquidez. |
| **Modo regulador**: simula o mesmo grupo sob as regras M0 (vigente) a M4 e mostra quanto esperam os mais e os menos urgentes e líquidos. | Regras de alocação têm ganhadores e perdedores. |

# 4. Como executar

Requisitos: Java 21 e Maven 3.9.

```bash
cd projetos/poo-jogo
mvn test                                  # testes + relatório de cobertura (target/site/jacoco/index.html)
mvn package                               # gera target/consorcio-jogo.jar (roda os testes antes)
java -jar target/consorcio-jogo.jar       # jogo web em http://localhost:8080
java -jar target/consorcio-jogo.jar web 9000              # outra porta
java -jar target/consorcio-jogo.jar terminal              # jogo no terminal
java -jar target/consorcio-jogo.jar docking exemplos/docking-entrada.json saida.json   # simulação para o TCC
```

Para gerar as evidências de teste usadas no relatório de testes: `powershell -ExecutionPolicy Bypass -File scripts/gerar-evidencias.ps1` (Windows) ou `sh scripts/gerar-evidencias.sh`.

API do servidor (JSON), usada pela página:

| Método e rota | Faz |
|---|---|
| `GET /api/cenarios` | lista os personagens |
| `GET /api/regras` | lista as regras M0 a M4 |
| `POST /api/partidas` `{cenario, regra, semente?}` | começa uma partida |
| `GET /api/partidas/{id}` | estado da partida |
| `POST /api/partidas/{id}/assembleia` `{lanceLivre, lanceEmbutido}` (em %) | joga uma assembleia |
| `POST /api/partidas/{id}/regra` `{regra}` | troca a regra (modo regulador) |
| `POST /api/comparar` `{cenario, replicas}` | compara as cinco regras |

# 5. Arquitetura em uma página

O código segue **Domain-Driven Design** com **portas e adaptadores** (arquitetura hexagonal). As dependências só apontam para dentro:

```
adaptador (web, terminal, CLI, memória, log, gerador)
   → aplicacao (casos de uso e portas)
      → partida (contexto do jogo)   pesquisa (contexto do TCC)
         → dominio (núcleo: Grupo, Cota, Fundo, regras, eventos) — Java puro, sem bibliotecas
```

- **Núcleo (`dominio`).** O `Grupo` é a raiz do agregado: só ele mexe nas cotas e no fundo, e é ele que roda a assembleia na ordem da norma (arrecadação, sorteio, lance, sobra, inadimplência). As regras de contemplação são estratégias trocáveis (`RegraSorteio` + `RegraLance`); a situação da cota é um State.
- **Contexto Partida (`partida`).** O jogo: personagem, caixa em reais, aluguel, dicas, placar. Usa o núcleo como cliente.
- **Contexto Pesquisa (`pesquisa`).** Simulação em réplicas e o formato JSON `docking-1`, a única ponte com o simulador Python do TCC.
- **Aplicação (`aplicacao`).** Um serviço por grupo de casos de uso, sem regra de negócio.
- **Adaptadores (`adaptador`).** Servidor HTTP do próprio JDK, terminal, linha de comando, repositório em memória.

Diagramas em `docs/uml/` (gerados por `docs/uml/gerar_diagramas.py` a partir das classes do código):

- `classes-dominio-1`: agregado, estados da cota, objetos de valor
- `classes-dominio-2`: estratégias, eventos, aleatoriedade
- `classes-camadas`: aplicação, contextos e adaptadores
- `casos-de-uso`

# 6. Aplicação no servidor

**URL:** [PREENCHER depois do deploy — ex.: https://consorcio-espera-ou-lance.onrender.com]

Hospedagem: Render (plano gratuito), a partir do `Dockerfile` do projeto. O passo a passo está em `docs/deploy.md`. No plano gratuito, o serviço "dorme" depois de 15 minutos sem acesso; o primeiro acesso seguinte leva cerca de um minuto.

# 7. Escopo

**Dentro:** o mecanismo de contemplação como a norma o define — arrecadação, sorteio (inclusive de excluídos, para restituição), lance livre e embutido, sorteio da sobra, inadimplência com exclusão após três vencimentos, recolocação de vagas, restituição no encerramento — e cinco regras de contemplação (a vigente e quatro alternativas estudadas no TCC).

**Fora (simplificações deliberadas):** taxa de administração, fundo de reserva, seguro, correção do valor do bem, exclusão de consorciado já contemplado, persistência em banco de dados (as partidas ficam na memória do servidor e somem quando ele reinicia; para um jogo de uma sessão isso basta) e contas de usuário. Os valores em reais e a fórmula do placar são escolhas do jogo, não dados do TCC.

# 8. Estrutura do repositório

```
projetos/poo-jogo/
├── pom.xml, Dockerfile, README.md
├── src/main/java/br/usp/poli/consorcio/   código (78 arquivos: classes, interfaces e enumerações)
├── src/main/resources/web/                 página do jogo (HTML, CSS, JS)
├── src/test/java/                          45 testes JUnit 5
├── exemplos/docking-entrada.json           entrada de exemplo para a simulação
├── scripts/gerar-evidencias.*              roda os testes e guarda as evidências
└── docs/                                   esta documentação, relatórios, UML, evidências
```
