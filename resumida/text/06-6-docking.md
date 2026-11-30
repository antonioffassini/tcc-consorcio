---
secao: 6.6
titulo: Docking com uma segunda implementação
status: rascunho
responsavel:
insumos:
  - results/overid
  - ESTADO.md §4, 2026-11-16 (critério de rejeição de H1) e 2026-11-09 (projeto do jogo como segunda implementação)
  - src/analysis/calibracao.py (momentos_teste, h2)
  - src/sim/docking.py
  - projetos/seminario-tapoo/MODELO-DOMINIO.md (desenho do motor Java: agregado, portas, gerador, CLI)
  - projetos/poo-jogo/PLANO.md
fontes:
  - results/h1_teste.csv
excecoes:
  - 5,99
  - 2,24
  - 1,96
paginas_alvo: 3
---

# Docking com uma segunda implementação


*Docking*, ou alinhamento de modelos, é fazer duas implementações independentes de um mesmo modelo e verificar se produzem os mesmos resultados [@axtell1996aligning]. Axtell e coautores mostraram que o exercício encontra diferenças que nenhuma das implementações revelaria sozinha, inclusive ambiguidades da própria especificação, e distinguem três graus de equivalência: identidade numérica, equivalência distributiva (distribuições de resultados estatisticamente indistinguíveis) e equivalência relacional (as mesmas relações qualitativas).

A segunda implementação é o motor de um jogo educacional web, "Consórcio: espera ou lance?", desenvolvido pelos autores no Laboratório de Programação Orientada a Objetos, em que o jogador é um cotista de um grupo de imóvel e decide, a cada assembleia, se oferta lance. O motor realiza as assembleias de um grupo inteiro e é, portanto, uma segunda implementação do modelo da seção 4.1. Difere do simulador em tudo o que não é o modelo: é escrito em Java, com arquitetura hexagonal, em que o domínio (grupo, cota, fundo, regras de contemplação e política de lance) não depende de framework e o gerador aleatório entra por uma porta; usa o `SplittableRandom` do Java, e não o PCG64 do NumPy; e foi escrito a partir da especificação textual, sem nenhuma linha de código em comum.

O único ponto de contato é um contrato em JSON, `docking-1`, definido em `src/sim/docking.py` e implementado no jogo por um adaptador de linha de comando. A entrada traz os parâmetros do grupo, o mecanismo e uma lista de sementes; cada implementação devolve, por semente e no agregado, as contemplações por sorteio e por lance, as restituições, a fração de lance, a taxa de contemplação, a fração de meses sem contemplação, a espera e o saldo do fundo. Como os geradores diferem, a mesma semente produz grupos diferentes, e o critério é o da equivalência distributiva: as médias entre sementes das duas implementações não podem diferir mais do que o erro de simulação permite. [RESULTADO PENDENTE: critério numérico do docking, fixado antes de rodar o lado Java]

O lado Python está implementado e testado. O motor do jogo foi especificado sobre a primeira versão do modelo e precisa incorporar as cláusulas das versões seguintes — o sorteio separado de excluídas, o destino contratual da sobra e o lance embutido — antes da comparação; por isso o docking não foi executado. [RESULTADO PENDENTE: resultados do docking] O que ele validaria é o código contra a especificação, e não o modelo contra a realidade: um erro de modelagem comum às duas implementações passa por ele. Escrever o motor do jogo já cumpriu parte desse papel: ao reimplementar o sorteio ponderado pela espera, verificou-se que, num grupo fechado, ele coincide com o sorteio uniforme, e a definição de $M_1$ passou a depender da recolocação de cotas excluídas (seção 4.3).
