---
secao: 9.3
titulo: Ameaças à validade
status: rascunho
responsavel:
insumos:
  - nenhum
  - ESTADO.md 4 e 5 (itens 17, 21, 24 a 35)
  - seções 4.2.4, 4.4.1, 4.4.2, 4.4.3, 7.4, 5.2.1 e 5.2.2
fontes:
  - results/sens_forma_ajuste.csv
  - results/sens_forma_relativas.csv
  - results/texto_2211_apresentacao.csv
  - results/h1_teste.csv
  - results/calibracao_theta.csv
excecoes:
  - 9.1
  - 285
  - 9.1.7.3
  - 0,05
paginas_alvo: 3
---

# Ameaças à validade

Esta seção reúne o que pode tornar errada a leitura dos resultados dos Capítulos 4 e 5, seguindo a distinção entre verificar o modelo e validá-lo para um uso específico [@sargent2015introductory]. Para cada ameaça, indica-se o que foi feito para reduzi-la e o que permanece.

## Validade interna

**Erro de implementação e de interpolação.** Todos os resultados foram gerados com código que passava na bateria de testes da seção 4.3.3, que encontrou e permitiu corrigir dois erros durante o desenvolvimento. O erro que nenhum teste cobre é o alvo do docking com a implementação em Java (seção 4.3.6), em que as duas implementações foram equivalentes pelo critério fixado antes da comparação. O docking cobre a implementação, não a especificação: como o código Java foi escrito a partir da mesma especificação, um erro de modelagem comum às duas passaria despercebido. A calibração minimiza uma superfície interpolada; o ponto calibrado foi conferido por simulação direta (Tabela 4.1), mas o bootstrap roda na superfície, e a incerteza dos parâmetros pode estar subestimada.

**Graus de liberdade do pesquisador.** O modelo passou por quatro versões, e cada revisão é uma oportunidade de ajustá-lo ao que se queria encontrar. A defesa adotada foi registrar cada decisão, a partição dos momentos e as regras de decisão antes de conhecer os resultados correspondentes. Ela é incompleta em pontos que o texto declara: um momento de teste parcialmente contaminado pelo protótipo (seção 4.2.4); a revisão da terceira versão, feita depois do primeiro teste de H1 (seção 4.3.5); a família $M_3$, especificada depois de se ver $M_2$ falhar; e a reabertura dos experimentos depois da data de congelamento, para incorporar as cláusulas dos regulamentos e a nova escala da urgência. Escolher o $M_3$ numa amostra e avaliá-lo em outra protege contra a sorte das sementes, mas não contra a escolha da família: o desenho vale como proposta a confirmar.

## Validade de construto

**Utilidade e urgência.** O bem-estar usa uma utilidade neutra ao risco na data de contemplação; com aversão a esse risco, $M_1$ poderia ganhar, e por isso a dispersão da espera é critério separado. A forma lognormal da urgência é a ameaça mais séria a H2: sob uma Gamma, que os dados não rejeitam, $M_3^{rs}(0{,}05)$ deixa de dominar o vigente, porque a dispersão piora, embora o ganho de bem-estar se mantenha (seção 4.4.3). A dominância de H2 é condicional à forma de $F_\theta$, que os agregados só discriminam em parte.

**Instabilidade.** A falha do sorteio por falta de saldo mede aperto do fundo, e não risco de insolvência, que o modelo exclui por construção.

## Validade externa

**Crítica de Lucas e aprendizado.** Com a política mantida entre desenhos, parte do ganho do preço uniforme vem de os vencedores pagarem menos com o mesmo comportamento. H3 enfrenta essa ameaça, e o resultado muda a conclusão: com o lance adaptado, nenhum desenho de $M_3$ domina o vigente (seção 5.2.1). Os agentes, porém, não são calibrados aos dados, compartilham uma tabela (representam uma população de participantes semelhantes, e não poucos participantes que se observam) e, sob $M_2$ e $M_3$, foram treinados com uma semente. Os momentos do Bacen só foram confrontados com a política paramétrica: o lance aprendido sob $M_0$ não foi comparado com eles, e o próprio teto $\bar r$, único parâmetro calibrado que os agentes herdam, foi estimado sob aquela política, de modo que o valor que ajustaria os dados com o lance aprendido pode ser outro.

**Busca depois do resultado.** H4 foi formulada depois de H3. O protocolo — variantes registradas antes do treino, escolha no conjunto A, teste no B — não elimina que uma busca guiada pelo resultado anterior tenha mais chance de achar um desenho favorável, e a segunda semente mostrou que a dominância de $M_4$ depende do treino (seção 5.2.2).

**Parâmetros fixados e cláusulas.** As distribuições de urgência e liquidez não foram calibradas; uma população com mais liquidez, ou com as duas correlacionadas, poderia mudar o sinal do efeito de $M_3$ sobre a dispersão. As regras da assembleia vêm de quatro regulamentos, e a conclusão sobre $M_2$ depende delas. O $M_0$ modelado não tem lance mínimo, que ao menos uma administradora pratica [@santander2026regulamento, cl. 9.1.7.3]; a decomposição da seção 4.4.2 mostra que a parte do ganho que viria só dessas práticas é pequena, de 0,26% no bem-estar. O saldo do fundo não é remunerado, omissão que favoreceria um pouco os desenhos que retêm mais saldo. Taxa de administração, fundo de reserva, mercado secundário e adesão de novos participantes estão fora do modelo, e o recorte é o segmento de imóveis no regime da Resolução BCB n. 285/2023.

## Validade de conclusão

**Poder do teste de H1.** A menor diferença que o teste detectaria no Spearman, com poder de 80%, é 0,3959, maior que a própria correlação observada (`results/h1_teste.csv`). A não rejeição diz pouco; o que sustenta o modelo é a concordância em sinal e ordem de grandeza.

**Regra de decisão e muitas comparações.** Para $M_3^{rs}(0{,}05)$, a robustez passa exatamente no limiar de oito em dez sorteios. No experimento estático, foram comparados quinze desenhos em quatro critérios, com intervalos de 95% sem correção para comparações múltiplas; a avaliação em amostras novas reduz, mas não elimina, o risco de falsos positivos nas diferenças pequenas.
