# Consórcio: espera ou lance?

Jogo educacional e simulador do mecanismo de contemplação do consórcio (sorteio e lance, Lei 11.795/2008 e Res. BCB 285/2023), em Java 21, com o modelo de domínio em DDD apresentado no seminário de TAPOO (`../seminario-tapoo/MODELO-DOMINIO.md` e o diagrama de classes do seminário).

Laboratório de POO, EPUSP. Pedro F. Fassini e Antônio F. Fassini.

## Pacote de entrega (01/12/2026)

| Item do enunciado | Arquivo |
|---|---|
| Código-fonte | este diretório (`src/`, `pom.xml`) |
| Aplicação no servidor | https://mac0413-simulador-de-consorcio.onrender.com/ (o plano gratuito do Render hiberna após 15 min sem acesso; o primeiro acesso leva ~1 min); passo a passo em `docs/deploy.md` |
| Documentação (visão geral, execução, problema socioeconômico) | `docs/documentacao.md` · `docs/pdf/01-documentacao.pdf` |
| Diagramas de classes e de casos de uso | `docs/uml/` · `docs/pdf/02-diagramas-uml.pdf` |
| Relatório de boas práticas | `docs/relatorio-boas-praticas.md` · `docs/pdf/03-...pdf` |
| Catálogo de padrões e trade-offs | `docs/catalogo-padroes.md` · `docs/pdf/04-...pdf` |
| Relatório de testes | `docs/relatorio-testes.md` · `docs/pdf/05-...pdf` · evidências em `docs/evidencias/` |
| Relatório de conceitos de POO | `docs/relatorio-conceitos-poo.md` · `docs/pdf/06-...pdf` |

Os PDFs são gerados dos `.md` por `python scripts/gerar_pdfs.py`; os diagramas, por `python docs/uml/gerar_diagramas.py`.

## Como rodar

Precisa de Java 21 e Maven.

```bash
mvn test                                   # 52 testes + relatório de cobertura em target/site/jacoco/index.html
mvn package                                # gera target/consorcio-jogo.jar
java -jar target/consorcio-jogo.jar        # jogo web em http://localhost:8080
java -jar target/consorcio-jogo.jar terminal
java -jar target/consorcio-jogo.jar docking exemplos/docking-entrada.json saida.json [--series]
```

Sem empacotar: `mvn compile exec:java` (web) ou `mvn compile exec:java -Dexec.args=terminal`.
No terminal do Windows, se os acentos saírem quebrados, rode `chcp 65001` antes.

## O jogo

O jogador é a cota 1 de um grupo de 240 cotas e 120 assembleias (carta de R$ 240 mil). As outras 239 seguem o comportamento calibrado no TCC. A cada assembleia ele decide: espera o sorteio ou dá lance (livre, do caixa; embutido, da própria carta)? O placar cobra o aluguel enquanto espera, premia receber dentro do prazo de urgência e valoriza o caixa que sobrou.

| O que a mecânica ensina | Onde aparece |
|---|---|
| Lance é antecipar parcelas, não pagar a mais | dica ao vencer por lance (saldo devedor antes/depois, meses a menos); `Cota.contemplarPorLance` |
| Esperar tem custo; quem tem liquidez fura a fila | aluguel acumulado; Bruno (muito caixa) × Ana (pouco caixa); `Placar` |
| Todo mundo em dia acaba contemplado: está em jogo o *quando* | dica do sorteio; teste `GrupoTest.esperaMediaEhTMaisUmSobreDois` |
| Exclusão tem consequência | dica quando um excluído é sorteado e só recebe o que pagou |
| Lance embutido reduz o crédito | dica e placar (`creditoRecebido`) |
| Outra regra, outros vencedores | modo regulador: M0 a M4 com as mesmas sementes |
| Por quanto se perde um lance | ranking dos 5 maiores lances e linha de corte do fundo (`ResultadoAssembleia.getOfertas`) |
| Liquidez é frágil | cartas de imprevisto (`BaralhoDeImprevistos`, 18% por assembleia) |
| Lance é aposta com informação | termômetro do lance (`ReguaDeLances`) e medalhas (`Medalha`) |

Três personagens (`Cenario`): Ana (5% da carta em caixa, precisa em 36 meses), Bruno (37,5%, 12 meses), Carla (15%, 24 meses).

## Arquitetura

```
br.usp.poli.consorcio
├── dominio                 núcleo (contexto Contemplação). Java puro: não importa nada de fora
│   ├── valor               objetos de valor: Valor, NumeroCota, Perfil, Lance
│   ├── grupo               Grupo (raiz do agregado), Cota, Fundo, SituacaoCota + 5 estados, OfertaApurada,
│   │                       ConfiguracaoGrupo + ConstrutorDeConfiguracao, ResultadoAssembleia
│   ├── assembleia          RegraContemplacao = RegraSorteio + RegraLance; CatalogoDeRegras (M0–M4)
│   ├── comportamento       PoliticaLance: PoliticaParametrica (consorciados simulados), DecisaoJogador
│   ├── cobranca            PoliticaExclusao: RiscoConstante, RiscoPorIdade, ExclusaoProtegendoCota
│   ├── evento              CotaContemplada, CotaInadimplente, CotaExcluida, CotaRestituida,
│   │                       VagaRecolocada, AssembleiaRealizada, GrupoEncerrado
│   └── aleatorio           porta GeradorAleatorio, FabricaDeGeradores, Distribuicoes
├── partida                 contexto Partida (o jogo): Partida, Cenario, Placar, Professor (dicas),
│                           BaralhoDeImprevistos, Imprevisto, ReguaDeLances, Medalha
├── pesquisa                contexto Pesquisa (TCC): Simulacao, Momentos, EsquemaDocking, ParametrosDoTcc
├── aplicacao               casos de uso
│   ├── porta.entrada       IniciarPartida, JogarAssembleia, TrocarRegra, ConsultarPartida,
│   │                       CompararRegras, SimularGrupo
│   ├── porta.saida         RepositorioPartida, PublicadorEventos
│   └── ServicoPartida, ServicoSimulacao
├── adaptador               web (HttpServer do JDK), terminal, cli (docking), memoria, log, aleatorio
└── Aplicacao               main e raiz de composição: o único lugar que liga adaptadores às portas
```

As dependências só apontam para dentro (`adaptador → aplicacao → partida/pesquisa → dominio`). O teste `DependenciasTest` lê os `import` de cada pacote e falha se alguém furar a regra.

### Onde está cada conceito de DDD

| Conceito | Classe | Por quê |
|---|---|---|
| Linguagem ubíqua | nomes da lei no código: `Grupo`, `Cota`, `Fundo`, `contemplarPorSorteio`, `CotaExcluida` | o termo da norma vira o nome |
| Agregado e raiz | `Grupo` | contemplar muda cota e fundo juntos; só o grupo mexe nos dois (Lei, art. 23) |
| Invariantes | I1 em `Fundo.debitar`; I2 em `Fundo`; I4 na ordem de `Grupo.realizarAssembleia`; I5–I8 em `SituacaoCota` e `Cota` | regra que não pode ser violada mora no objeto que a garante |
| Entidade | `Cota` (identidade = `NumeroCota`), `Partida` | igualdade pela identidade, não pelos valores |
| Objeto de valor | `Valor`, `Lance`, `Perfil`, `NumeroCota`, `ResultadoAssembleia`, `Cenario`, `Placar` | imutáveis; validam na construção |
| Evento de domínio | pacote `dominio.evento` | o grupo coleta, a aplicação publica (`PublicadorEventos`) |
| Contextos delimitados | `dominio` (Contemplação), `partida` (jogo), `pesquisa` (TCC) | cada um com sua língua: "placar" só existe na Partida; "momento" só na Pesquisa |
| Linguagem publicada | `EsquemaDocking` | o único acoplamento com o Python é o JSON `docking-1` |
| Repositório | `RepositorioPartida` | uma porta por agregado; hoje em memória |

### Padrões de projeto usados

| Padrão | Onde | Problema que resolve |
|---|---|---|
| Strategy (por composição) | `RegraSorteio`, `RegraLance`, `RegraContemplacao`, `PoliticaLance`, `PoliticaExclusao` | M1 troca o sorteio, M2 troca o lance, M4 troca os dois: sem subclasse de `Grupo` para cada combinação |
| State | `SituacaoCota` e os 5 estados | o grupo pergunta à situação o que ela permite, em vez de `if` espalhado |
| Builder | `ConstrutorDeConfiguracao` | 22 parâmetros, quase todos com padrão |
| Factory | `CatalogoDeRegras`, `ConfiguracaoGrupo.criarPolitica...`, `FabricaDeGeradores` | montar objetos sem que o chamador conheça as classes concretas |
| Repository | `RepositorioPartida` | a aplicação não sabe onde a partida é guardada |
| Observer | `PublicadorEventos` | o domínio não sabe quem ouve os eventos |
| Ports and Adapters | `aplicacao.porta.*` e `adaptador.*` | trocar web, terminal ou CLI sem tocar no domínio |

Herança só aparece em `SituacaoCota` (os estados compartilham o "não" padrão). O resto é composição de interfaces.

## Fidelidade ao motor do TCC

O domínio é um porte de `src/sim/grupo.py` e `src/sim/regras.py` (versão de 22/11), na mesma ordem de passos: arrecadação → sorteio (com sorteio separado de excluídas e teto de restituição) → lance → sorteio da sobra → inadimplência, exclusão após 3 vencimentos e recolocação → rendimento.

Verificação feita em 30/11 com o formato `docking-1` (mesma entrada nos dois lados, 30 sementes): base do protótipo (N = 600, T = 200, h = 0,005, M0) e modelo calibrado (N = 300, T = 150) sob M0, M1 e M2. Nenhum dos momentos de `docking.py` diferiu mais de 2 erros-padrão entre Python e Java. Os geradores aleatórios são diferentes (PCG64 do numpy × `SplittableRandom`), então a comparação é de distribuição, não número a número. Essa checagem serviu para validar o jogo; não foi gravada em `results/` do TCC.

Os parâmetros calibrados estão em `pesquisa/ParametrosDoTcc.java`, copiados de `results/parametros_modelo.csv` e `results/parametros_fixos.csv`.

## O que mudou em relação ao modelo de domínio de 15/11

O motor do TCC evoluiu depois do seminário; o código segue o motor (regra do `MODELO-DOMINIO.md`).

| Mudança | Motivo |
|---|---|
| Estado novo `Inadimplente` | o motor passou a modelar 3 vencimentos sem pagar antes da exclusão (Res. 285, art. 32, II) |
| `Lance` com parte livre e parte embutida | embutido entrou no modelo em 19/11 (teto de 30%) |
| I3 virou "vagas com vínculo ≤ N" | com recolocação, a vaga da excluída passa a uma cota nova; a excluída continua na lista para a restituição |
| Sorteio de excluídas separado, com teto | regulamentos lidos no TCC (`ESTADO.md` §5, item 26) |
| M1 ponderado pela espera (β = 1); M3 e M4 incluídos | decisões do TCC de 16/11 a 23/11 |
| `PoliticaExclusao.deixaDePagar` decide por cota | permite proteger a cota do jogador sem tocar no grupo |

Fora do porte: a família M4f (lance fixo), as formas gama e mistura da urgência, e os agentes de aprendizado por reforço.

## Escolhas de implementação (a confirmar)

- **Sem Spring, JPA e PostgreSQL.** O plano previa Spring Boot com banco. Para manter o projeto simples e entregável, a web usa o `HttpServer` do JDK e as partidas ficam em memória (`RepositorioPartidaEmMemoria`). Ligar um banco é escrever outro adaptador para `RepositorioPartida`.
- **Sem ArchUnit.** A regra de dependência é verificada por `DependenciasTest`, que lê os `import`.
- **Valores em reais e pontuação** são do jogo, não do TCC.

## Testes

| Classe | O que verifica |
|---|---|
| `GrupoTest` | espera média (T + 1)/2 sem lance nem inadimplência; sorteio antes do lance (I4); conservação (I2), saldo ≥ 0 (I1), vagas ≤ N e restituição ≤ pago (I8) nas cinco regras; ranking dos lances coerente com a apuração; mesma semente, mesmo grupo |
| `FundoECotaTest` | I1, I2 e o ciclo de vida da cota (I5–I8) |
| `RegrasDeLanceTest` | pay-as-bid, preço uniforme, lance mínimo, desempate, uso do embutido |
| `SorteioTest` | sorteio uniforme (100 mil sorteios), pesos do ponderado, faixas de risco |
| `PartidaTest` | partida inteira; caixa = inicial + sobras + imprevistos − lances; embutido reduz o crédito; jogadas inválidas; cota do jogador nunca excluída; medalhas; cartas uniformes e independentes do grupo; termômetro |
| `CasosDeUsoTest` | serviços com adaptadores de memória; formato `docking-1`; modo regulador |
| `DependenciasTest` | regra de dependência entre camadas |
| `ObjetosDeValorTest` | igualdade por valor, imutabilidade, validação |
