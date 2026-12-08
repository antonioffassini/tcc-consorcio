---
secao: 8.1
titulo: Agentes de aprendizado por reforço
status: rascunho
responsavel:
insumos:
  - ESTADO.md 4, 2026-11-22 (protocolo dos agentes, emenda, tentativas 1 e 2, critério endurecido), escritos antes de rodar
  - src/sim/agentes.py, src/analysis/agentes_rl.py, src/sim/grupo.py
fontes:
  - results/agentes/treino_M3rs_p0.05_s0_t2.csv
  - results/agentes/treino_M2_s0_t2.csv
  - results/agentes/treino_M0_s1_t2.csv
  - results/agentes/treino_M0_s0_t2.csv
  - results/agentes/treino_M0_s0.csv
  - results/agentes/treino_M0_s1.csv
excecoes:
  - 240
  - 285
  - 0,05
  - 0,50
  - 0,3
  - 0,02
  - 0,1
  - 0,95
  - 4.000
  - 7.500
  - 15.000
  - 20.000
  - 2022
  - 2020
paginas_alvo: 4
---

# Agentes de aprendizado por reforço

A política paramétrica $\pi_\phi$ da seção 4.1.1 serve à calibração, mas impõe uma forma ao comportamento e não muda quando a regra muda. Para a hipótese H3, o comportamento de lance é substituído por agentes que aprendem por tentativa e erro dentro do ambiente simulado, sem regra de lance imposta. Algoritmo, estado, recompensa, treino e critério de convergência foram registrados antes do primeiro treino.

## Algoritmo

O algoritmo é o Q-learning tabular, formalizado por Watkins e Dayan [-@watkins1992qlearning], a forma mais simples de aprendizado por reforço com tabela de valores, e a mesma usada nos estudos de algoritmos em mercados e leilões repetidos [@calvano2020artificial; @banchio2022artificial]. Para cada estado $s$ e cada ação $a$, o agente mantém uma estimativa $\mathcal{Q}(s,a)$ da utilidade que obtém ao escolher $a$ em $s$ e seguir, depois, a política atual. Na maior parte das vezes escolhe a ação de maior valor estimado; com probabilidade $\varepsilon$, escolhe uma ação ao acaso, para continuar experimentando.

Duas escolhas adaptam o algoritmo ao consórcio. A primeira é a tabela compartilhada: um grupo tem centenas de cotas, e manter uma tabela por cota exigiria uma experiência que nenhuma cota acumula na vida de um grupo. Todas as cotas consultam e atualizam a mesma tabela; a diferença entre elas está no estado, que inclui o tipo de cada uma. A escolha contorna em parte a não estacionariedade do aprendizado com vários agentes, em que a garantia de convergência do caso de um agente deixa de valer [@busoniu2008comprehensive; @hernandezleal2019survey]. A segunda escolha é a atualização por Monte Carlo: a recompensa só é conhecida na contemplação, às vezes dezenas de assembleias depois do lance, e cada par $(s,a)$ visitado por uma cota é atualizado com a utilidade que essa cota realizou ao final. A Figura 5.1 resume o laço de aprendizado.

**Figura 5.1 — Laço de aprendizado dos agentes.**

![](results/figuras/fig_qlearning.png){width=100%}

Fonte: elaborado pelos autores.

## Estado, ação e recompensa

O estado combina quatro informações, cada uma discretizada em faixas: o quintil da urgência $\theta_i$ na população, a faixa da liquidez $\lambda_i$ (três faixas), a faixa do prazo restante do grupo (quatro faixas) e a faixa do menor lance vencedor da assembleia anterior (quatro faixas), num total de 240 estados. A última informação é pública, porque a ata da assembleia relaciona os percentuais ofertados (Resolução BCB n. 285/2023, art. 48) [@bcb2023res285].

A ação é o lance total, entre 0 e 0,50 do crédito em passos de 0,05. Lances acima da liquidez mais o teto do embutido não estão disponíveis para a cota.

A recompensa é a utilidade realizada $U_i$ da seção 4.1.4, a mesma usada no critério de bem-estar, recebida na contemplação, por lance ou por sorteio. A cota excluída não gera atualização, porque a exclusão é exógena. O agente aprende, portanto, a maximizar o mesmo objetivo pelo qual os desenhos são avaliados.

## Treinamento

O treinamento usa o ambiente do experimento estático (seção 4.3): as regras da assembleia, os parâmetros estimados diretamente no painel e nos regulamentos e o teto de restituição $\bar r$ calibrado na seção 4.3.2. Os coeficientes da política paramétrica, $\phi_0$ e $\phi_1$, não entram, porque o lance passa a ser escolhido pelos agentes. Cada episódio é a vida inteira de um grupo, de trinta grupos do desenho calibrado percorridos em ciclo, com prazo, tamanho e cláusula da sobra próprios. A tabela começa com valores otimistas, acima de qualquer utilidade possível, o que força a experimentação de todas as ações no início do treino [@banchio2022artificial].

Foram feitas duas tentativas, ambas registradas antes de rodar. Na primeira, a atualização usou passo constante de 0,1, com $\varepsilon$ caindo de 0,3 a 0,02 e até 4.000 episódios. Na segunda, a estimativa de cada par $(s,a)$ passou a ser a média de todas as utilidades observadas, com $\varepsilon$ caindo de 0,3 a 0,02 ao longo de 15.000 episódios e até 20.000 episódios. Sob os desenhos alternativos, o treino parte da tabela aprendida sob $M_0$, com exploração menor, e dura ao menos 7.500 episódios: os participantes chegam à regra nova com o comportamento que tinham sob a vigente e se ajustam a partir dele.

**Algoritmo 4 — Treino dos agentes por Q-learning de Monte Carlo (`src/sim/agentes.py`, `src/analysis/agentes_rl.py`)**

```
entrada: mecanismo M; 30 grupos do conjunto A; tabela inicial Q0
         (otimista sob M0, ou a tabela aprendida sob M0 para outro desenho)
1  Q(s, a) ← Q0 para os 240 estados e 11 ações;  n(s, a) ← 0
2  para episódio e = 1, 2, ..., até 20.000:
3      ε ← exploração decrescente de 0,3 até o piso de 0,02
4      g ← próximo grupo do ciclo;  simula g sob M (Algoritmo 1), e na linha 8:
5          para cada cota ativa i:  s_i ← estado(θ_i, λ_i, prazo restante, corte anterior)
6              com probabilidade ε: a_i ← ação viável ao acaso
7              senão:               a_i ← argmax_a Q(s_i, a) entre as viáveis
8              registra o par (s_i, a_i) na trajetória da cota i
9      para cada cota i contemplada no grupo:          # Monte Carlo
10         U_i ← utilidade realizada da cota (seção 4.1.4)
11         para cada par (s, a) da trajetória de i:
12             n(s, a) ← n(s, a) + 1;  Q(s, a) ← Q(s, a) + (U_i − Q(s, a)) / n(s, a)
13     a cada 500 episódios: fração da massa de estados com argmax inalterado
14     se essa fração ≥ 0,95 e ε já está no piso: pare (convergiu)
saída: tabela Q; política gulosa a*(s) = argmax_a Q(s, a)
```

## Convergência

O critério de convergência é o mesmo nas duas tentativas: a ação de maior valor não pode mudar, entre duas verificações seguidas, em pelo menos 0,95 da massa de estados visitados. Como na segunda tentativa o critério foi atingido ainda com exploração alta, a convergência passou a ser verificada só depois de $\varepsilon$ chegar ao piso; a mudança endurece o critério e foi registrada antes do resultado.

Na primeira tentativa, os agentes não convergiram: a ação de maior valor ficou estável em cerca de três quartos da massa de estados, nas duas sementes (`results/agentes/treino_M0_s0.csv`, `results/agentes/treino_M0_s1.csv`), embora o lance médio aprendido já fosse estável. O passo constante fazia a escolha alternar entre lances de valor quase igual (seção 5.1.2). Na segunda tentativa, os agentes convergiram sob $M_0$ nas duas sementes, com a ação de maior valor estável acima do limiar depois de a exploração chegar ao piso, e sob $M_2$ e $M_3^{rs}(0{,}05)$, treinados a partir da tabela de $M_0$ com uma semente (`results/agentes/treino_*_t2.csv`). A seção 5.1.2 refaz a verificação com uma leitura corrigida da tabela.

## O que os agentes não são

Os agentes não são calibrados aos dados: a calibração usa a política paramétrica, e os agentes treinam sobre o ambiente já calibrado. O comportamento que aprendem é o que maximiza a utilidade do modelo, e não necessariamente o dos participantes reais. Por isso, o papel deles é responder a perguntas condicionais, não estimar o comportamento observado: se a ordenação entre desenhos sobrevive quando o lance se adapta à regra (H3) e se algum desenho domina o vigente nessas condições (seção 5.2.2).
