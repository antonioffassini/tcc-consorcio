---
secao: 8.1
titulo: O que os agentes aprenderam
status: rascunho
responsavel:
insumos:
  - results/agentes/ (tabelas Q, visitas e curvas de treino gravadas pelo treino da seção 6.5)
  - src/analysis/tabela_q.py (leitura das tabelas, sem treino nem simulação novos)
  - ESTADO.md §4, 2026-11-29 (correção da leitura da ação gulosa)
fontes:
  - results/agentes/tabela_q_resumo.csv
  - results/agentes/tabela_q_trecho.csv
  - results/agentes/tabela_q_gulosa.csv
  - results/agentes/tabela_q_convergencia.csv
  - results/agentes/treino_M0_s0_t2_reprod.csv
  - results/agentes/repeticao_M0_s0.csv
  - results/agentes/h1_teste_repeticao_s0.csv
  - results/agentes/visitas_M0_s0_t2.npy
excecoes:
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

O capítulo anterior avaliou os desenhos com uma política de lance fixa, a mesma sob qualquer regra. A partir daqui, o lance é aprendido. Antes de usar os agentes para testar hipóteses, esta seção mostra o que eles aprenderam: a tabela que guardam, quanto do espaço de estados exploraram, a política que resulta dela sob cada desenho e como se chegou à convergência. É a parte do trabalho em que o comportamento deixa de ser hipótese do modelo e passa a ser resultado da simulação, e por isso vale olhar para ela diretamente, e não só para as métricas que ela produz nas seções 8.2 a 8.4.

## A tabela

Ao fim do treino, tudo o que a população de agentes sabe está numa tabela de 240 linhas, uma por estado, e 11 colunas, uma por nível de lance, de 0 a 0,50 do crédito: 2.640 valores. Cada valor $\mathcal{Q}(s,a)$ é a média das utilidades realizadas pelas cotas que, no estado $s$, ofertaram $a$ (seção 6.5). A Tabela 8.1 mostra oito linhas da tabela aprendida sob $M_0$: os participantes menos e mais urgentes, de liquidez intermediária, nas quatro fases do grupo, cada um na faixa de corte anterior em que mais vezes esteve.

**Tabela 8.1 — Trecho da tabela $\mathcal{Q}$ aprendida sob $M_0$ (semente 0): utilidade estimada por nível de lance**

| Urgência | Fase | Corte anterior | Atualizações | $b=0$ | $0{,}10$ | $0{,}20$ | $0{,}30$ | $0{,}40$ | $0{,}45$ | $0{,}50$ | Lance aprendido |
|---|---|---|---|---|---|---|---|---|---|---|---|
| 1º quintil | início | > 0,30 | 21488593 | 0,3537 | 0,3538 | 0,3538 | 0,3547 | 0,3538 | 0,3539 | **0,4410** | 0,50 |
| 1º quintil | segundo quarto | > 0,30 | 20677716 | 0,3827 | 0,3827 | 0,3823 | 0,3827 | 0,3835 | 0,3821 | **0,4508** | 0,50 |
| 1º quintil | terceiro quarto | > 0,30 | 615812 | 0,4042 | 0,4066 | 0,4085 | 0,4075 | 0,3990 | 0,3752 | **0,4239** | 0,50 |
| 1º quintil | fim | < 0,02 | 139570 | 0,3919 | 0,3923 | 0,3796 | 0,3910 | 0,3828 | 0,3849 | 0,3217 | 0,25 |
| 5º quintil | início | > 0,30 | 23042758 | −0,0135 | −0,0138 | −0,0137 | −0,0137 | −0,0137 | −0,0107 | **0,1679** | 0,50 |
| 5º quintil | segundo quarto | > 0,30 | 15834435 | 0,0195 | 0,0193 | 0,0195 | 0,0191 | 0,0201 | 0,0335 | **0,1722** | 0,50 |
| 5º quintil | terceiro quarto | > 0,30 | 626755 | 0,0457 | 0,0468 | 0,0478 | 0,0460 | 0,0329 | 0,0346 | **0,0801** | 0,50 |
| 5º quintil | fim | < 0,02 | 176604 | **0,0556** | 0,0528 | 0,0534 | 0,0523 | 0,0490 | 0,0475 | 0,0505 | 0 |

Fonte: elaborado pelos autores (`results/agentes/tabela_q_trecho.csv`, com as 11 colunas; aqui, sete delas). Liquidez no tercil intermediário. "Atualizações" = número de vezes que alguma cota, naquele estado, teve a utilidade realizada somada à estimativa. Em negrito, o maior valor da linha.

A tabela tem uma forma que se repete em quase todos os estados: um planalto e um degrau. Enquanto o menor lance vencedor anterior está acima de 0,30, todas as ofertas até 0,45 têm praticamente o mesmo valor, iguais até a terceira casa decimal, e só a oferta de 0,50 se destaca. O planalto tem explicação simples: uma oferta abaixo do corte não vence, e a cota que não vence fica esperando o sorteio, com o mesmo resultado qualquer que tenha sido a oferta perdedora. Só o lance capaz de vencer muda o destino da cota. No fim do grupo, quando o corte cai para menos de 0,02, o planalto ocupa a linha inteira: qualquer lance vence ou quase todos perdem para o sorteio, e as diferenças entre ofertas são da ordem do ruído. A utilidade dos mais urgentes é baixa em qualquer coluna porque a espera lhes custa muito, e é para eles que o degrau entre perder e vencer é proporcionalmente maior.

O planalto quantifica-se pela distância entre a melhor e a segunda melhor ação de cada estado. Sob $M_0$, a mediana dessa distância é de 0,005 de utilidade, e em metade dos estados visitados ela é menor que isso (`results/agentes/tabela_q_resumo.csv`). Isso tem duas consequências que reaparecem adiante. A primeira é a dificuldade de convergência com passo constante, relatada na seção 6.5: entre ações de valor quase igual, qualquer ruído na estimativa troca a melhor. A segunda é que, em metade dos estados, a ação escolhida depende de diferenças que outro treino, com outra semente, pode inverter; é uma razão provável para a sensibilidade à semente encontrada na seção 8.4.

## Quanto do espaço foi explorado

Sob $M_0$, 214 dos 240 estados foram visitados ao menos uma vez; os 26 restantes são quase todos estados do início do grupo com corte anterior intermediário, entre 0,02 e 0,30, combinação que o grupo quase não produz: no início, o corte ou é alto, porque o saldo é pouco e a concorrência é grande, ou é nulo. A experiência não se distribui por igual: os dez estados mais visitados, todos na primeira metade do grupo e com corte anterior acima de 0,30, concentram 41% das atualizações, e 16 estados visitados têm menos de cem atualizações (Figura 8.2). Nesses, a ação aprendida é pouco confiável, mas pesa pouco em qualquer média ponderada pela frequência. O padrão se repete sob os outros desenhos (Tabela 8.2).

**Figura 8.2 — Concentração da experiência: fração das atualizações por estado, do mais ao menos visitado ($M_0$, semente 0; escala logarítmica).**

![](results/figuras/fig_visitas.png){width=90%}

Fonte: elaborado pelos autores (`results/agentes/visitas_M0_s0_t2.npy`).

Em 84 dos estados visitados sob $M_0$, uma ou mais ações nunca foram atualizadas e mantêm o valor inicial otimista. São, quase sempre, os lances de 0,45 e 0,50 nos estados de liquidez baixa: lances acima de $\lambda_i$ mais o teto do embutido, que nenhuma cota daquele estado podia dar. Na avaliação dos desenhos, isso não tem efeito, porque o agente só escolhe entre as ações que pode dar. Mas a leitura da ação aprendida diretamente da tabela precisa excluir essas células, e a primeira versão das contas de H1 e da convergência não as excluía. A correção está registrada no log do projeto e é tratada abaixo e na seção 8.2.

## A política aprendida sob cada desenho

**Tabela 8.2 — Tabelas aprendidas sob cada desenho (semente 0)**

| | $M_0$ | $M_2$ | $M_3^{rs}(0{,}05)$ | $M_4$ |
|---|---|---|---|---|
| Estados visitados (de 240) | 214 | 208 | 222 | 222 |
| Estados com menos de 100 atualizações | 16 | 14 | 21 | 29 |
| Massa dos 10 estados mais visitados | 0,4092 | 0,4121 | 0,3996 | 0,3973 |
| Distância mediana entre a 1ª e a 2ª ação | 0,00496 | 0,00565 | 0,00657 | 0,00490 |
| Lance aprendido médio | 0,3762 | 0,3846 | 0,3766 | 0,3526 |
| Estados com a mesma ação que sob $M_0$ | — | 0,2886 | 0,3084 | 0,3318 |

Fonte: elaborado pelos autores (`results/agentes/tabela_q_resumo.csv`). Lance médio ponderado pela frequência dos estados; ação aprendida entre as ações efetivamente atualizadas. $M_4$ é definido na seção 8.4.

A Figura 8.3 resume a política: para cada quintil de urgência e cada fase do grupo, o lance aprendido médio. Sob $M_0$, o lance é alto no início para todos, entre 0,35 e 0,43 do crédito, e cai com o prazo. Sob os desenhos de preço uniforme, a forma geral se mantém, mas muda em dois lugares: no fim do grupo, os pouco urgentes passam a ofertar mais, porque sob preço uniforme o vencedor paga o primeiro lance recusado e não a própria oferta; e no terceiro quarto, os urgentes também ofertam mais que sob $M_0$. Sob $M_4$, o lance médio é o mais baixo dos quatro, com a queda concentrada nos menos urgentes, o que é coerente com o peso da espera: quem está há mais tempo no grupo tem mais chance no sorteio e precisa menos do lance.

A troca de regra não desloca a política inteira; reorganiza-a. Só um terço dos estados mantém, sob os desenhos alternativos, a mesma ação aprendida sob $M_0$, embora o lance médio mude pouco, de 0,3762 sob $M_0$ para 0,3846 sob $M_2$. Boa parte dessas trocas são, pelo planalto, trocas entre ações de valor quase igual; as que importam são as que mudam o lance médio de uma faixa inteira da população, visíveis no mapa. É essa reorganização que a premissa de comportamento fixo do capítulo anterior não podia capturar.

**Figura 8.3 — Lance aprendido médio por quintil de urgência e fase do grupo, sob quatro desenhos (semente 0).**

![](results/figuras/fig_tabela_q.png){width=100%}

Fonte: elaborado pelos autores (`results/agentes/tabela_q_gulosa.csv`). Média ponderada pela frequência de cada estado, sobre as faixas de liquidez e de corte anterior.

## A convergência, refeita com a leitura corrigida

O critério de convergência da seção 6.5 compara, a cada 500 episódios, a ação de maior valor de cada estado com a da verificação anterior. Calculado sobre a tabela bruta, ele tratava como ação aprendida, nos estados de liquidez baixa, a célula nunca atualizada, que por definição nunca muda; esses estados contavam sempre como estáveis. Como eles somam 0,4408 da massa de visitas sob $M_0$, a estabilidade acima de 0,999 relatada na primeira versão estava inflada.

Para medir a estabilidade correta, o treino sob $M_0$ na semente 0 foi repetido com o mesmo código, a mesma semente e o mesmo protocolo, acrescentando apenas o cálculo da estabilidade sobre as ações efetivamente atualizadas. A repetição reproduz a curva original número a número até o episódio 5.000 e, a partir daí, se afasta dela: a repetição rodou num ambiente de execução diferente do original, e diferenças de arredondamento na última casa decimal entre ambientes bastam para trocar a melhor ação num estado do planalto, o que muda as escolhas seguintes (`results/agentes/repeticao_M0_s0.csv`). O próprio afastamento confirma a fragilidade descrita acima.

Pela leitura corrigida, a repetição satisfaz o critério registrado: no episódio 15.000, com a exploração no piso, a ação de maior valor está estável em 0,9952 da massa de estados, acima de 0,95. O caminho até lá é menos liso do que a leitura bruta sugeria: entre o episódio 10.000 e o fim, a estabilidade corrigida oscila e chega a 0,9450 numa das verificações (Figura 8.1). A política final da repetição coincide com a do treino original em 0,8802 da massa de estados; o lance aprendido médio é de 0,3733, contra 0,3762, e H1, recalculada sobre a repetição, dá diferença de 0,1022 com a teoria, a mesma decisão (`results/agentes/h1_teste_repeticao_s0.csv`). A conclusão é que o critério de convergência continua satisfeito com a leitura corrigida, mas que a política convergida não é única: em cerca de um terço dos estados, que somam 0,12 da massa de visitas, outro treino com a mesma semente chegou a outra ação.

**Figura 8.1 — Estabilidade da ação aprendida ao longo do treino sob $M_0$ (semente 0).**

![](results/figuras/fig_convergencia.png){width=100%}

Fonte: elaborado pelos autores (`results/agentes/tabela_q_convergencia.csv`). Tentativa 1 e tentativa 2 pela leitura bruta: treinos originais; tentativa 2 pela leitura corrigida: repetição do treino. Linha pontilhada: $\varepsilon$ (eixo à direita).

## O que esta seção sustenta

A tabela aprendida é interpretável: os lances que vencem são distinguidos com clareza dos que não vencem, e a política reage à fase do grupo e ao corte observado, como se esperaria de quem otimiza. Ela também mostra os limites do aprendizado: metade dos estados com ações de valor quase igual e uma parte com pouca experiência. As seções seguintes usam essa política de três modos: para comparar o lance aprendido com a teoria (H1, seção 8.2), para refazer a comparação entre desenhos com o lance adaptado a cada regra (H4, seção 8.3) e para buscar um desenho que domine o vigente mesmo assim (seção 8.4).
