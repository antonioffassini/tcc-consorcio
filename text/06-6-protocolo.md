---
secao: 6.6
titulo: Protocolo experimental e reprodutibilidade
status: rascunho
responsavel:
insumos:
  - Makefile
  - requirements.txt
  - ESTADO.md §4 (registro de decisões e critérios antes dos resultados)
fontes:
  - results/calibracao_config.csv
  - results/h3_config_sobra.csv
excecoes:
  - 20261116
paginas_alvo: 2
---
# Protocolo experimental e reprodutibilidade

Um resultado de simulação só vale se outra pessoa consegue reproduzi-lo a partir dos mesmos dados, e uma comparação entre desenhos só vale se a regra que decide o vencedor foi fixada antes de se saber quem venceu. Esta seção descreve como o trabalho tratou as duas exigências: a ordem dos passos, o registro prévio, o protocolo de escolha e teste, as sementes e a cadeia que leva do dado ao texto.

## Ordem dos passos e registro prévio

O trabalho seguiu a ordem abaixo, e cada etapa só começou depois de registrada, no log de decisões do projeto, a regra que a governa. O log é um arquivo versionado no repositório, com data, decisão, motivo e autor de cada entrada; o Apêndice B o resume.

1. construção dos painéis a partir dos dados brutos (seção 5.2);
2. cálculo dos fatos estilizados e partição dos momentos em calibração e teste, registrada antes da calibração (seção 5.4);
3. especificação do modelo e dos mecanismos, com os testes da seção 6.3;
4. calibração (seção 6.2), refeita na terceira e na quarta versão, depois das revisões do modelo;
5. registro da regra de rejeição de H2, depois teste de H2 (seções 6.4 e 7.2);
6. registro dos critérios, da regra de dominância e da família de desenhos, depois comparação com comportamento fixo (H3, seções 7.3 e 7.4);
7. registro do protocolo dos agentes e dos critérios de convergência, depois treino e testes de H1 e H4 (seções 6.5, 8.2 e 8.3);
8. registro de uma família de desenhos robustos ao aprendizado, depois escolha e teste (seção 8.4).

A ordem não foi cega em três pontos, todos registrados e declarados nas seções 7.2, 8.4 e 9.3: a revisão do modelo depois de conhecido o primeiro teste de H2; a reabertura dos experimentos na quinta fase, depois da data de congelamento prevista no plano, para incorporar as cláusulas dos regulamentos; e a formulação da busca da seção 8.4 depois de conhecido o resultado de H4.

## Escolher num conjunto, testar em outro

Quando uma família de desenhos é comparada ao vigente, uma variante pode vencer por acaso nos grupos em que foi comparada. Para separar o desenho bom do desenho com sorte, o trabalho usa a mesma lógica da separação entre treino e teste em aprendizado de máquina (Figura 6.4). A família é registrada antes de qualquer rodada; a escolha é feita no conjunto A, que é a réplica do desenho calibrado; o teste é feito no conjunto B, com três desenhos de grupos novos e sementes de simulação novas; e a robustez é verificada em sorteios dos parâmetros calibrados e, quando aplicável, em outras formas da distribuição de urgência e outras sementes de treino dos agentes.

**Figura 6.4 — Protocolo de escolha e teste dos desenhos.**

![](results/figuras/fig_conjuntos.png){width=100%}

Fonte: elaborado pelos autores.

**Algoritmo 4 — Comparação de um desenho com o vigente (`src/analysis/comparacao.py`)**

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

## Sementes

Toda aleatoriedade do trabalho parte de sementes fixas e registradas. O bootstrap de administradoras usa a semente 20261116; os desenhos de grupos do conjunto A, as sementes 0, 1 e 2, e os do conjunto B, 10, 11 e 12; cada grupo guarda a própria semente (seção 6.1); os agentes, as sementes de treino 0 e 1. Os arquivos de configuração gravados junto com cada resultado trazem as sementes, o número de reamostragens, as grades e os parâmetros fixos (`results/calibracao_config.csv`). Com os mesmos dados brutos, o mesmo código e as mesmas versões das bibliotecas, a execução reproduz os mesmos arquivos de resultado.

## Versões e ambiente

O código está num repositório Git, e cada resultado do texto corresponde a um estado registrado do repositório. As bibliotecas estão listadas em `requirements.txt`. [RESULTADO PENDENTE: fixar as versões exatas das bibliotecas e a versão do Python no requirements.txt e registrar o commit de cada resultado em results/] Os dados brutos do Bacen estão versionados no mesmo repositório e nunca são alterados; os painéis derivados podem ser apagados e regenerados.

## Do dado ao texto

A cadeia completa tem quatro elos. O pipeline gera os painéis; os scripts de análise geram os arquivos de `results/`, inclusive as figuras; o texto cita apenas números presentes nesses arquivos; e um script de auditoria confere, em cada seção, que todo número da prosa tem correspondente num dos arquivos declarados no cabeçalho da seção e que toda citação tem entrada na base bibliográfica e o documento correspondente arquivado. A monografia é gerada a partir dos arquivos de texto por uma única ferramenta de conversão, sem edição manual do documento final.

Os comandos de cada etapa, executados a partir da raiz do repositório, são:

```
python -m src.pipeline.build_panel --raw data/raw --out data/processed
python -m src.analysis.momentos
python -m src.analysis.calibracao calibra --forma sobra_reg
python -m src.analysis.calibracao h2 --forma sobra_reg
python -m src.analysis.comparacao --forma sobra_reg --conjunto A --mecanismos m3
python -m src.analysis.comparacao --forma sobra_reg --conjunto B --mecanismos m3
python -m src.analysis.agentes_rl treino --mecanismo M0 --semente 0 --tentativa 2
python -m src.analysis.agentes_rl h1
python -m src.analysis.agentes_rl h4
python -m src.analysis.agentes_rl h5 --conjunto A --mecs <variantes da seção 8.4>
python -m src.analysis.agentes_rl h5 --conjunto B --mecs M3x_p0.05_b0.25_s1
python -m src.analysis.tabelas_2211
python -m src.analysis.figuras
python -m pytest -q tests
python scripts/audit.py
make docx
```

[RESULTADO PENDENTE: comando único que encadeie todas as etapas; o alvo atual do Makefile ainda aponta para módulos do plano inicial e precisa ser atualizado]
