---
secao: 7.3
titulo: Robustez da ordenação
status: rascunho
responsavel:
insumos:
  - results/
  - ESTADO.md 4, 2026-11-19 (regra de robustez de H2) e 2026-11-22 (nova base, rodada invariante, conjuntos A e B, corte das sensibilidades); 5 itens 29, 33 e 34
fontes:
  - results/sens_forma_ajuste.csv
  - results/sens_forma_relativas.csv
  - results/sens_mistura/calibracao_momentos.csv
  - results/sens_gamma/calibracao_momentos.csv
  - results/texto_2211_apresentacao.csv
  - results/h2_robustez_resumo_sobra_reg.csv
  - results/h2_relativas_sobra_reg.csv
  - results/m3_relativas_B.csv
  - results/h2_relativas.csv
  - results/h2_robustez_resumo.csv
  - results/sens_invariante/h2_diferencas_sobra.csv
excecoes:
  - 172
  - 0,05
  - 0,2
  - 0,5
paginas_alvo: 4
---

# Robustez da ordenação

A hipótese H2 tem duas partes: existe um desenho que domina o vigente, e essa ordenação é robusta à incerteza de calibração compatível com os dados. A seção 4.4.2 tratou da primeira. Esta seção trata da segunda por três vias: repetindo a comparação em parâmetros sorteados do bootstrap de calibração, comparando as versões anteriores do modelo, que diferem da atual justamente nas regras contratuais revistas, e trocando a forma da distribuição de urgência. A mudança de escala da urgência, que não altera o comportamento, foi tratada na seção 4.1.2.

## Incerteza de calibração

A comparação foi repetida em dez estimativas de $\Theta$ sorteadas entre as do bootstrap de calibração (seção 4.3.2), com uma réplica cada. A regra, registrada antes, exige que em pelo menos oito dos dez sorteios nenhuma estimativa pontual de critério piore mais que 1% do nível de $M_0$ e ao menos uma melhore mais que 1%. A Tabela 4.11 resume os dez sorteios.

**Tabela 4.11 — Robustez: dez sorteios de $\Theta$, em % do nível de $M_0$**

| Desenho | Amostra | Dominância pontual | Bem-estar, mín. a máx. | Dispersão, mín. a máx. |
|---|---|---|---|---|
| $M_1$, $\beta=0{,}5$ | calibrada | 2 de 10 | −1,27 a −0,79 | −2,78 a −1,96 |
| $M_1$, $\beta=1$ | calibrada | 0 de 10 | −2,07 a −1,43 | −4,51 a −3,34 |
| $M_1$, $\beta=2$ | calibrada | 0 de 10 | −2,83 a −2,16 | −6,47 a −5,10 |
| $M_2$ | calibrada | 7 de 10 | 0,11 a 1,76 | 0,10 a 1,25 |
| $M_2$ | conjunto B | 6 de 10 | 0,35 a 1,87 | 0,24 a 1,67 |
| $M_3^{rs}(0{,}05)$ | conjunto B | **8 de 10** | 0,11 a 2,14 | −3,63 a 1,23 |

Fonte: elaborado pelos autores (`results/h2_robustez_resumo_sobra_reg.csv`).

$M_1$ perde bem-estar em todos os sorteios. $M_2$ ganha bem-estar em todos, mas aumenta a dispersão em todos, e essa piora passa do limiar em três ou quatro dos dez: não atinge os oito exigidos. $M_3^{rs}(0{,}05)$ domina pontualmente em oito dos dez sorteios e passa na regra. Nos dois restantes, a dispersão sobe acima de 1%: é o ponto frágil do desenho, como já era o de $M_2$.

Com a dominância no conjunto B pela regra do intervalo (seção 4.4.2) e a robustez de oito em dez, **$M_3^{rs}(0{,}05)$ cumpre as duas partes de H2**. $M_2$ e $M_1$ não cumprem nenhuma.

## Versões anteriores do modelo

A segunda via muda a estrutura, e não os parâmetros. Na segunda versão, ativas e excluídas disputam o mesmo sorteio, o número de sorteios por assembleia varia entre administradoras e a sobra fica no fundo. Nela, $M_2$ dominava $M_0$ pela regra do intervalo e de forma robusta, com ganho de bem-estar de 2,56% (`results/h2_relativas.csv`). Na versão atual, o mesmo $M_2$ não domina: o que muda de sinal entre as versões é o efeito sobre a dispersão da espera.

A comparação separa o que é estável do que depende da estrutura. São estáveis, em todas as versões, o ganho de bem-estar do preço uniforme, a redução da instabilidade do fundo e a perda de bem-estar de $M_1$. O que depende das regras contratuais é o efeito sobre a dispersão, e é exatamente ele que $M_3$ corrige ao mandar a sobra a sorteio.

## Forma da distribuição de urgência

A lognormal de $F_\theta$ não tem fundamento empírico específico no consórcio. Para medir quanto o resultado depende dela, o modelo foi recalibrado com duas formas alternativas de mesma mediana aproximada: uma Gamma de forma 2 e média 0,2, de cauda mais curta, e uma mistura de dois tipos, com 0,4 dos participantes de urgência 0,6 e o restante de urgência 0,14. O protocolo é simplificado: uma réplica de calibração, $\phi_1$ fixo no valor da base e comparação apenas de $M_2$ e $M_3^{rs}(0{,}05)$. Por usar uma réplica e $\phi_1$ fixo, o protocolo produz, também para a lognormal, valores de $Q$ e de Wald diferentes dos das Tabelas 4.1 e 4.4. A Tabela 4.12 mostra a aderência de cada forma aos dados e a comparação de $M_3^{rs}(0{,}05)$ com $M_0$ sob cada uma.

**Tabela 4.12 — Formas alternativas de $F_\theta$: aderência aos dados e comparação de $M_3^{rs}(0{,}05)$ com $M_0$, em % do nível de $M_0$ sob cada forma (IC de 95%)**

| Forma | $Q$ no ótimo | Wald (H1) | Rejeitada em H1? | $\mathcal{W}$ | $\mathcal{E}$ | Domina? |
|---|---|---|---|---|---|---|
| Lognormal | 2,79 | 1,62 | não | ver Tabela 4.9 | ver Tabela 4.9 | sim |
| Gamma | 4,76 | 4,46 | não | 1,53 (1,25; 1,74) | 1,10 (0,75; 1,43) | não |
| Mistura | 8,55 | 7,29 | sim | 5,68 (5,03; 6,40) | 12,64 (11,51; 13,70) | não |

Fonte: elaborado pelos autores (`results/sens_forma_ajuste.csv`, `results/sens_forma_relativas.csv`). Protocolo simplificado; $Q$ com os momentos simulados diretamente no ponto calibrado; limiar do Wald 5,99. Sob as duas formas alternativas, $M_2$ também não domina.

A forma deve ser escolhida pela aderência aos dados, e não pelo resultado da comparação. A lognormal tem o melhor ajuste e o melhor desempenho nos momentos reservados; a mistura é rejeitada no teste conjunto, e a Gamma, embora não rejeitada, ajusta pior. Pela regra registrada antes desta rodada, mas depois de conhecida a comparação de desenhos sob as formas alternativas (Apêndice A), a lognormal é mantida como referência, mas o teste tem pouco poder e a Gamma não pode ser descartada.

Sob as duas formas, $M_3^{rs}(0{,}05)$ deixa de dominar $M_0$, e pelo mesmo motivo: o ganho de bem-estar permanece, com o intervalo inteiro do lado favorável, mas a dispersão da espera passa a piorar. A redução da instabilidade perde significância sob a Gamma e se mantém sob a mistura. Não se buscou outro lance mínimo sob cada forma.

## O que o experimento estático sustenta

O resultado não rejeita H2, mas a qualifica. A regra registrada exigia robustez à incerteza dos parâmetros calibrados, e essa parte é cumprida; a forma da distribuição de urgência não fazia parte dela, e a lognormal é a forma que os dados preferem. A dominância de $M_3^{rs}(0{,}05)$ é, assim, condicional a essa escolha. O que sobrevive a todas as variações desta seção é mais estreito: o preço uniforme aumenta o bem-estar e, na maior parte dos casos, a estabilidade do fundo; o ponto frágil é a dispersão da espera, neutra sob a lognormal e pior sob as formas alternativas. O Capítulo 5 mostra que a adaptação do lance à regra produz o mesmo efeito por outro caminho, e é esse ponto frágil comum que orienta a busca da seção 5.2.2.
