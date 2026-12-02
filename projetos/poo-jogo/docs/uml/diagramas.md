---
title: "Diagramas UML"
subtitle: "Consórcio: espera ou lance? — Laboratório de POO, EPUSP"
author: "Pedro Freitas Fassini e Antônio Freitas Fassini"
date: "01/12/2026"
---

Os diagramas refletem as classes implementadas em `src/main/java` e são gerados por `docs/uml/gerar_diagramas.py` (Graphviz). No PDF, as figuras são vetoriais: amplie para ler os detalhes. As versões PNG e SVG estão em `docs/uml/`.

**Notação.** Triângulo vazado com linha cheia = herança; com linha tracejada = realização de interface; losango cheio = composição; losango vazado = agregação; seta aberta = associação; seta tracejada = dependência. `+` público, `-` privado, `~` visível no pacote. Em cinza, classes detalhadas em outro diagrama.

| Diagrama | Conteúdo |
|---|---|
| Casos de uso | atores (jogador, educador/regulador, pesquisador) e os 10 casos de uso |
| Classes do núcleo (1/2) | agregado `Grupo`, `Cota`, `Fundo`, os 5 estados da cota, configuração e objetos de valor |
| Classes do núcleo (2/2) | estratégias de sorteio, lance, comportamento e inadimplência; eventos de domínio; aleatoriedade |
| Classes das camadas | casos de uso e portas, contextos Partida e Pesquisa, adaptadores e raiz de composição |

| Ator | Casos de uso |
|---|---|
| Jogador | iniciar partida, jogar assembleia (dar lance ou esperar o sorteio, recebendo as dicas da rodada), consultar a partida, trocar a regra; o placar final estende "jogar assembleia" quando ele é contemplado |
| Educador / regulador | comparar as regras M0 a M4 e trocar a regra de uma partida |
| Pesquisador | simular grupos no formato `docking-1`, para comparar com o simulador do TCC |

Os diagramas estão nas páginas seguintes, um por página.
