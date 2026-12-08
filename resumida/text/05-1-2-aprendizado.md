---
secao: 8.2
titulo: O que os agentes aprenderam
status: rascunho
responsavel:
insumos:
  - results/agentes/ (tabelas Q, visitas e curvas de treino gravadas pelo treino da seção 4.3.5)
  - src/analysis/tabela_q.py (leitura das tabelas, sem treino nem simulação novos)
  - ESTADO.md 4, 2026-11-29 (correção da leitura da ação gulosa)
fontes:
  - results/agentes/estatica_detalhe_argmax_bruto.csv
  - results/agentes/estatica_teste_argmax_bruto.csv
  - results/agentes/treino_M0_s1_t2.csv
  - results/agentes/treino_M0_s0_t2.csv
  - results/agentes/estatica_detalhe.csv
  - results/agentes/estatica_teste.csv
  - results/agentes/tabela_q_resumo.csv
  - results/agentes/tabela_q_trecho.csv
  - results/agentes/tabela_q_gulosa.csv
  - results/agentes/tabela_q_convergencia.csv
  - results/agentes/treino_M0_s0_t2_reprod.csv
  - results/agentes/repeticao_M0_s0.csv
  - results/agentes/estatica_teste_repeticao_s0.csv
  - results/agentes/visitas_M0_s0_t2.npy
excecoes:
  - 200
  - 0,005
  - 0,30
  - 100
  - 0,05
  - 0,50
  - 0,95
  - 240
  - 2.640
  - 15.000
  - 5.000
  - 10.000
  - 500
paginas_alvo: 5
---

# O que os agentes aprenderam

Esta seção mostra o que os agentes aprenderam (a tabela, a exploração do espaço de estados, a política sob cada desenho e a convergência) e compara a política aprendida sob a regra vigente com a teoria estática de leilões. É a parte do trabalho em que o comportamento deixa de ser hipótese do modelo e passa a ser resultado da simulação.

## A tabela

Ao fim do treino, tudo o que a população de agentes sabe está numa tabela de 240 linhas, uma por estado, e 11 colunas, uma por nível de lance, de 0 a 0,50 do crédito: 2.640 valores. Cada valor $\mathcal{Q}(s,a)$ é a média das utilidades realizadas pelas cotas que, no estado $s$, ofertaram $a$ (seção 5.1.1). A Tabela 5.1 mostra oito linhas da tabela aprendida sob $M_0$: os participantes menos e mais urgentes, de liquidez intermediária, nas quatro fases do grupo, cada um na faixa de corte anterior em que mais vezes esteve.

**Tabela 5.1 — Trecho da tabela $\mathcal{Q}$ aprendida sob $M_0$ (semente 0): utilidade estimada por nível de lance**

| Urgência | Fase | $b=0$ | $0{,}20$ | $0{,}40$ | $0{,}45$ | $0{,}50$ | Lance aprendido |
|---|---|---|---|---|---|---|---|
| 1º | início | 0,3537 | 0,3538 | 0,3538 | 0,3539 | **0,4410** | 0,50 |
| 1º | 2º quarto | 0,3827 | 0,3823 | 0,3835 | 0,3821 | **0,4508** | 0,50 |
| 1º | 3º quarto | 0,4042 | 0,4085 | 0,3990 | 0,3752 | **0,4239** | 0,50 |
| 1º | fim | 0,3919 | 0,3796 | 0,3828 | 0,3849 | 0,3217 | 0,25 |
| 5º | início | −0,0135 | −0,0137 | −0,0137 | −0,0107 | **0,1679** | 0,50 |
| 5º | 2º quarto | 0,0195 | 0,0195 | 0,0201 | 0,0335 | **0,1722** | 0,50 |
| 5º | 3º quarto | 0,0457 | 0,0478 | 0,0329 | 0,0346 | **0,0801** | 0,50 |
| 5º | fim | **0,0556** | 0,0534 | 0,0490 | 0,0475 | 0,0505 | 0 |

Fonte: elaborado pelos autores (`results/agentes/tabela_q_trecho.csv`, com as 11 colunas e o número de atualizações de cada estado; aqui, cinco colunas). 1º e 5º: primeiro e quinto quintis de urgência; liquidez no tercil intermediário; corte anterior acima de 0,30 nas três primeiras fases e abaixo de 0,02 no fim. Em negrito, o maior valor da linha; quando a ação aprendida não está entre as colunas mostradas, como na linha do 1º quintil no fim, nenhum valor aparece em negrito.

A tabela tem uma forma que se repete em quase todos os estados: um planalto e um degrau. Enquanto o menor lance vencedor anterior está acima de 0,30, todas as ofertas até 0,45 têm praticamente o mesmo valor, iguais até a terceira casa decimal, e só a oferta de 0,50 se destaca. O planalto tem explicação simples: uma oferta abaixo do corte não vence, e a cota que não vence fica esperando o sorteio, com o mesmo resultado qualquer que tenha sido a oferta perdedora. Só o lance capaz de vencer muda o destino da cota. No fim do grupo, com corte abaixo de 0,02, o planalto ocupa a linha inteira.

O planalto quantifica-se pela distância entre a melhor e a segunda melhor ação de cada estado. Sob $M_0$, a mediana dessa distância é de 0,005 de utilidade, e em metade dos estados visitados ela é menor que isso (`results/agentes/tabela_q_resumo.csv`). Entre ações de valor quase igual, qualquer ruído troca a melhor: é a razão da dificuldade de convergência com passo constante (seção 5.1.1) e uma razão provável para a sensibilidade à semente encontrada na seção 5.2.2.

## Quanto do espaço foi explorado

Sob $M_0$, 214 dos 240 estados foram visitados ao menos uma vez; os restantes são quase todos combinações que o grupo quase não produz. A experiência não se distribui por igual: os dez estados mais visitados, todos na primeira metade do grupo e com corte anterior acima de 0,30, concentram 41% das atualizações, e 16 estados visitados têm menos de cem atualizações (Figura 5.2). O padrão se repete sob os outros desenhos (Tabela 5.2).

**Figura 5.2 — Concentração da experiência: fração das atualizações por estado, do mais ao menos visitado ($M_0$, semente 0; escala logarítmica).**

![](results/figuras/fig_visitas.png){width=90%}

Fonte: elaborado pelos autores (`results/agentes/visitas_M0_s0_t2.npy`).

Em 84 dos estados visitados sob $M_0$, uma ou mais ações nunca foram atualizadas e mantêm o valor inicial otimista. São, quase sempre, os lances de 0,45 e 0,50 nos estados de liquidez baixa: lances acima de $\lambda_i$ mais o teto do embutido, que nenhuma cota daquele estado podia dar. Na simulação isso não tem efeito, porque o agente só escolhe entre as ações que pode dar; mas a leitura da política diretamente da tabela precisa excluir essas células, e a primeira versão da comparação com a teoria estática e da convergência não as excluía. Todos os números desta seção usam a leitura corrigida.

## A política aprendida sob cada desenho

A Tabela 5.2 resume as tabelas aprendidas sob cada desenho: quantos estados foram visitados, quanto a experiência se concentra e o lance médio aprendido.

**Tabela 5.2 — Tabelas aprendidas sob cada desenho (semente 0)**

| | $M_0$ | $M_2$ | $M_3^{rs}(0{,}05)$ | $M_4$ |
|---|---|---|---|---|
| Estados visitados (de 240) | 214 | 208 | 222 | 222 |
| Estados com menos de 100 atualizações | 16 | 14 | 21 | 29 |
| Massa dos 10 estados mais visitados | 0,4092 | 0,4121 | 0,3996 | 0,3973 |
| Distância mediana entre a 1ª e a 2ª ação | 0,00496 | 0,00565 | 0,00657 | 0,00490 |
| Lance aprendido médio | 0,3762 | 0,3846 | 0,3766 | 0,3526 |
| Estados com a mesma ação que sob $M_0$ | — | 0,2886 | 0,3084 | 0,3318 |

Fonte: elaborado pelos autores (`results/agentes/tabela_q_resumo.csv`). Lance médio ponderado pela frequência dos estados; ação aprendida entre as ações efetivamente atualizadas. $M_4$ é definido na seção 5.2.2.

A Figura 5.3 resume a política: para cada quintil de urgência e cada fase do grupo, o lance aprendido médio. Sob $M_0$, o lance é alto no início para todos, entre 0,35 e 0,43 do crédito, e cai com o prazo. Sob os desenhos de preço uniforme, a forma geral se mantém, mas muda em dois lugares: no fim do grupo, os pouco urgentes passam a ofertar mais, porque sob preço uniforme o vencedor paga o primeiro lance recusado e não a própria oferta; e no terceiro quarto, os urgentes também ofertam mais que sob $M_0$. Sob $M_4$, o lance médio é o mais baixo dos quatro: quem espera há mais tempo tem mais chance no sorteio e precisa menos do lance.

A troca de regra não desloca a política inteira; reorganiza-a. Só um terço dos estados mantém, sob os desenhos alternativos, a mesma ação aprendida sob $M_0$, embora o lance médio mude pouco, de 0,3762 sob $M_0$ para 0,3846 sob $M_2$. É essa reorganização que a premissa de comportamento fixo do experimento estático não podia capturar.

**Figura 5.3 — Lance aprendido médio por quintil de urgência e fase do grupo, sob quatro desenhos (semente 0).**

![](results/figuras/fig_tabela_q.png){width=100%}

Fonte: elaborado pelos autores (`results/agentes/tabela_q_gulosa.csv`). Média ponderada pela frequência de cada estado, sobre as faixas de liquidez e de corte anterior.

## A convergência, refeita com a leitura corrigida

Calculado sobre a tabela bruta, o critério de convergência da seção 5.1.1 tratava como estáveis as células nunca atualizadas, que por definição nunca mudam; como os estados que as contêm somam 0,4408 da massa de visitas sob $M_0$, a estabilidade acima de 0,999 da primeira versão estava inflada. O treino sob $M_0$ na semente 0 foi repetido com o mesmo código e protocolo, acrescentando apenas o cálculo corrigido. A repetição reproduz a curva original até o episódio 5.000 e depois se afasta dela, porque diferenças de arredondamento entre ambientes de execução bastam para trocar a melhor ação num estado do planalto (`results/agentes/repeticao_M0_s0.csv`).

Pela leitura corrigida, o critério é satisfeito: no episódio 15.000, com a exploração no piso, a ação de maior valor está estável em 0,9952 da massa de estados, embora oscile até 0,9450 numa verificação intermediária (Figura 5.4). A política final coincide com a do treino original em 0,8802 da massa de estados, com lance médio de 0,3733 contra 0,3762 (`results/agentes/estatica_teste_repeticao_s0.csv`). O critério continua satisfeito, mas a política convergida não é única.

**Figura 5.4 — Estabilidade da ação aprendida ao longo do treino sob $M_0$ (semente 0).**

![](results/figuras/fig_convergencia.png){width=100%}

Fonte: elaborado pelos autores (`results/agentes/tabela_q_convergencia.csv`). Tentativa 1 e tentativa 2 pela leitura bruta: treinos originais; tentativa 2 pela leitura corrigida: repetição do treino. Linha pontilhada: $\varepsilon$ (eixo à direita).

## Comparação com a teoria estática

Uma pergunta natural é por que treinar agentes, em vez de calcular o lance de equilíbrio sob cada desenho. A resposta está em comparar o lance aprendido sob a regra vigente com a previsão da teoria estática de leilões, registrada antes do treino.

A previsão para cada participante é $b^{st}_i = \min(\lambda_i + \bar b^e,\ v_i)$, com $v_i = 1 - e^{-\theta_i \bar w_i/12}$. O valor $v_i$ é o ganho de ser contemplado agora em vez de esperar o sorteio, cuja espera esperada $\bar w_i$ é a metade dos meses restantes no grupo. Com muitos ofertantes, o lance de equilíbrio no leilão de primeiro preço com valores privados se aproxima do próprio valor, e a liquidez mais o teto do embutido limitam o quanto se pode ofertar. Os meses restantes usam o prazo típico de 200 assembleias.

A diferença absoluta média entre o lance aprendido e a previsão estática, ponderada pela frequência com que cada estado é visitado, é de 0,0992 crédito na primeira semente e de 0,1097 na segunda (`results/agentes/estatica_teste.csv`). Em média, os agentes ofertam 0,3762 do crédito contra 0,4354 da previsão, cerca de seis pontos percentuais abaixo. Na repetição do treino, a diferença é 0,1022. A Tabela 5.3 detalha a comparação por quintil de urgência e fase do grupo.

**Tabela 5.3 — Lance aprendido e previsão estática por quintil de urgência e fase do grupo (semente 0)**

| Quintil de urgência | Fase do grupo | Previsão estática | Lance aprendido | Diferença |
|---|---|---|---|---|
| 1º (menos urgente) | início | 0,4396 | 0,3996 | −0,0399 |
| 1º | fim | 0,0988 | 0,1256 | 0,0268 |
| 3º | início | 0,4711 | 0,3303 | −0,1409 |
| 5º (mais urgente) | terceiro quarto | 0,4681 | 0,1706 | −0,2974 |
| 5º (mais urgente) | fim | 0,2968 | 0,0731 | −0,2237 |

Fonte: elaborado pelos autores (`results/agentes/estatica_detalhe.csv`). "Início" = mais de três quartos do prazo pela frente; "terceiro quarto" = entre um quarto e metade; "fim" = menos de um quarto.

O lance aprendido fica abaixo da previsão em 19 das 20 combinações de urgência e fase. A distância é pequena no início do grupo e para os menos urgentes, e grande para os mais urgentes na segunda metade do grupo, onde chega a quase trinta pontos percentuais do crédito. A teoria faz o lance crescer com a urgência; o aprendido quase não depende dela depois do início.

Duas leituras são compatíveis com o resultado, e nenhuma foi testada separadamente. A primeira é a do próprio mecanismo: na regra vigente, cada vencedor paga o próprio lance, e o participante aprende que ofertas abaixo do valor ainda vencem com frequência, porque o saldo disponível e a concorrência mudam de uma assembleia para outra e o menor lance vencedor anterior lhe diz onde está o corte. Banchio e Skrzypacz [-@banchio2022artificial] observam o mesmo afastamento para baixo em leilões de primeiro preço repetidos entre algoritmos de Q-learning. A segunda é a do sorteio, que a teoria estática trata só como espera média: na segunda metade do grupo, a chance de ser sorteado nas assembleias restantes é alta, e o ganho de um lance caro diminui. O planalto da Tabela 5.1 explica a pouca sensibilidade à urgência: só o lance que vence se destaca.

No ambiente calibrado, portanto, um participante que otimiza não segue a regra estática, e a diferença é moderada na média e grande em partes da população. Isso não diz que os participantes reais se comportam como os agentes, que não foram calibrados aos dados (seção 5.1.1); diz que a avaliação com comportamento adaptado, nas seções 5.2.1 e 5.2.2, não pode ser feita com o lance de equilíbrio da teoria estática e precisa dos agentes.
