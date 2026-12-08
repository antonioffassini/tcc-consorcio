---
secao: 4.3
titulo: Regras de contemplação como mecanismo parametrizado
status: rascunho
responsavel:
insumos:
  - decisões do log
  - ESTADO.md 4, 2026-11-15, 2026-11-16 e 2026-11-19 (sequência da assembleia, excluídas, sobra, embutido, M1, M2, política fixa)
  - ESTADO.md 5 itens 23, 26 e 35 (admissibilidade; regulamentos); 4, 2026-11-22 (família M3)
  - src/sim/regras.py
  - src/sim/grupo.py
fontes:
  - results/calibracao_momentos.csv
excecoes:
  - 14.5
  - 9.1
  - 11795
  - 11.795
  - 285
  - 30
  - 14.6
  - 14.5.8
  - 35.8
  - 9.1.7.3
paginas_alvo: 5
---

# Regras de contemplação como mecanismo parametrizado

A comparação entre desenhos de contemplação só faz sentido se os desenhos diferirem naquilo que se quer avaliar e em mais nada. Esta seção fixa essa condição. O mecanismo $M$ é decomposto em três partes: a restrição de recursos e a ordem das operações na assembleia, que são as mesmas para todos os desenhos; a regra de sorteio das cotas ativas; e a regra de lance. O mecanismo vigente $M_0$ e as alternativas avaliadas, $M_1$, $M_2$ e a família $M_3$, diferem apenas na segunda ou na terceira parte. Antes disso, define-se o que torna uma alternativa admissível, já que a hipótese H2 só se refere a desenhos admissíveis sob a regulação vigente.

## A assembleia no modelo

Em cada assembleia $t$, o fundo comum dispõe do saldo $R_t$, medido em frações do crédito $C$. A norma fixa três restrições que valem para qualquer desenho. A contemplação está condicionada à existência de recursos suficientes no grupo, tanto para a entrega do crédito quanto para a restituição aos excluídos (art. 23 da Lei n. 11.795/2008) [@brasil2008lei11795]; por isso o número de vagas $g_t$ é um resultado de $R_t$ e das ofertas, e não um parâmetro do desenho. O lance só pode ser realizado depois das contemplações por sorteio previstas para a assembleia, ou se estas não ocorrerem por falta de recursos (art. 12, I, da Resolução BCB n. 285/2023) [@bcb2023res285]. E concorrem à contemplação apenas o consorciado ativo e os excluídos, estes para efeito de restituição dos valores pagos (arts. 21 e 22, § 2º, da Lei).

O restante da sequência é definido pelo contrato de adesão, e o modelo segue o que se observou em regulamentos de grupos de imóveis de quatro administradoras [@portoseguro2025regulamento; @itau2024condicoes; @sicredi2026regulamento; @santander2026regulamento]. Em três deles, o sorteio das cotas excluídas é separado e posterior ao das ativas; no da Sicredi, ativas e excluídas disputam o mesmo sorteio. Nenhum fixa o número de sorteios por assembleia, que fica condicionado ao saldo do fundo. Quanto aos recursos que sobram depois do lance, três contratos os destinam a novos sorteios entre as ativas na mesma assembleia, e um os leva à assembleia seguinte. O novo sorteio ocorre quando não há mais oferta de lance [@portoseguro2025regulamento, art. 35.8] ou quando os lances não bastam para usar o saldo [@itau2024condicoes, cl. 14.5.8]. O Santander fixa ainda um lance mínimo de 10% do valor da cota [@santander2026regulamento, cl. 9.1.7.3], elemento que o desenho vigente modelado não inclui.

Com base nisso, a assembleia simulada segue cinco etapas:

1. arrecadação das parcelas das cotas adimplentes;
2. sorteio de uma cota ativa elegível ($\kappa_g = 1$), que recebe o crédito se o saldo o cobre;
3. sorteio de cotas excluídas ainda não restituídas, separado do anterior: a primeira restituição ocorre se houver saldo, e as seguintes enquanto a soma restituída na assembleia não ultrapassar $\bar r$ créditos;
4. lance sobre o saldo residual;
5. se o contrato da administradora o prevê, novos sorteios entre as ativas enquanto o saldo cobrir um crédito; caso contrário, o saldo passa à assembleia seguinte.

O teto $\bar r$, inspirado no limite por assembleia que um dos contratos impõe às devoluções, é calibrado (seção 4.3.2); o destino da sobra é cláusula da administradora (seção 4.1.2).

O lance vencedor é destinado à amortização de prestações vincendas (art. 12, parágrafo único, da Resolução) e, quando embutido, é deduzido do crédito a ser entregue (art. 13, parágrafo único) [@bcb2023res285]. A saída líquida do fundo por vencedor que oferta $b$ é $1-b$ (seção 4.1.1).

## Critério de admissibilidade

A Lei remete ao contrato a forma da contemplação: ela ocorre por sorteio ou por lance, "na forma prevista no contrato de participação em grupo de consórcio, por adesão" (art. 22, § 1º) [@brasil2008lei11795]. A Resolução repete a remissão ao exigir que o contrato estabeleça as condições para concorrer à contemplação por sorteio e sua forma, bem como as regras da contemplação por lance (art. 2º, XII) [@bcb2023res285]. Nenhum dos dois textos exige sorteio equiprovável, nem que o vencedor do lance pague exatamente o que ofertou.

Este trabalho adota, então, o seguinte critério: um desenho alternativo é admissível se altera apenas o que a norma delega ao contrato — a forma do sorteio e as regras do lance — e preserva quem concorre, a condição de recursos, a precedência do sorteio e o destino do lance. O critério é uma leitura dos textos normativos, e não uma interpretação firmada por regulador ou tribunal.

## O mecanismo vigente, $M_0$

Em $M_0$, todo sorteio entre ativas é uniforme: cada cota elegível tem a mesma probabilidade de ser escolhida, independentemente de quando entrou no grupo. O sorteio de excluídas também é uniforme entre elas. O lance segue a regra de pagamento pelo próprio lance (*pay-as-bid*): as ofertas são ordenadas por percentual, e a de maior percentual é contemplada se $R_t \ge 1-b$; o saldo é atualizado e a seguinte é examinada. Cada vencedor amortiza exatamente o que ofertou.

## $M_1$: sorteio das ativas ponderado pela espera

$M_1$ altera apenas o sorteio entre ativas. Cada cota elegível $i$ recebe peso $(1+a_{i,t})^{\beta}$, em que $a_{i,t}$ é o número de meses desde a sua entrada no grupo, e a probabilidade de ser sorteada é o seu peso dividido pela soma dos pesos dos elegíveis. Com $\beta = 0$, $M_1$ coincide com $M_0$; o valor de referência é $\beta = 1$, e a seção 4.4 avalia também $\beta = 0{,}5$ e $\beta = 2$.

Como o grupo é aberto (seção 4.1.1), convivem nele cotas que entraram em momentos diferentes, e no sorteio uniforme quem entrou ontem tem a mesma chance de quem espera há anos. $M_1$ desloca a probabilidade para quem espera há mais tempo e afeta diretamente a dispersão do tempo de espera (seção 4.1.4). O peso não é manipulável pelo participante, que não escolhe quando entrou no grupo, e não altera nenhum dos elementos que o critério de admissibilidade preserva.

## $M_2$: lance de preço uniforme

$M_2$ mantém o sorteio uniforme e muda a regra de pagamento do lance. As ofertas continuam ordenadas por percentual, e as $k$ maiores vencem. Todas pagam o mesmo preço, $p^{u}_t$, igual à maior oferta recusada, isto é, a $(k+1)$-ésima maior oferta; se não houver oferta recusada, o preço é nulo.

O número de vencedores passa a depender do preço. Cada vencedor amortiza $p^{u}_t$ — com a parte livre até o que ofertou de livre e o restante com embutido — e recebe $1$ menos a parte embutida. A saída líquida do fundo por vencedor é $1-p^{u}_t$, igual para todos. Denotando por $b_{(k+1)}$ a $(k+1)$-ésima maior oferta, a disputa com $k$ vencedores é viável se

$$
R_t \;\ge\; k\,\bigl(1-b_{(k+1)}\bigr).
$$

Como $b_{(k+1)}$ não cresce com $k$, o lado direito cresce com $k$, e $g^b_t$ é o maior $k$ que satisfaz a desigualdade.

Sob as mesmas ofertas, $M_2$ contempla por lance no máximo tantas cotas quanto $M_0$: o preço menor pago pelos vencedores custa vagas, porque entra menos dinheiro no fundo por contemplação.

A motivação de $M_2$ vem da teoria de leilões (seção 3.3): com uma vaga, $M_2$ é o leilão de segundo preço, em que ofertar o próprio valor é estratégia dominante, e $M_0$ o de primeiro preço; para vagas múltiplas com quantidade fixada, o preço pela primeira oferta recusada leva ao resultado eficiente [@vickrey1961counterspeculation]. No consórcio essas propriedades valem só de forma aproximada, porque o valor da contemplação depende das assembleias seguintes, a liquidez limita a oferta e, sobretudo, o número de vagas depende do próprio preço.

Quanto à admissibilidade, $M_2$ altera apenas a regra de apuração do lance, que a Resolução delega ao contrato (art. 2º, XII). O "valor do lance vencedor" dos arts. 12 e 13 é lido como o montante que o contrato define como devido pelo vencedor, ponto que a Resolução não trata de forma explícita.

## $M_3$: preço uniforme com reserva e destino da sobra

A comparação com política fixa (seção 4.4.2) mostra que o preço uniforme de $M_2$ cobra menos de cada vencedor e deixa saldo parado no fundo. A família $M_3$ parte de $M_2$ e combina três instrumentos para usar esse saldo, todos admissíveis pelo mesmo critério, porque mexem apenas na forma do lance e do sorteio, que a norma delega ao contrato:

- **preço de reserva $p$**: só concorrem ofertas de ao menos $p$, e o preço pago é $\max(b_{(k+1)}, p)$. É um lance mínimo, como o praticado por uma das administradoras lidas;
- **sorteio obrigatório da sobra**: o saldo que o leilão não usa vai a sorteio entre as ativas na mesma assembleia, em todas as administradoras, como já fazem três dos contratos lidos;
- **peso pela espera**: o sorteio das ativas recebe o peso $(1+a_{i,t})^{\beta}$ de $M_1$, com $\beta$ pequeno.

As onze variantes da família, a regra de escolha entre elas e a separação entre a amostra usada para escolher e a usada para avaliar foram registradas antes da comparação (seção 4.4.2). O preço uniforme é o único dos instrumentos que nenhum dos contratos lidos adota.

## Síntese e o que permanece fixo

O Quadro 4.1 resume os desenhos. Em todos, a sequência da assembleia e o sorteio de excluídas são os da subseção sobre a assembleia no modelo; o destino da sobra também, exceto em $M_3$, que torna obrigatório o sorteio da sobra.

**Quadro 4.1 — Desenhos de contemplação avaliados**

| | Sorteio entre ativas | Lance: quem vence | Lance: quanto paga |
|---|---|---|---|
| $M_0$ | uniforme | maiores ofertas, enquanto $R_t \ge 1-b$ | a própria oferta |
| $M_1$ | peso $(1+a_{i,t})^{\beta}$ | como $M_0$ | como $M_0$ |
| $M_2$ | como $M_0$ | as $k$ maiores, com $R_t \ge k(1-p^{u}_t)$ | $p^{u}_t$, a maior oferta recusada |
| $M_3^{rs}(p)$ | como $M_0$, mais sorteio obrigatório da sobra | as $k$ maiores ofertas de ao menos $p$ | $\max(p^{u}_t, p)$ |

Fonte: elaborado pelos autores.

Um elemento fica fixo entre desenhos por escolha de modelagem, e não por exigência normativa: a política de lance dos participantes, $\pi_\phi$. Mantê-la isola o efeito da regra sobre um comportamento dado, mas não captura a adaptação do comportamento à regra nova. A seção 5.2.1 refaz a comparação com o lance aprendido sob cada desenho.
