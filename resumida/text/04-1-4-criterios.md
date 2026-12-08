---
secao: 4.4
titulo: Critérios de avaliação
status: rascunho
responsavel:
insumos:
  - decisões do log
  - ESTADO.md 4, 2026-11-19 (critérios e regra de decisão de H2, escritos antes da comparação)
  - src/analysis/comparacao.py
fontes:
excecoes:
paginas_alvo: 3
---

# Critérios de avaliação

Comparar mecanismos de contemplação exige dizer, antes de olhar os resultados, o que conta como melhor. Um mecanismo pode antecipar o crédito de quem tem pressa e, ao mesmo tempo, tornar a espera dos demais mais incerta; pode também acelerar as contemplações à custa de deixar o fundo sem saldo para o sorteio do mês seguinte. Por isso a avaliação usa quatro critérios separados, e não um índice único. Critérios e regra de decisão foram registrados antes da primeira comparação.

## Bem-estar dos participantes

O critério de bem-estar mede quanto vale, para cada participante, o crédito que recebe, levando em conta quando o recebe e quanto pagou para antecipá-lo. Para a cota $i$, a utilidade realizada é

$$
U_i \;=\; e^{-\theta_i w_i/12}\,(1-e_i)\;-\;\ell_i\left(1-e^{-\theta_i r_i/12}\right),
$$

em que $w_i$ é o número de assembleias entre a entrada da cota no grupo e a sua contemplação, $e_i$ e $\ell_i$ são as partes embutida e livre do lance pago na contemplação (nulas se a cota foi sorteada), e $r_i$ é o número de assembleias que ainda restavam do prazo quando ela foi contemplada. A urgência $\theta_i$ é lida como taxa anual, daí a divisão por doze.

O primeiro termo é o valor presente do crédito efetivamente recebido: quanto mais urgente o participante e mais longa a espera, menos vale a carta, e o lance embutido reduz o que ele recebe. O segundo termo é o custo do lance livre. Como o lance amortiza as últimas parcelas da cota (seção 4.1.3), pagar $\ell_i$ hoje substitui parcelas que só seriam pagas $r_i$ assembleias depois; o custo para o participante é a diferença entre pagar agora e pagar no fim, avaliada pela sua própria urgência.

O bem-estar agregado $\mathcal{W}(M)$ é a média de $U_i$ sobre as cotas que permanecem no grupo até a contemplação. Uma cota não contemplada até a última assembleia conta como contemplada nela, que é o que ocorre no encerramento do grupo. As cotas excluídas ficam fora dessa média e entram pelo quarto critério.

A escolha de ordenar mecanismos pela utilidade dos participantes, e não pela receita da administradora ou pelo volume de lances, segue a comparação entre associações aleatórias e por lance de Besley, Coate e Loury [-@besley1993economics]. A forma de $U_i$ é deliberadamente simples. Ela não captura aversão ao risco, central em Klonner [-@klonner2003rotating], nem o custo de crédito fora do consórcio durante a espera. O objetivo não é medir o bem-estar em reais, e sim ordenar mecanismos sob uma métrica que use apenas o que o modelo determina: a urgência de cada um, quando recebeu e quanto pagou.

## Dispersão do tempo de espera

O segundo critério, $\mathcal{E}(M)$, é o desvio-padrão de $w_i$ entre as mesmas cotas. Ele não mede a espera média, que depende sobretudo da capacidade do grupo e muda pouco entre mecanismos, e sim a incerteza que o participante enfrenta ao entrar.

## Instabilidade do fundo

O terceiro critério, $\mathcal{S}(M)$, é a fração das assembleias em que o sorteio previsto não ocorre por falta de saldo, havendo cota ativa elegível. É uma medida direta de quando o fundo comum deixa de cumprir o que o contrato promete ao participante que não oferta lance. O saldo ocioso foi descartado por ter leitura ambígua, e a insolvência não ocorre no modelo, em que as saídas nunca excedem as entradas (seção 4.3.3).

## Tempo de restituição aos excluídos

O quarto critério, $\mathcal{R}(M)$, é o número médio de assembleias entre a exclusão de uma cota e a restituição do que ela pagou; a restituição no encerramento conta como ocorrida na última assembleia. O excluído é parte do grupo, tem direito à restituição por sorteio e, nos dados, recebe a maior parte das contemplações por sorteio (seção 4.2.3).

## Regra de decisão para H2

A hipótese H2 afirma que existe ao menos um desenho admissível que domina o vigente em pelo menos um critério sem deteriorar os demais, e que essa ordenação resiste à incerteza de calibração. A regra que a decide tem duas partes.

A primeira é a comparação no ponto calibrado. Para cada critério, calcula-se a diferença média pareada em relação a $M_0$, com intervalo de 95% por reamostragem de administradoras (seção 4.4.1). O mecanismo $M$ domina $M_0$ se ao menos um critério melhora com o intervalo inteiro do lado favorável e nenhum critério tem o intervalo inteiro do lado desfavorável.

A segunda parte é a robustez. A comparação é repetida para dez vetores de parâmetros sorteados entre os obtidos no bootstrap da calibração (seção 4.3.2). Em cada um, considera-se que um critério melhora ou piora quando a diferença pontual ultrapassa 1% do nível observado em $M_0$. A dominância é considerada robusta se se mantiver em ao menos oito dos dez sorteios.

Os limiares são convenções; o que importa é que foram fixados antes de qualquer resultado. Em todos os mecanismos, a política de lance dos participantes é a mesma; a seção 5.2.1 refaz a comparação com o lance adaptado a cada regra.
