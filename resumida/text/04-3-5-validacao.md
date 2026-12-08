---
secao: 6.5
titulo: Validação fora da amostra (H1)
status: rascunho
responsavel:
insumos:
  - results/
  - ESTADO.md 4, 2026-11-16 (regra de H1), 2026-11-19 (revisão; contaminação declarada) e 2026-11-22 (nova base); 5 itens 21, 24, 28 e 34
fontes:
  - results/h1_teste.csv
  - results/arquivo_2026-11-19/h1_teste.csv
  - results/arquivo_2026-11-16/h1_teste.csv
excecoes:
  - 5,99
  - 2,24
  - 1,96
paginas_alvo: 3
---

# Validação fora da amostra (H1)

A hipótese H1 afirma que o modelo calibrado só nos agregados publicados reproduz momentos que não foram usados na calibração. É um teste de especificação no sentido da inferência indireta: se o modelo estiver bem especificado, as estatísticas que ele não foi ajustado para reproduzir devem ficar dentro do erro de medida [@gourieroux1993indirect]. O teste e a regra de decisão foram fixados antes do primeiro resultado.

## O teste

Os momentos de teste $\mu^{\text{tes}}$ são a correlação de Spearman entre fração de lance e tamanho dos grupos e a fração de grupos e meses sem contemplação (seção 4.2.4). A diferença entre simulado e dado é

$$
\Delta = \tilde\mu^{\text{tes}}(\hat\Theta) - \hat\mu^{\text{tes}}.
$$

O Spearman é calculado sobre as frações simuladas por administradora e trimestre, correlacionadas com o tamanho observado dos grupos. A incerteza de $\Delta$ tem três fontes, somadas na covariância $\Sigma$: a do dado, estimada pelo mesmo bootstrap de administradoras da calibração; a de simulação, pela variação entre as três réplicas; e a de $\hat\Theta$, pela variação de $\tilde\mu^{\text{tes}}$ ao longo das estimativas do bootstrap de calibração.

## A regra de decisão

A regra foi registrada no log do projeto antes de qualquer momento de teste ser calculado no modelo calibrado. A estatística é a de Wald,

$$
J = \Delta^\top \Sigma^{-1} \Delta,
$$

comparada à distribuição qui-quadrado com dois graus de liberdade: **H1 é rejeitada se $J$ > 5,99**, nível de 5%. Para cada momento, relata-se também a razão entre a diferença e seu erro-padrão, com limiar de Bonferroni de 2,24.

Junto com a regra, fixou-se uma regra secundária só com o Spearman, porque o outro momento está parcialmente contaminado (seção 4.2.4), e a obrigação de relatar a menor diferença que o teste detectaria com poder de 80%, porque não rejeitar não equivale a confirmar. Nas versões seguintes, a mesma regra foi aplicada sem alteração, mas os testes não são cegos (seção 4.2.4).

## Resultado na versão atual

A Tabela 4.4 traz o teste de H1 na versão atual do modelo.

**Tabela 4.4 — Teste de H1 na versão atual**

| Momento de teste | Dado | Simulado | Diferença | Erro-padrão total | Razão |
|---|---|---|---|---|---|
| Spearman lance × tamanho | 0,3161 | 0,5213 | 0,2053 | 0,1414 | 1,45 |
| Meses sem contemplação | 0,0663 | 0,0472 | −0,0191 | 0,0175 | −1,09 |
| Wald conjunto, $J$ | | | | | 3,119 |

Fonte: elaborado pelos autores (`results/h1_teste.csv`). O valor-p de $J$ na qui-quadrado com dois graus de liberdade é 0,210.

Pela regra registrada, H1 não é rejeitada: $J$ = 3,119, abaixo de 5,99, e nenhuma razão individual passa do limiar de Bonferroni de 2,24. A regra secundária, só com o Spearman, também não rejeita (razão de 1,45, abaixo de 1,96), e o Spearman simulado tem o mesmo sinal do dado.

O modelo gera, sem que isso tenha sido imposto, uma relação positiva entre o tamanho dos grupos da administradora e a fração de contemplações por lance, pela mecânica descrita na seção 4.2.3: com um sorteio previsto por assembleia, o saldo que sobra para o lance cresce com a arrecadação, e a arrecadação cresce com o tamanho do grupo. O modelo exagera essa relação, com correlação de 0,5213 contra 0,3161. Na fração de meses sem contemplação, fica abaixo do dado, com diferença pequena perto do erro.

## O que o teste consegue ver

Não rejeitar não confirma o modelo, e o teste tem pouco poder. A menor diferença no Spearman que ele detectaria com probabilidade de 80% é 0,3959, maior que o próprio valor observado da correlação; na fração sem contemplação, 0,0490 (`results/h1_teste.csv`). A maior parte da incerteza vem do dado: o erro-padrão do Spearman no bootstrap de administradoras é 0,1402, contra 0,0131 dos parâmetros e 0,0124 da simulação.

O teste é, portanto, capaz de rejeitar um modelo que inverta o sinal da relação ou que a anule com folga. Não é capaz de distinguir modelos que acertem o sinal e a ordem de grandeza.

## As três versões

A Tabela 4.5 repete o teste nas três versões calibradas do modelo.

**Tabela 4.5 — Teste de H1 nas três versões calibradas**

| | Segunda versão | Terceira versão | Quarta versão (atual) |
|---|---|---|---|
| Spearman simulado (dado: 0,3161) | 0,0212 | 0,5320 | 0,5213 |
| Razão no Spearman | −1,78 | 1,53 | 1,45 |
| Meses sem contemplação simulado (dado: 0,0663) | 0,0398 | 0,0531 | 0,0472 |
| $J$ | 4,671 | 2,563 | 3,119 |
| Valor-p | 0,0967 | 0,278 | 0,210 |

Fontes: elaborado pelos autores (`results/h1_teste.csv` e resultados arquivados das versões anteriores).

Nenhuma versão é rejeitada pela regra formal. Na segunda, a não rejeição vinha da incerteza, e não da proximidade: o Spearman simulado era quase nulo. Foi esse resultado, junto com a leitura dos regulamentos, que levou à revisão da terceira versão (seção 4.3.4).

## Conclusão sobre H1

H1 não é rejeitada em nenhuma versão, e na atual com concordância no sinal e na ordem de grandeza da relação entre tamanho e lance. Como o teste tem pouco poder e as rodadas posteriores à primeira não são cegas, a afirmação é limitada: o modelo não é contraditado pelos momentos disponíveis, o que basta para usá-lo na comparação entre mecanismos, com a ressalva de que a validação é fraca.
