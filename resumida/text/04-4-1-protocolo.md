---
secao: 7.1
titulo: Protocolo da comparação
status: rascunho
responsavel:
insumos:
  - Makefile
  - requirements.txt
  - ESTADO.md 4 (registro de decisões e critérios antes dos resultados)
fontes:
  - results/calibracao_config.csv
  - results/h2_config_sobra.csv
excecoes:
  - 20261116
paginas_alvo: 2
---
# Protocolo da comparação

Com o modelo calibrado e validado na seção 4.3, a segunda parte do experimento estático compara o desenho vigente com as alternativas da seção 4.1.3, mantendo a política de lance calibrada igual sob todos os desenhos. Um resultado de simulação só vale se outra pessoa consegue reproduzi-lo a partir dos mesmos dados, e uma comparação entre desenhos só vale se a regra que decide o vencedor foi fixada antes de se saber quem venceu. Esta seção descreve como o trabalho tratou as duas exigências: a ordem dos passos, o registro prévio, o protocolo de escolha e teste, as sementes e a cadeia que leva do dado ao texto.

## Ordem dos passos e registro prévio

O trabalho seguiu a ordem abaixo, e cada etapa só começou depois de registrada, no log de decisões do projeto, a regra que a governa. O log é um arquivo versionado no repositório, com data, decisão, motivo e autor de cada entrada.

1. construção dos painéis a partir dos dados brutos (seção 4.2.2);
2. cálculo dos fatos estilizados e partição dos momentos em calibração e teste, registrada antes da calibração (seção 4.2.4);
3. especificação do modelo e dos mecanismos, com os testes da seção 4.3.3;
4. calibração (seção 4.3.2), refeita na terceira e na quarta versão, depois das revisões do modelo;
5. registro da regra de rejeição de H1, depois teste de H1 (seção 4.3.5);
6. registro dos critérios, da regra de dominância e da família de desenhos, depois comparação com comportamento fixo (H2, seções 4.4.2 e 4.4.3);
7. registro do protocolo dos agentes e dos critérios de convergência, depois treino e teste de H3 (seções 5.1.1 a 5.2.1);
8. registro de uma família de desenhos robustos ao aprendizado, depois escolha e teste (seção 5.2.2).

O Apêndice A lista as decisões da pesquisa na ordem em que foram tomadas, cada uma marcada como anterior ou posterior ao resultado que governa. A ordem não foi cega em três pontos, todos registrados e declarados nas seções 4.3.5, 5.2.2 e 6.3: a revisão do modelo depois de conhecido o primeiro teste de H1; a reabertura dos experimentos na quinta fase, depois da data de congelamento prevista no plano, para incorporar as cláusulas dos regulamentos; e a formulação da busca da seção 5.2.2 depois de conhecido o resultado de H3.

## Escolher num conjunto, testar em outro

Quando uma família de desenhos é comparada ao vigente, uma variante pode vencer por acaso nos grupos em que foi comparada. Para separar o desenho bom do desenho com sorte, o trabalho usa a mesma lógica da separação entre treino e teste em aprendizado de máquina (Figura 4.5). A família é registrada antes de qualquer rodada; a escolha é feita no conjunto A, o desenho calibrado com suas três réplicas; o teste é feito no conjunto B, com três desenhos de grupos novos e sementes de simulação novas; e a robustez é verificada em sorteios dos parâmetros calibrados e, quando aplicável, em outras formas da distribuição de urgência e outras sementes de treino dos agentes.

**Figura 4.5 — Protocolo de escolha e teste dos desenhos.**

![](results/figuras/fig_conjuntos.png){width=100%}

Fonte: elaborado pelos autores.

**Algoritmo 3 — Comparação de um desenho com o vigente (`src/analysis/comparacao.py`)**

```
entrada: desenho M, vigente M0, conjunto de grupos (A ou B), política de lance
1  para cada réplica r e cada grupo g:              # números aleatórios comuns
2      resultado_M  ← simula g sob M  com a semente de (g, r)
3      resultado_M0 ← simula g sob M0 com a mesma semente
4      d_g ← critérios(resultado_M) − critérios(resultado_M0)
5  D ← média ponderada de d_g (pesos: representação da administradora no painel)
6  repita 500 vezes:                               # bootstrap de administradoras
7      reamostra as administradoras com reposição;  D_b ← média ponderada de d_g
8  IC de 95% de cada critério ← percentis 2,5 e 97,5 de D_b
9  M domina M0 se nenhum critério tem IC inteiro do lado desfavorável
              e ao menos um tem IC inteiro do lado favorável
saída: D, IC e veredito de dominância
```

O bootstrap reamostra administradoras, e não grupos, porque os grupos de uma mesma administradora compartilham regulamento e clientela e não são observações independentes. A regra de dominância trata como empate o critério cujo intervalo cruza o zero.
