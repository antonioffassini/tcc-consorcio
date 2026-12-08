---
secao: 4.2
titulo: Heterogeneidade dos participantes
status: rascunho
responsavel:
insumos:
  - decisões do log
  - ESTADO.md 4, 2026-11-15 (heterogeneidade em três camadas; forma das vagas) e 2026-11-19 (revisão pelos regulamentos)
  - ESTADO.md 5 itens 8, 18, 26, 31 e 35; 4, 2026-11-22 (η pelos regulamentos; nova base da urgência)
  - src/sim/grupo.py, src/sim/painel.py
fontes:
  - results/parametros_modelo.csv
  - results/fatos_momentos.csv
  - results/g1_identificacao.csv
  - results/arquivo_2026-11-16/calibracao_theta.csv
  - results/sens_invariante/h2_diferencas_sobra.csv
  - results/calibracao_theta.csv
excecoes:
  - 10,50
  - 15,00
  - 2024
  - 2026
  - 14.5.8
  - 9.1.7.5
  - 14.5
  - 35.8
  - 9.1
  - 11.795
  - 285
  - 14.6
  - 9.1.7.3
  - 0,2
  - 0,75
  - 172
paginas_alvo: 3
---

# Heterogeneidade dos participantes

A diferença entre administradoras é o traço mais forte dos dados. No regime posterior à Resolução BCB n. 285/2023, a fração das contemplações de ativas que ocorre por lance tem média de 0,734 e desvio-padrão de 0,116 entre administradoras e trimestres, e 0,94 da sua variância está entre administradoras, e não entre trimestres de uma mesma administradora (`results/fatos_momentos.csv`). O teste de Kruskal-Wallis rejeita a igualdade das distribuições por administradora com folga (estatística 282,4; `results/g1_identificacao.csv`). Um modelo em que todos os grupos fossem iguais reproduziria, no máximo, a média. Esta seção define de onde vem a variação no modelo, em três camadas: a estrutura observada de cada grupo, uma cláusula contratual latente por administradora e os tipos dos participantes.

## Estrutura observada

Cada grupo simulado copia três características de um grupo real do painel por grupo (seção 4.2.1): o prazo $T_g$, o tamanho $N_g$ (mediana das cotas ativas no período) e a idade, isto é, a assembleia em que o grupo se encontrava em cada mês observado. Para cada administradora, sorteiam-se até doze grupos do painel, e os momentos simulados são calculados exatamente nos meses em que o grupo aparece nos dados (seção 4.3.1). Essa camada não tem parâmetro: tudo nela é observado. Ela importa porque parte da diferença entre administradoras vem da composição da carteira. Uma administradora com grupos jovens contempla, no mês típico, de forma diferente de outra com grupos perto do encerramento, independentemente da regra.

## Cláusula contratual latente

A segunda camada é o que o regulamento de cada administradora decide e o Bacen não publica. A Lei n. 11.795/2008 e a Resolução BCB n. 285/2023 deixam ao contrato a forma do sorteio e as regras do lance (seção 4.1.3), e os regulamentos lidos neste trabalho divergem justamente num ponto que afeta a fração de lance: o destino do saldo que sobra depois do lance. Em três dos quatro contratos, a sobra vai a novos sorteios entre as ativas na mesma assembleia [@portoseguro2025regulamento, art. 35.8; @itau2024condicoes, cl. 14.5.8; @sicredi2026regulamento]; no do Santander, o saldo que não basta para uma contemplação passa à assembleia seguinte [@santander2026regulamento, cl. 9.1.7.5]. Quando a sobra é sorteada, cada assembleia com saldo folgado gera contemplações por sorteio além da prevista, e a fração de lance da administradora cai.

O modelo representa essa cláusula como uma variável binária por administradora, e todos os grupos de uma administradora seguem a mesma cláusula, o que reproduz a estrutura dos dados, em que a variação está entre administradoras. Para as quatro administradoras cujo regulamento trata do tema, a cláusula é a do contrato: Porto Seguro, Itaú e Sicredi sorteiam a sobra, e o Santander a leva à assembleia seguinte. As demais recebem a cláusula de sorteio com probabilidade $\eta_0 = 0{,}75$, a proporção observada entre esses quatro contratos, sorteada por administradora com semente fixa (`results/parametros_modelo.csv`).

## Tipos dos participantes

A terceira camada é a dos tipos, informação privada de cada participante. A urgência $\theta_i$ mede quanto o participante valoriza receber o crédito mais cedo e é lida como taxa anual de desconto: o fator de desconto implícito é $\delta_i = e^{-\theta_i}$ por ano. A liquidez $\lambda_i$ é o montante, em frações do crédito, de que o participante dispõe para ofertar lance livre. As distribuições são

$$
\theta_i \sim F_\theta = \text{LogNormal}(\log 0{,}2,\ 0{,}5),
\qquad
\lambda_i = \bar\lambda\, u_i,\quad u_i \sim \text{Beta}(2, 5),\quad \bar\lambda = 0{,}6,
$$

sorteadas de forma independente entre si e entre participantes (`results/parametros_modelo.csv`). O participante que entra pela recolocação de uma vaga recebe um tipo novo, sorteado das mesmas distribuições.

A escala de $F_\theta$ foi ancorada em ordem de grandeza financeira. Como $\theta_i$ é uma taxa anual contínua, a mediana de 0,2 corresponde a descontar a espera a cerca de 22% ao ano: a taxa básica de juros da economia, cuja meta ficou entre 10,50% e 15,00% ao ano de julho de 2024 a junho de 2026 [@bcb2026selic], mais um prêmio pela pressa. Numa versão anterior do modelo, a mediana era 1, o que equivale a cerca de 172% ao ano, valor implausível para quem compra um imóvel. A troca de escala foi feita antes de qualquer nova comparação, e seu efeito foi isolado. Multiplicando $\theta$ por 0,2 e dividindo $\phi_1$ por 0,2, o termo $\phi_1\theta_i$ da política da seção 4.1.1 fica igual, e os lances, com os mesmos números aleatórios, são idênticos. As contemplações, a dispersão da espera, a estabilidade do fundo e o tempo de restituição ficam iguais por construção; só o bem-estar muda, porque a espera passa a ser descontada a uma taxa menor. Era o único critério que podia mudar, e o sinal das diferenças entre desenhos não mudou: os que ganhavam bem-estar continuaram ganhando, e os que perdiam continuaram perdendo, com diferenças absolutas menores (`results/sens_invariante/h2_diferencas_sobra.csv`).

A lognormal dá urgência positiva com cauda à direita, e a Beta reescalada concentra a liquidez em valores baixos. A independência entre urgência e liquidez é uma simplificação: é plausível que quem tem mais urgência tenha menos reserva.

O lance embutido atenua a restrição de liquidez. Com teto $\bar b^{e} = 0{,}3$, valor fixado nos regulamentos que o explicitam [@itau2024condicoes, cl. 14.6; @santander2026regulamento, cl. 9.1.7.3], um participante sem liquidez nenhuma ainda pode ofertar até 30% do crédito, à custa de receber menos.
