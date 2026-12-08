---
secao: 6.3
titulo: "Validação I: casos-limite com solução fechada"
status: rascunho
responsavel:
insumos:
  - tests/test_simulador.py, tests/test_mecanismos.py, tests/test_heterogeneidade.py
fontes:
excecoes:
paginas_alvo: 4
---

# Verificação: casos com solução conhecida

A verificação pergunta se o código faz o que a especificação diz; a validação, se o modelo tem precisão suficiente para o uso pretendido [@sargent2015introductory]. Esta seção trata da primeira pergunta, e as seções 4.3.5 e 4.3.6, da segunda. Os casos verificados cobrem a contabilidade do fundo, as regras de alocação e as propriedades conhecidas dos leilões que $M_0$ e $M_2$ generalizam. Todos são testes automatizados do repositório, e nenhum resultado da seção 4.4 e do Capítulo 5 foi gerado com uma versão do simulador que não passasse neles. O Quadro 4.2 lista as propriedades verificadas e os testes que as cobrem.

**Quadro 4.2 — Propriedades verificadas por teste automatizado**

| Propriedade | O que se verifica | Teste |
|---|---|---|
| Conservação do dinheiro | Entradas por parcelas e lances livres igualam créditos, restituições e saldo final, sob todos os mecanismos e com embutido, inadimplência e recolocação; o saldo nunca fica negativo | `test_simulador.py`, `test_mecanismos.py`, `test_heterogeneidade.py` |
| Ritmo sem lance | Com cotas iguais ao prazo, sem lance e sem exclusão, uma contemplação por assembleia e espera média $(T+1)/2$ | `test_simulador.py` |
| Sorteio uniforme | Frequência de sorteio de cada cota sob $M_0$ igual à uniforme | `test_simulador.py` |
| Sequência da assembleia | Ativas antes de excluídas; restituições dentro do teto $\bar r$; sobra sorteada só quando o contrato prevê | `test_mecanismos.py`, `test_m3.py` |
| Grupo aberto | Recolocação mantém as cotas pagantes; risco de exclusão por idade; exclusão só após três vencimentos | `test_heterogeneidade.py` |

Fonte: elaborado pelos autores.

## Leilão único

A verificação mais informativa é a do leilão de uma vaga. Restringindo o lance a um vencedor, com $n$ participantes de valores independentes e uniformes em $[0, 1]$, $M_0$ é um leilão de primeiro preço e $M_2$ um de segundo preço, com solução fechada [@vickrey1961counterspeculation]: no primeiro, o equilíbrio simétrico é ofertar $(n-1)/n$ do valor; no segundo, ofertar o valor é dominante; e a receita esperada das duas regras é a mesma, $(n-1)/(n+1)$. Os testes de `test_mecanismos.py` verificam as três propriedades com as regras de lance do simulador: sob $M_0$, a melhor resposta numa grade de lances fica a no máximo um passo do valor teórico; sob $M_2$, nenhum desvio do valor aumenta o ganho; e as receitas médias ficam a menos de um centésimo do valor teórico, para dois e cinco participantes.

O alcance é preciso. O teste mostra que as regras de lance implementam corretamente os leilões que generalizam, não que o comportamento simulado no grupo seja de equilíbrio. A equivalência de receita indica, ao contrário, que, se os participantes reotimizassem sob cada regra, a troca de $M_0$ por $M_2$ não alteraria a receita no leilão único; com a política fixa da seção 4.4, a diferença entre as regras inclui o efeito de não reotimizar, o que o Capítulo 5 enfrenta com agentes.
