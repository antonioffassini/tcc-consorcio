---
secao: 8.4
titulo: Um desenho robusto ao aprendizado
status: rascunho
responsavel:
insumos:
  - results/agentes/
  - ESTADO.md 4, 2026-11-22 (critério de H3, protocolo dos agentes), escrito antes de rodar
  - src/analysis/agentes_rl.py
fontes:
  - results/agentes/tabela_q_resumo.csv
  - results/h4_politica/h4_robustez_resumo.csv
  - results/agentes/h4_relativas_B_s1.csv
  - results/agentes/h4_diferencas_A.csv
  - results/agentes/h4_relativas_B.csv
  - results/agentes/h4_relativas_A.csv
  - results/agentes/h3_metricas.csv
  - results/agentes/h3_relativas.csv
  - results/agentes/treino_M2_s0_t2.csv
  - results/agentes/treino_M3rs_p0.05_s0_t2.csv
  - results/m3_relativas_B.csv
  - results/texto_2211_apresentacao.csv
excecoes:
  - 0,3
  - 0,2
  - 1
  - 0,25
  - 0,05
  - 7.500
paginas_alvo: 3
---

# Um desenho robusto ao aprendizado

A rejeição de H3 (seção 5.2.1) deixa uma pergunta que este trabalho formulou só depois de vê-la, e que por isso é tratada como exploratória: existe um desenho admissível que domine o vigente mesmo quando o lance se adapta (hipótese H4)? O diagnóstico de H3 orientou a busca. O atenuante de $M_3^{rs}(0{,}05)$ dependia de os participantes deixarem saldo para o sorteio da sobra, e é justamente isso que o aprendizado desfaz. Um atenuante robusto deve atuar sobre algo que o participante não controla.

Foram registradas, antes de qualquer treino, oito variantes em duas linhas. A primeira é o lance fixo, praticado por algumas administradoras: um percentual postado, e um sorteio entre os que aceitam pagá-lo, à frente do lance livre ou no lugar dele (seção 2.2). Num preço postado, o participante só decide aceitar ou não, e não há lance a sombrear. A segunda é $M_3^{rs}(0{,}05)$ com o sorteio das cotas ativas ponderado pela espera já cumprida, com $\beta$ igual a 0,25 ou 1, como em $M_1$. A segunda linha foi acrescentada, com registro, depois de um teste de fumaça do código. Os agentes foram treinados de novo sob cada variante, a escolha foi feita no conjunto A pela regra de dominância, com desempate pelo maior bem-estar, e o teste, no conjunto B. A Tabela 5.5 mostra as oito variantes no conjunto A.

**Tabela 5.5 — Família de H4 no conjunto A, com lance aprendido, em % do nível de $M_0$**

| Variante | $\mathcal{W}$ | $\mathcal{E}$ | $\mathcal{S}$ | $\mathcal{R}$ | Domina? |
|---|---|---|---|---|---|
| 1 fixo de 0,2 + livre pay-as-bid | 2,81 | 3,18 | 9,43 | 0,84 | não |
| 1 fixo de 0,2 + $M_3^{rs}(0{,}05)$ | 4,57 | 4,94 | 7,75 | 0,91 | não |
| 2 fixos de 0,2 + $M_3^{rs}(0{,}05)$ | 6,90 | 7,50 | 8,89 | 1,65 | não |
| 1 fixo de 0,3 + $M_3^{rs}(0{,}05)$ | 4,03 | 2,99 | 6,60 | 0,68 | não |
| Só fixo de 0,2 | 20,82 | 22,82 | −35,01 | 2,12 | não |
| Só fixo de 0,3 | 18,20 | 16,70 | −21,52 | 1,97 | não |
| $M_3^{rs}(0{,}05)$, espera $\beta = 0{,}25$ | 1,07 | −0,83 | −1,22 | −0,16 | sim |
| $M_3^{rs}(0{,}05)$, espera $\beta = 1$ | −0,16 | −2,97 | −1,51 | −0,18 | sim |

Fonte: elaborado pelos autores (`results/agentes/h4_relativas_A.csv`).

Nenhuma variante de lance fixo domina. Todas aumentam o bem-estar, mas pioram a dispersão e o tempo de restituição, e a espera média cresce entre 2,48 e 12,95 meses (`results/agentes/h4_diferencas_A.csv`). O mecanismo é o mesmo de H3, em forma mais aguda: o preço postado fica abaixo dos lances que os agentes ofertam sob a regra vigente, a arrecadação cai, e o fundo contempla menos cotas por mês. As duas variantes com sorteio ponderado pela espera dominam. Pela regra registrada, a escolhida é a de $\beta = 0{,}25$, que tem o maior bem-estar; ela é chamada $M_4$ daqui em diante.

## O desenho $M_4$

$M_4$ é $M_3^{rs}(0{,}05)$ com uma única mudança, no sorteio das cotas ativas. Cada cota elegível $i$ recebe o peso de $M_1$, $(1+a_{i,t})^{\beta}$, em que $a_{i,t}$ é o número de meses desde a sua entrada no grupo, com $\beta = 0{,}25$; a probabilidade de ser sorteada é o seu peso dividido pela soma dos pesos dos elegíveis. O restante é o de $M_3^{rs}(0{,}05)$: o lance é de preço uniforme, com vencedores entre as ofertas de ao menos 5% do crédito, que pagam $\max(p^{u}_t;\ 0{,}05)$; e o saldo que o lance não consome volta a sorteio entre as ativas na mesma assembleia, sorteio que também usa o peso pela espera. O Quadro 5.1 compara $M_4$ com os desenhos de que deriva.

**Quadro 5.1 — $M_4$ ao lado dos desenhos de que deriva**

| | Sorteio entre ativas | Lance: quem vence | Lance: quanto paga | Sobra |
|---|---|---|---|---|
| $M_0$ | uniforme | maiores ofertas, enquanto $R_t \ge 1-b$ | a própria oferta | conforme o contrato |
| $M_3^{rs}(0{,}05)$ | uniforme | as $k$ maiores ofertas de ao menos 0,05 | $\max(p^{u}_t;\ 0{,}05)$ | sorteio obrigatório |
| $M_4$ | peso $(1+a_{i,t})^{0{,}25}$ | como $M_3^{rs}(0{,}05)$ | como $M_3^{rs}(0{,}05)$ | sorteio obrigatório, com peso |

Fonte: elaborado pelos autores.

O peso da espera atua sobre algo que o participante não controla, já que ninguém escolhe há quantos meses está no grupo, e por isso o aprendizado não pode desfazer seu efeito, ao contrário do que ocorreu com o sorteio da sobra. A admissibilidade é a de $M_1$ e $M_3$. Com $\beta = 0{,}25$, o sorteio continua próximo do uniforme. A Tabela 5.6 traz o resultado no conjunto B e nas verificações secundárias.

**Tabela 5.6 — $M_4$ no conjunto B e nas verificações secundárias, em % do nível de $M_0$ (IC de 95%)**

| Avaliação | $\mathcal{W}$ | $\mathcal{E}$ | $\mathcal{S}$ | $\mathcal{R}$ | Domina? |
|---|---|---|---|---|---|
| Lance aprendido | 0,81 (0,34; 1,38) | −0,93 (−1,40; −0,35) | −1,33 (−3,35; −0,52) | −0,10 (−0,20; 0,02) | sim |
| Política calibrada | 0,15 (−0,07; 0,29) | −2,32 (−3,02; −1,76) | −2,95 (−7,39; −1,07) | −0,15 (−0,29; 0,03) | sim |
| Política calibrada, $F_\theta$ Gamma | 1,43 (0,83; 1,78) | −0,22 (−0,93; 0,36) | −1,95 (−6,62; 1,12) | −0,21 (−0,39; 0,09) | sim |

Fonte: elaborado pelos autores (`results/agentes/h4_relativas_B.csv`).

No conjunto B, com lance aprendido, $M_4$ domina o vigente: aumenta o bem-estar, reduz a dispersão da espera e a instabilidade do fundo, e não piora o tempo de restituição. Pela regra registrada, **H4 não é rejeitada**; as verificações abaixo mostram o quanto esse resultado depende do treino. A dominância se mantém com a política calibrada e, ao contrário do que ocorria com $M_3^{rs}(0{,}05)$, também sob a forma Gamma da urgência. A espera média cresce 1,62%, porque o sorteio passa a favorecer quem espera há mais tempo e o lance mínimo exclui parte dos lances baixos; a espera média não é critério de avaliação, mas o aumento é relatado. O resultado tem dois limites de origem (seção 6.3): H4 foi formulada depois de H3, e o ganho de bem-estar com a política calibrada tem intervalo que cruza o zero.

## Verificações depois do teste

Duas verificações foram decididas depois do teste no conjunto B e são relatadas como saíram. Com a política calibrada, nos dez sorteios dos parâmetros calibrados da seção 4.4.3, $M_4$ domina o vigente em nove (`results/h4_politica/h4_robustez_resumo.csv`), acima do limiar de oito usado para $M_3^{rs}(0{,}05)$. Com uma segunda semente de treino dos agentes, o resultado muda. A Tabela 5.7 traz o resultado com a segunda semente.

**Tabela 5.7 — Variantes com peso da espera, segunda semente dos agentes, conjunto B, em % do nível de $M_0$ (IC de 95%)**

| Variante | $\mathcal{W}$ | $\mathcal{E}$ | $\mathcal{S}$ | $\mathcal{R}$ | Domina? |
|---|---|---|---|---|---|
| $M_4$ ($\beta = 0{,}25$) | 2,46 (1,73; 3,13) | 2,17 (1,50; 2,54) | 0,96 (0,07; 2,92) | −0,02 (−0,11; 0,07) | não |
| $\beta = 1$ | 0,06 (−1,03; 1,29) | −0,21 (−2,19; 1,33) | 0,04 (−1,47; 1,06) | −0,10 (−0,19; −0,01) | sim |

Fonte: elaborado pelos autores (`results/agentes/h4_relativas_B_s1.csv`).

Com a segunda semente, $M_4$ deixa de dominar: o bem-estar sobe mais do que com a primeira, mas a dispersão e a instabilidade pioram, como em $M_3^{rs}(0{,}05)$. A variante com peso mais forte, $\beta = 1$, treinada com a segunda semente só para este diagnóstico, não piora nenhum critério nas duas sementes, mas seu ganho de bem-estar desaparece, e com a segunda semente o único critério que melhora é o tempo de restituição.

A leitura que o conjunto dos resultados sustenta é mais estreita do que a do teste no conjunto B. Pela regra registrada, H4 não é rejeitada, mas a dominância de $M_4$ depende da semente de treino dos agentes. O que se mantém nas duas sementes é uma fronteira: o peso da espera no sorteio troca bem-estar por igualdade na espera, e existe uma intensidade, $\beta = 1$, em que nenhum critério piora em relação ao vigente com o lance aprendido. Um desenho que melhore ao mesmo tempo o bem-estar e a dispersão, com o comportamento adaptado e de forma robusta ao treino, não foi encontrado.

A tabela aprendida ajuda a entender por que a semente pesa tanto aqui. Como mostra a seção 5.1.2, em metade dos estados a melhor ação supera a segunda por menos de 0,005 de utilidade, e outro treino pode inverter a escolha; sob $M_4$, a vantagem sobre o vigente na dispersão é de menos de um ponto percentual, e é coerente que inversões desse tipo bastem para desfazê-la.

## O que o experimento com agentes sustenta

O experimento com agentes muda a conclusão do experimento estático no ponto em que ela era mais frágil. Com o lance adaptado, o preço uniforme continua a aumentar o bem-estar, mas a dispersão da espera piora, e o desenho que dominava o vigente com comportamento fixo deixa de dominá-lo; H3 é rejeitada. A busca exploratória de um desenho robusto a essa adaptação encontrou, no peso da espera no sorteio, um instrumento que troca bem-estar por igualdade na espera, mas não um desenho que melhore os dois de forma robusta ao treino dos agentes. Com os resultados dos dois experimentos reunidos, o Capítulo 6 discute o que eles implicam para a regulação e para os regulamentos das administradoras, as escolhas entre critérios que revelam e os limites do que se pode afirmar a partir deles.
