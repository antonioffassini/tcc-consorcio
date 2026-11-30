---
secao: 6.4
titulo: "Validação II: sobre-identificação e docking"
status: rascunho
responsavel:
insumos:
  - results/overid
  - ESTADO.md §4, 2026-11-16 (critério de rejeição de H1) e 2026-11-09 (projeto do jogo como segunda implementação)
  - src/analysis/calibracao.py (momentos_teste, h2)
  - src/sim/docking.py
  - projetos/seminario-tapoo/MODELO-DOMINIO.md (desenho do motor Java: agregado, portas, gerador, CLI)
  - projetos/poo-jogo/PLANO.md
fontes:
  - results/h1_teste.csv
excecoes:
  - 5,99
  - 2,24
  - 1,96
paginas_alvo: 3
---

# Validação II: sobre-identificação e docking

A validação da seção 6.3 pergunta se o simulador faz o que diz fazer. Esta seção trata de duas perguntas diferentes. A primeira é se o modelo calibrado descreve os dados além daquilo que foi usado para ajustá-lo — a hipótese H1. A segunda é se o resultado depende da implementação, isto é, se outra equipe, escrevendo outro código a partir da mesma especificação, chegaria aos mesmos números. A primeira é respondida pelo teste de sobre-identificação; a segunda, pela comparação com uma implementação independente (*docking*). O protocolo das duas foi fixado antes dos resultados, e os resultados estão na seção 7.2.

## O teste de H1

Os momentos de teste $\mu^{\text{tes}}$ são a correlação de Spearman entre fração de lance e tamanho dos grupos e a fração de grupos e meses sem contemplação (seção 5.4). A diferença entre simulado e dado é

$$
\Delta = \tilde\mu^{\text{tes}}(\hat\Theta) - \hat\mu^{\text{tes}}.
$$

Os dois momentos são simulados de forma diferente, porque dependem de coisas diferentes. A fração sem contemplação é uma média sobre grupos e meses e é calculada como esperança sobre a cláusula contratual, pela mesma mistura da calibração. O Spearman, ao contrário, depende de quais administradoras têm qual cláusula: uma correlação entre administradoras não é a média das correlações de cada nível. Por isso ele é calculado em quinhentas realizações da cláusula por administradora, sorteadas com a probabilidade calibrada, cada uma correlacionando as frações simuladas por administradora e trimestre com o tamanho observado dos grupos, e o valor simulado é a média das realizações.

A incerteza de $\Delta$ tem três fontes, somadas na covariância $\Sigma$: a do dado, estimada pelo mesmo bootstrap de administradoras da calibração; a de simulação, pela variação entre as três réplicas; e a de $\hat\Theta$, pela variação de $\tilde\mu^{\text{tes}}$ ao longo das estimativas do bootstrap de calibração. A última é a que costuma ser esquecida: um teste que ignore a incerteza dos parâmetros rejeita mais do que deveria.

## A regra de decisão

A regra foi registrada no log do projeto antes de qualquer momento de teste ser calculado no modelo calibrado. A estatística é a de Wald,

$$
J = \Delta^\top \Sigma^{-1} \Delta,
$$

comparada à distribuição qui-quadrado com dois graus de liberdade: **H1 é rejeitada se $J$ > 5,99**, nível de 5%. Para cada momento, relata-se também a razão entre a diferença e seu erro-padrão, com limiar de Bonferroni de 2,24.

Três cláusulas adicionais foram fixadas junto com a regra. Como a fração sem contemplação está parcialmente contaminada (seção 5.4), registrou-se uma regra secundária só com o Spearman, com rejeição se a razão passar de 1,96 em módulo; se as duas regras divergirem, o texto relata as duas e não escolhe a mais favorável. Se o Spearman simulado tiver sinal oposto ao do dado, isso conta como rejeição qualitativa, mesmo com $J$ abaixo do limiar. E não rejeitar não equivale a confirmar: junto com o teste, relata-se a menor diferença que ele detectaria com poder de 80%, para que se saiba o que o teste é capaz de ver.

Na terceira versão do modelo, revisada pelos regulamentos, a mesma regra foi aplicada sem alteração. Como a revisão foi feita depois de conhecido o resultado da versão anterior, o segundo teste não é cego, e isso é declarado ao lado do resultado (`results/h1_teste.csv`, coluna de observação).

## Docking com o jogo em Java

### O que é docking

*Docking*, ou alinhamento de modelos, é o nome dado por Axtell e coautores [-@axtell1996aligning] ao experimento de fazer duas implementações independentes de um mesmo modelo computacional e verificar se produzem os mesmos resultados. Os autores reimplementaram um modelo de difusão cultural dentro de outro sistema de simulação baseada em agentes e mostraram que o exercício encontra diferenças que nenhuma das duas implementações revelaria sozinha, inclusive ambiguidades da própria especificação. Propuseram também três graus de equivalência: a identidade numérica, que só se espera de modelos determinísticos; a equivalência distributiva, em que as duas implementações produzem distribuições de resultados estatisticamente indistinguíveis; e a equivalência relacional, mais fraca, em que produzem as mesmas relações qualitativas entre variáveis.

### A segunda implementação

A segunda implementação não foi escrita para este trabalho, e sim para outra disciplina do curso. Os autores desenvolvem, no Laboratório de Programação Orientada a Objetos, um jogo educacional web chamado "Consórcio: espera ou lance?", em que o jogador é um cotista de um grupo de imóvel com centenas de outros cotistas simulados e decide, a cada assembleia, se oferta lance e de quanto. Para que o jogo funcione, ele precisa de um motor que realize as assembleias de um grupo inteiro: constituir o grupo, arrecadar, sortear, apurar os lances, excluir e restituir. Esse motor é uma segunda implementação do mesmo modelo da seção 4.1, e é ela que serve ao docking.

O motor do jogo difere do simulador em Python em tudo o que não é o modelo. É escrito em Java, com arquitetura hexagonal: o domínio (grupo, cota, fundo, regras de contemplação e política de lance) é código Java sem dependência de framework, e tudo o que vem de fora — a interface web, a persistência, o gerador de números aleatórios — entra por portas e adaptadores. As regras de contemplação são estratégias trocáveis, como no Python, mas modeladas de outro modo (um agregado `Grupo` cuja raiz garante a restrição de recursos a cada contemplação, e a situação da cota como máquina de estados). O gerador é o `SplittableRandom` do Java, e não o PCG64 do NumPy. Nenhuma linha de código é compartilhada entre os dois: o jogo foi escrito a partir da especificação textual do modelo, e o simulador não importa nada do jogo.

### A ponte: um contrato em JSON

O único ponto de contato é um formato de troca em JSON, versionado e chamado `docking-1`, definido do lado do TCC (`src/sim/docking.py`) e implementado do lado do jogo por um adaptador de linha de comando, que não depende da interface web. O arquivo de entrada traz os parâmetros do grupo (tamanho, prazo, parâmetros de comportamento e de exclusão), o mecanismo de contemplação e uma lista de sementes. Cada implementação roda o grupo uma vez por semente e grava, no mesmo formato, para cada semente: as contemplações por sorteio e por lance, as restituições, a fração de lance, a taxa mediana de contemplação, a fração de meses sem contemplação, a média e o desvio-padrão da espera, os lances pagos e as entradas, saídas e saldo final do fundo; e, no agregado, a média e o desvio-padrão de cada métrica entre sementes. Valores monetários vão em fração do crédito e tempos em assembleias, nos dois lados.

### O critério

Como os geradores aleatórios diferem, a mesma semente produz grupos diferentes nas duas implementações, e a identidade numérica não é possível. O critério é o da equivalência distributiva: para cada métrica e cada configuração de teste, as médias entre sementes das duas implementações não podem diferir mais do que o erro de simulação permite. As propriedades de resposta conhecida da seção 6.3 (espera média de $(T+1)/2$ sem lance, conservação do dinheiro, sorteio uniforme) valem nos dois lados sem depender do gerador e entram como primeira camada da comparação. [RESULTADO PENDENTE: critério numérico do docking, fixado antes de rodar o lado Java, e configurações de teste]

### Estado

O lado Python da interface está implementado e testado: a saída pelo arquivo é igual à simulação direta, e parâmetros desconhecidos ou mecanismos inválidos são recusados. O motor do jogo foi especificado a partir da primeira versão do modelo (grupo fechado, desenho vigente) e precisa incorporar as cláusulas acrescentadas nas versões seguintes — o sorteio separado de excluídas, o destino contratual da sobra e o lance embutido — antes de uma comparação com a versão usada nos resultados. Por isso o docking não foi executado. [RESULTADO PENDENTE: resultados do docking, depende do motor Java]

### O que o docking valida e o que não valida

O docking não valida o modelo contra a realidade; valida o código contra a especificação, e a especificação contra a sua própria clareza. Um erro de modelagem compartilhado pelas duas implementações passa por ele. O que ele pega é o erro de implementação, como os dois que a bateria de testes encontrou durante o desenvolvimento e que a seção 7.1 registra, e a frase ambígua da especificação, que duas equipes leem de modos diferentes. Escrever o motor do jogo já cumpriu parte desse papel antes de qualquer comparação: ao reimplementar o sorteio ponderado pela espera, verificou-se que, num grupo fechado, ele coincide com o sorteio uniforme, e a definição de $M_1$ passou a depender da recolocação de cotas excluídas, que torna o grupo aberto (seção 4.3).
