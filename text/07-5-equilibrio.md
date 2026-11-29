---
secao: 7.5
titulo: Lance aprendido e teoria estática
status: rascunho
responsavel:
insumos:
  - results/agentes/
  - ESTADO.md §4, 2026-11-22 (critério de H1, protocolo dos agentes, tentativas 1 e 2), escritos antes de rodar
  - src/analysis/agentes_rl.py
fontes:
  - results/agentes/h1_teste.csv
  - results/agentes/h1_detalhe.csv
  - results/agentes/treino_M0_s0_t2.csv
  - results/agentes/treino_M0_s1_t2.csv
  - results/agentes/h1_teste_argmax_bruto.csv
  - results/agentes/h1_detalhe_argmax_bruto.csv
excecoes:
  - 0,05
  - 200
  - 15.000
paginas_alvo: 3
---
# Lance aprendido e teoria estática

A hipótese H1 pergunta se o lance de participantes que aprendem sob a regra vigente pode ser descrito pela teoria estática de leilões. Se pudesse, o trabalho não precisaria de agentes nem de simulação para prever o comportamento. Esta seção compara o lance aprendido sob $M_0$, lido da tabela da seção anterior, com a previsão estática registrada antes do treino.

## A previsão estática

A previsão para cada participante é $b^{st}_i = \min(\lambda_i + \bar b^e,\ v_i)$, com $v_i = 1 - e^{-\theta_i \bar w_i/12}$. O valor $v_i$ é o ganho de ser contemplado agora em vez de esperar o sorteio, cuja espera esperada $\bar w_i$ é a metade dos meses restantes no grupo. Com muitos ofertantes, o lance de equilíbrio no leilão de primeiro preço com valores privados se aproxima do próprio valor, e a liquidez mais o teto do embutido limitam o quanto se pode ofertar. É a resposta que a teoria clássica daria sem modelar o fundo, a repetição das assembleias nem o efeito de cada contemplação sobre os demais. Para o cálculo, os meses restantes usam o prazo típico de 200 assembleias.

## Resultado

A diferença absoluta média entre o lance aprendido e a previsão estática, ponderada pela frequência com que cada estado é visitado, é de 0,0992 crédito na primeira semente e de 0,1097 na segunda, acima do limiar registrado de 0,05 (`results/agentes/h1_teste.csv`). Pelo critério, **H1 é aceita**: a teoria estática não descreve o lance aprendido. Em média, os agentes ofertam 0,3762 do crédito contra 0,4354 da previsão, cerca de seis pontos percentuais abaixo.

O número difere do que constava na primeira versão deste resultado, que lia a ação aprendida como o máximo bruto da tabela e por isso contava, em estados de pouca liquidez, lances que nenhum agente daquele estado podia dar (seção 8.1). Corrigida a leitura, a decisão não muda e a diferença aumenta: a primeira leitura dava 0,0721 e 0,0707 nas duas sementes, com o lance aprendido acima da teoria (`results/agentes/h1_teste_argmax_bruto.csv`).

A média esconde um padrão que aparece quando se separa a população por urgência e pelo momento do grupo.

**Tabela 7.13 — Lance aprendido e previsão estática por quintil de urgência e fase do grupo (semente 0)**

| Quintil de urgência | Fase do grupo | Previsão estática | Lance aprendido | Diferença |
|---|---|---|---|---|
| 1º (menos urgente) | início | 0,4396 | 0,3996 | −0,0399 |
| 1º | terceiro quarto | 0,2687 | 0,2020 | −0,0668 |
| 1º | fim | 0,0988 | 0,1256 | 0,0268 |
| 3º | início | 0,4711 | 0,3303 | −0,1409 |
| 3º | terceiro quarto | 0,4194 | 0,2544 | −0,1650 |
| 5º (mais urgente) | início | 0,4710 | 0,4168 | −0,0542 |
| 5º (mais urgente) | terceiro quarto | 0,4681 | 0,1706 | −0,2974 |
| 5º (mais urgente) | fim | 0,2968 | 0,0731 | −0,2237 |

Fonte: elaborado pelos autores (`results/agentes/h1_detalhe.csv`). "Início" = mais de três quartos do prazo pela frente; "terceiro quarto" = entre um quarto e metade; "fim" = menos de um quarto.

O lance aprendido fica abaixo da previsão em 19 das 20 combinações de urgência e fase. A distância é pequena no início do grupo e para os menos urgentes, e grande para os mais urgentes na segunda metade do grupo, onde chega a quase trinta pontos percentuais do crédito. A teoria estática faz o lance crescer com a urgência em qualquer fase, porque o valor de antecipar a contemplação cresce com ela; o lance aprendido quase não depende da urgência depois do início, e cai com o prazo restante mais depressa que a teoria.

Duas leituras são compatíveis com o resultado, e nenhuma foi testada separadamente. A primeira é a do próprio mecanismo: na regra vigente, cada vencedor paga o próprio lance, e o participante aprende que ofertas abaixo do valor ainda vencem com frequência, porque o saldo disponível e a concorrência mudam de uma assembleia para outra e o menor lance vencedor anterior lhe diz onde está o corte. Banchio e Skrzypacz [-@banchio2022artificial] observam o mesmo afastamento para baixo em leilões de primeiro preço repetidos entre algoritmos de Q-learning. A segunda é a do sorteio, que a teoria estática trata só como espera média: na segunda metade do grupo, a chance de ser sorteado nas assembleias restantes é alta, e o ganho de um lance caro diminui. A tabela da seção anterior mostra por que o lance aprendido é tão pouco sensível à urgência nessa fase: o valor estimado das ofertas que não vencem é quase igual, e só o lance que vence se destaca.

**Figura 7.4 — Lance aprendido e previsão estática ao longo do grupo, nos quintis extremos de urgência (semente 0).**

![](results/figuras/fig_h1.png){width=100%}

Fonte: elaborado pelos autores (`results/agentes/h1_detalhe.csv`).

## Alcance

O resultado diz que, no ambiente calibrado, um participante que otimiza não segue a regra estática, e que a diferença é moderada na média e grande em partes da população. Ele não diz que os participantes reais se comportam como os agentes: os agentes não foram calibrados aos dados (seção 6.5). O papel de H1 no trabalho é justificar que a avaliação dos desenhos com comportamento adaptado, nas seções seguintes, precisa de simulação.
