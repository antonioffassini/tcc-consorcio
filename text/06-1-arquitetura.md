---
secao: 6.1
titulo: Arquitetura da simulação
status: rascunho
responsavel:
insumos:
  - src/sim (grupo.py, regras.py, painel.py, docking.py)
  - src/analysis (calibracao.py, comparacao.py)
  - ESTADO.md §4, 2026-11-15 (simulação no grão do painel; mistura) e 2026-11-16 (desenho numérico)
fontes:
  - results/sim_heterogeneidade.csv
  - results/h2_config_sobra.csv
  - results/calibracao_config.csv
excecoes:
  - 7919
  - 285
paginas_alvo: 4
---

# Arquitetura da simulação

Este capítulo segue a ordem em que o trabalho foi feito. O simulador foi construído primeiro, como protótipo com parâmetros arbitrados (primeira versão), e foi revisto duas vezes: para incorporar a heterogeneidade entre administradoras (segunda versão) e, cláusula por cláusula, depois da leitura dos regulamentos de quatro administradoras (terceira versão). A quarta versão, usada nos resultados, fixou cláusulas contratuais pelos regulamentos e mudou a escala da urgência (seção 6.2). Em seguida veio a calibração (seção 6.2), verificada contra casos de solução conhecida (seção 6.3) e validada contra estatísticas reservadas e contra uma segunda implementação (seção 6.4). Só com o modelo calibrado e validado entraram os agentes que aprendem (seção 6.5), e o protocolo da seção 6.6 descreve como cada comparação foi registrada antes de rodar. A Figura 6.1 resume a trajetória em seis fases, e o Apêndice B registra cada decisão com a fase em que foi tomada e o motivo.

**Figura 6.1 — Trajetória da pesquisa, por fase e versão do modelo.**

![](results/figuras/fig_linha_tempo.png){width=100%}

Fonte: elaborado pelos autores.

O simulador foi escrito em Python, com NumPy para a aritmética vetorizada dentro de cada assembleia, e organizado em camadas que podem ser testadas separadamente. Esta seção descreve as ferramentas, as camadas, o laço de simulação, o tratamento dos números aleatórios e o modo como um conjunto de grupos simulados é posto ao lado do painel do Bacen.

## Ferramentas

**Quadro 6.1 — Ferramentas usadas e onde cada uma entra**

| Ferramenta | Para quê | Onde |
|---|---|---|
| Python 3 | Linguagem de todo o trabalho | todas as etapas |
| pandas | Leitura e limpeza dos arquivos do Bacen; painéis e momentos | Capítulo 5 |
| NumPy | Contas vetorizadas da assembleia; sorteios com gerador PCG64 | simulador, agentes |
| SciPy (`optimize`) | Minimização da distância entre momentos (Nelder-Mead) | calibração |
| `multiprocessing` | Grupos simulados em paralelo, distribuídos entre processos | calibração, comparação, agentes |
| pytest | Testes automáticos do pipeline, do simulador e dos mecanismos | seção 6.3 |
| Matplotlib | Figuras geradas a partir dos arquivos de resultado | Capítulos 1 a 7 |
| Git e GitHub | Versionamento do código, dos dados brutos, dos resultados e do texto | todas as etapas |
| Java | Segunda implementação do modelo, no motor do jogo educacional | docking, seção 6.4 |
| pandoc e citeproc | Geração da monografia a partir dos arquivos de texto, com referências ABNT | texto |

Fonte: elaborado pelos autores.

O agente de aprendizado por reforço não usa biblioteca de aprendizado de máquina: a tabela de valores e a regra de atualização da seção 6.5 têm poucas dezenas de linhas, escritas sobre NumPy, o que torna o algoritmo inteiramente inspecionável.

## Camadas

**Grupo (`src/sim/grupo.py`).** A função `simula` recebe os parâmetros de um grupo e uma semente e executa a sequência de assembleias da seção 4.1, do início do grupo até o encerramento ou até um horizonte dado. Guarda, por assembleia, as contemplações por sorteio e por lance, as restituições, as cotas pagantes, o saldo e os sorteios que falharam por falta de saldo; por cota, a entrada, a contemplação, o lance pago, a exclusão e a restituição. É a especificação de referência do modelo: o jogo educacional desenvolvido em paralelo, em Java, segue esta implementação e é comparado a ela (seção 6.4).

**Mecanismo (`src/sim/regras.py`).** O mecanismo de contemplação é um objeto com duas partes intercambiáveis, a regra de sorteio das ativas e a regra de lance. $M_0$, $M_1$, $M_2$ e a família $M_3$ são instâncias desse objeto (seção 4.3), assim como os desenhos explorados na seção 8.4; os que sorteiam vencedores dentro do próprio lance usam um gerador aleatório separado, para não alterar a sequência comum aos desenhos comparados. A sequência da assembleia, a restrição de recursos e o sorteio de excluídas ficam fora do mecanismo e não podem ser alterados por ele. Essa separação é o que garante, no código, a condição da seção 4.3 de que os desenhos diferem apenas no que se quer avaliar.

**Desenho e painel (`src/sim/painel.py`).** Monta o conjunto de grupos a simular a partir do painel A e calcula os momentos simulados no mesmo grão dos dados.

**Calibração e comparação (`src/analysis/`).** `calibracao.py` implementa a função objetivo, a superfície de resposta, o bootstrap e o teste de H1 (seções 6.2 e 6.4); `comparacao.py` implementa os critérios da seção 4.4 e a comparação pareada entre mecanismos (seção 7.3).

**Interface de docking (`src/sim/docking.py`).** Recebe um arquivo JSON com parâmetros, mecanismo e sementes, roda o simulador e devolve outro JSON com as métricas por semente e agregadas. É a única ponte entre o simulador do trabalho e a implementação em Java.

## O laço da assembleia

O Algoritmo 1 descreve o que o simulador faz em cada assembleia de um grupo. Ele implementa a sequência da seção 4.1, que a Figura 4.1 apresenta em forma de diagrama. As linhas marcadas com o mecanismo são as únicas que mudam de um desenho para outro.

**Algoritmo 1 — Uma assembleia do grupo de consórcio (`src/sim/grupo.py`, função `simula`)**

```
entrada: cotas do grupo (situação, saldo devedor, urgência θ, liquidez λ),
         saldo R do fundo, assembleia t, mecanismo M, parâmetros Θ
1  R ← R + soma das parcelas das cotas que pagam           # arrecadação
2  repita κ vezes:                                         # sorteio das ativas
3      i ← M.sorteio(cotas ativas)                         # [mecanismo] uniforme ou pela espera
4      se R ≥ 1: contempla i;  R ← R − 1
5  enquanto houver excluída e restituído ≤ r̄:             # sorteio das excluídas
6      j ← sorteio uniforme entre as excluídas
7      se R ≥ pago_j: restitui j;  R ← R − pago_j
8  para cada cota ativa i: b_i ← política(θ_i, λ_i, prazo restante, lance de corte)
9  vencedores, preços ← M.lance(R, b)                      # [mecanismo] pay-as-bid, uniforme, fixo
10 para cada vencedor i: contempla i;  R ← R − (1 − preço_i)
11 se o contrato sorteia a sobra:                          # sorteio da sobra
12     enquanto R ≥ 1: contempla M.sorteio(cotas ativas);  R ← R − 1
13 atrasos: inadimplentes há 3 assembleias viram excluídas; vagas recolocadas
14 novos atrasos sorteados com a taxa de risco do grupo
saída: contemplações por canal, restituições, saldo, espera de cada cota
```

A política da linha 8 é a política paramétrica da seção 4.1 na calibração e na comparação com comportamento fixo, e é a tabela aprendida pelos agentes da seção 6.5 nas comparações com lance adaptado. O resto do laço é o mesmo nos dois casos.

## O desenho de grupos

O simulador não gera grupos fictícios. Para cada administradora do painel A no regime posterior à Resolução BCB n. 285/2023, sorteiam-se, com semente fixa, até doze grupos, e cada grupo simulado recebe o prazo, o tamanho e as idades observadas do grupo real correspondente. O grupo é simulado desde a primeira assembleia até a última idade em que aparece no painel, e as saídas são lidas apenas nas assembleias correspondentes aos meses observados. Cada grupo recebe um peso igual ao número de grupos da sua administradora no painel dividido pelo número de grupos sorteados, para que as estatísticas por grupo e mês reproduzam a composição do painel. Uma réplica do desenho tem 543 grupos (`results/sim_heterogeneidade.csv`).

Esse desenho resolve um problema que o protótipo tinha: simular a vida inteira de grupos-padrão e compará-la com um painel concentrado em grupos jovens. Com as idades copiadas do painel, um grupo de vinte meses é comparado a si mesmo aos vinte meses, e não à média de uma vida de duzentas assembleias.

Os momentos sobre o canal de contemplação são agregados por administradora e trimestre, somando os grupos simulados da administradora nos meses do trimestre e mantendo apenas os pares administradora e trimestre presentes no painel B com ao menos trinta contemplações. Os momentos por grupo e mês usam diretamente as saídas de cada grupo.

## Heterogeneidade contratual

A cláusula contratual da seção 4.2, se a administradora sorteia ou não a sobra, é lida no regulamento das quatro administradoras cujo contrato foi arquivado e, nas demais, sorteada uma vez por administradora com a probabilidade $\eta_0$ observada entre os regulamentos, com semente fixa guardada no desenho. Nas versões do modelo anteriores à quarta, a fração $\eta$ era um parâmetro calibrado, e o simulador rodava cada grupo nos dois níveis da cláusula e calculava os momentos como média ponderada dos dois resultados, o que mantinha a função objetivo contínua em $\eta$. O bootstrap mostrou que os momentos não identificavam $\eta$ (seção 9.3), e a cláusula passou a vir dos contratos; o artifício da mistura deixou de ser necessário.

## Números aleatórios

Cada grupo do desenho recebe uma semente própria, sorteada uma vez a partir da semente do desenho e guardada com ele. A semente da réplica $r$ é a do grupo somada a 7919 vezes $r$. Com isso, a mesma réplica usa os mesmos números aleatórios em qualquer ponto do espaço de parâmetros e sob qualquer mecanismo, o que tem duas consequências. Na calibração, diferenças na função objetivo entre dois pontos refletem a mudança de parâmetro, e não do sorteio, e a superfície de resposta fica suave. Na comparação entre mecanismos, cada grupo enfrenta a mesma sequência de choques de inadimplência e os mesmos tipos de participantes sob $M_0$, $M_1$ e $M_2$, e a diferença entre mecanismos é medida grupo a grupo, com variância muito menor que a de amostras independentes. O gerador é o PCG64 do NumPy.

A calibração usa três réplicas, cada uma com seu próprio desenho de grupos (sementes de desenho 0, 1 e 2), e a comparação entre mecanismos usa as mesmas três, num total de 1.629 grupos simulados (`results/calibracao_config.csv`; `results/h2_config_sobra.csv`).

## Custo computacional

O laço de simulação é sequencial nas assembleias e vetorizado nas cotas. Os grupos são independentes entre si e rodam em paralelo, distribuídos entre processos. Uma avaliação completa da superfície de calibração exige simular cada grupo do desenho em cada nó da grade e em cada nível da cláusula contratual, para cada réplica. [RESULTADO PENDENTE: tempo de execução da calibração, da comparação e de uma réplica, medido em script e salvo em results/]
