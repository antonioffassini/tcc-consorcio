---
secao: 5.4
titulo: Momentos-alvo para calibração
status: rascunho
responsavel:
insumos:
  - results/fatos_momentos.csv
  - results/calibracao_momentos.csv
  - ESTADO.md 4, 2026-11-09 (partição), 2026-11-16 (SMM) e 2026-11-19 (quarto momento)
  - ESTADO.md 5 item 21 (contaminação)
fontes:
  - results/fatos_momentos.csv
  - results/calibracao_momentos.csv
  - results/h1_teste.csv
excecoes:
paginas_alvo: 3
---

# Momentos-alvo para calibração

O método de momentos simulados escolhe os parâmetros do modelo de modo que certas estatísticas da simulação fiquem próximas das mesmas estatísticas nos dados. A escolha dessas estatísticas é a decisão mais importante da calibração, por duas razões. A primeira é de identificação: um momento só serve se responde aos parâmetros que se quer estimar. A segunda é de validação: a hipótese H1 pede que o modelo reproduza momentos que não usou, e isso só tem valor se a separação entre os dois conjuntos foi feita antes de o modelo ser ajustado. Esta seção apresenta a partição, o motivo de cada momento e as ressalvas sobre a independência entre os dois conjuntos.

## A partição

A partição foi registrada no log do projeto antes do início da calibração e de qualquer cálculo dos momentos de teste no modelo calibrado.

| Momento | Grão | Valor no dado | Papel |
|---|---|---|---|
| Média da fração de lance | administradora × trimestre | 0,7344 | calibração |
| Desvio-padrão da fração de lance | administradora × trimestre | 0,1163 | calibração |
| Mediana da taxa mensal de contemplação | grupo × mês | 0,0051 | calibração |
| Fração dos sorteios que vai a excluídos | administradora × trimestre | 0,734 | calibração (desde a terceira versão) |
| Spearman entre fração de lance e tamanho dos grupos | administradora × trimestre | 0,3161 | teste de H1 |
| Fração de grupos e meses sem contemplação | grupo × mês | 0,0663 | teste de H1 |

Fontes: `results/fatos_momentos.csv` e `results/calibracao_momentos.csv`.

O vetor de calibração $\mu^{\text{cal}}$ reúne os quatro primeiros; o de teste $\mu^{\text{tes}}$, os dois últimos.

## Por que estes momentos

**Média da fração de lance.** É o momento que mais responde ao comportamento de lance. Com mais intensidade de lance (maior $\phi_0$), mais participantes ofertam, mais vagas são preenchidas pelo lance, e a fração sobe.

**Desvio-padrão entre administradoras.** É a contrapartida do fato 1 da seção 4.2.3: o modelo deve gerar a diferença entre administradoras, e não só o nível médio. No modelo atual, ele responde ao peso da urgência no lance, $\phi_1$, que regula quanto a heterogeneidade dos participantes se traduz em lances diferentes, e às cláusulas da sobra de cada administradora, que deixaram de ser calibradas e passaram a vir dos regulamentos (seção 4.1.2).

**Mediana da taxa de contemplação.** Ancora o ritmo total, que depende do saldo do fundo e, portanto, de quanto as restituições a excluídos consomem. A mediana, e não a média, foi escolhida porque a média é sensível aos meses de contemplação concentrada perto do encerramento.

**Fração dos sorteios que vai a excluídos.** Entrou na calibração na terceira versão do modelo, junto com a revisão do modelo pelos regulamentos (seção 4.3.4). Até então, era usada apenas como diagnóstico, fora da partição. É o momento que identifica o teto de restituição $\bar r$, porque esse parâmetro governa quantas excluídas podem ser restituídas por assembleia. A inclusão não tocou os momentos de teste.

**Spearman com o tamanho (teste).** Se o modelo explica a fração de lance pela mecânica do fundo, deve reproduzir sem ajuste a relação entre tamanho do grupo e lance (fato 2 da seção 4.2.3). É o teste mais exigente disponível, porque nenhum parâmetro do modelo foi desenhado para gerá-la.

**Meses sem contemplação (teste).** Depende da distribuição inteira da taxa mensal, e não da mediana, e reflete ao mesmo tempo a idade dos grupos, o saldo e as regras de sorteio.

## Cálculo nos dois lados

Cada momento é calculado da mesma forma no dado e na simulação, no mesmo grão (seção 4.3.1). A incerteza de cada momento é estimada por bootstrap de administradoras, reamostradas com todas as suas observações, porque é nelas que está a dependência dos dados; os erros-padrão resultantes definem os pesos da função objetivo (seção 4.3.2) e entram no teste de H1.

## Ressalvas sobre a independência da partição

A partição foi fixada antes do ajuste, mas não antes de qualquer contato do modelo com os dados. Duas ressalvas são declaradas desde já e retomadas nas seções 4.3.5 e 6.3.

A primeira diz respeito à fração de meses sem contemplação. A primeira rodada do protótipo já havia mostrado uma distância grande nesse número, e essa distância motivou em parte a revisão das regras de vagas e de exclusão no passo seguinte. O momento está, portanto, parcialmente contaminado: a estrutura do modelo foi ajustada, ainda que indiretamente, para aproximá-lo. O teste de H1 nesse momento é mais fraco que o do Spearman, e a regra de rejeição registra uma versão só com o Spearman (seção 4.3.5).

A segunda diz respeito à revisão do modelo que deu origem à terceira versão. Ela foi motivada pela leitura dos regulamentos, mas feita depois de conhecido o resultado do teste de H1 da versão anterior, em que o Spearman simulado ficou perto de zero. O teste da versão revisada não é cego, e o valor de $J$ relatado na seção 4.3.5 deve ser lido com esse desconto.
