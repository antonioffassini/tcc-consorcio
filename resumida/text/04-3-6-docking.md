---
secao: 4.3.6
titulo: Docking com uma segunda implementação
status: rascunho
responsavel:
insumos:
  - results/overid
  - ESTADO.md 4, 2026-11-16 (critério de rejeição de H1) e 2026-11-09 (projeto do jogo como segunda implementação)
  - src/analysis/calibracao.py (momentos_teste, h2)
  - src/sim/docking.py
  - projetos/seminario-tapoo/MODELO-DOMINIO.md (desenho do motor Java: agregado, portas, gerador, CLI)
  - projetos/poo-jogo/PLANO.md
fontes:
  - results/docking/comparacao.csv
  - results/docking/resumo.csv
excecoes:
  - 300
  - 150
paginas_alvo: 3
---

# Docking com uma segunda implementação


*Docking*, ou alinhamento de modelos, é fazer duas implementações de um mesmo modelo e verificar se produzem os mesmos resultados [@axtell1996aligning]. Axtell e coautores mostraram que o exercício encontra diferenças que nenhuma das implementações revelaria sozinha, inclusive ambiguidades da própria especificação, e distinguem três graus de equivalência: identidade numérica, equivalência distributiva (distribuições de resultados estatisticamente indistinguíveis) e equivalência relacional (as mesmas relações qualitativas).

A segunda implementação é o motor de um jogo educacional web, "Consórcio: espera ou lance?", desenvolvido pelos autores no Laboratório de Programação Orientada a Objetos, em que o jogador é um cotista de um grupo de imóvel e decide, a cada assembleia, se oferta lance. O motor realiza as assembleias de um grupo inteiro e é, portanto, uma segunda implementação do modelo da seção 4.1.1. Difere do simulador em tudo o que não é o modelo: é escrito em Java, com arquitetura hexagonal, em que o domínio (grupo, cota, fundo, regras de contemplação e política de lance) não depende de framework e o gerador aleatório entra por uma porta; usa o `SplittableRandom` do Java, e não o PCG64 do NumPy; e não compartilha código com o simulador. Como foi escrito com a especificação e o simulador à vista, o docking verifica a tradução do modelo para outra linguagem e outra arquitetura, e não a independência de interpretação que Axtell e coautores também buscavam.

O único ponto de contato é um contrato em JSON, `docking-1`, definido em `src/sim/docking.py` e implementado no jogo por um adaptador de linha de comando. A entrada traz os parâmetros do grupo, o mecanismo e uma lista de sementes; cada implementação devolve, por semente e no agregado, as contemplações por sorteio e por lance, as restituições, a fração de lance, a taxa de contemplação, a fração de meses sem contemplação e a espera. Como os geradores diferem, a mesma semente produz grupos diferentes, e o critério é o da equivalência distributiva.

O critério foi fixado antes da rodada relatada aqui. Uma conferência anterior, feita durante o desenvolvimento do jogo e não registrada em resultados, já havia indicado diferenças abaixo de dois erros-padrão; o critério veio depois dela. Para cada desenho e cada momento, a diferença entre as médias das duas implementações é dividida pelo seu erro-padrão, $z = (\bar x_{\text{Python}} - \bar x_{\text{Java}})/\sqrt{s^2_{\text{Python}}/n + s^2_{\text{Java}}/n}$. As implementações são consideradas equivalentes se nenhum $|z|$ passar de 3 e se no máximo 10% dos pares tiverem $|z|$ acima de 2, a proporção que o acaso produziria com folga se as distribuições fossem iguais.

A comparação usou o modelo calibrado num grupo de 300 cotas e 150 assembleias, sob $M_0$, $M_1$ ($\beta = 1$) e $M_2$, com 30 sementes por desenho e oito momentos, o que dá 24 pares. O maior $|z|$ foi 1,85, e nenhum par passou de 2; as duas implementações são equivalentes pelo critério. A Tabela 4.6 mostra os momentos sob $M_0$. Há uma regularidade abaixo do limiar: sob os três desenhos, o Java produz mais restituições que o Python, com $z$ entre −1,75 e −0,94. A diferença não chega a ser significativa, mas tem sempre o mesmo sinal, e é o primeiro lugar a examinar se uma comparação com mais sementes a confirmar.

**Tabela 4.6 — Docking sob $M_0$: médias entre 30 sementes nas duas implementações**

| Momento | Python | Java | $z$ |
|---|---:|---:|---:|
| Contemplações por sorteio | 139,5 | 139,6 | −0,237 |
| Contemplações por lance | 160,5 | 160,4 | 0,237 |
| Restituições a excluídos | 231,8 | 235,8 | −1,711 |
| Fração de contemplações por lance | 0,535 | 0,535 | 0,237 |
| Taxa mensal de contemplação (mediana) | 0,0067 | 0,0067 | −0,584 |
| Fração de meses sem contemplação | 0,086 | 0,083 | 1,671 |
| Espera média (assembleias) | 47,0 | 47,2 | −0,392 |
| Desvio-padrão da espera (assembleias) | 37,8 | 37,6 | 0,579 |

Fonte: elaborado pelos autores (`results/docking/comparacao.csv`).

O docking valida o código contra a especificação, e não o modelo contra a realidade: um erro de modelagem comum às duas implementações passa por ele. Escrever o motor do jogo também cumpriu outro papel: ao reimplementar o sorteio ponderado pela espera, verificou-se que, num grupo fechado, ele coincide com o sorteio uniforme, e a definição de $M_1$ passou a depender da recolocação de cotas excluídas (seção 4.1.3).
