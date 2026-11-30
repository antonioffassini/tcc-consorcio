# TCC — Context Pack

> Constituição do projeto: o que raramente muda.
> Progresso, decisões e pendências vivem em `ESTADO.md` — não duplique aqui.
> Lido automaticamente no Cowork e no Claude Code; mantenha-o na raiz.
> Última atualização: 12/09/2026

---

## 1. Identificação

| Campo | Valor |
|---|---|
| Título provisório | Avaliação computacional do mecanismo de contemplação no Sistema de Consórcios brasileiro: um modelo multiagente calibrado em dados regulatórios |
| Autores | Antônio Freitas Fassini; Pedro Freitas Fassini; Pedro Paulo Teles Silveira |
| Orientador | Prof. Dr. Paulo Sergio Cugnasca |
| Instituição | Escola Politécnica da Universidade de São Paulo |
| Área de concentração | Engenharia de Computação e Sistemas Digitais |
| Data de entrega | 12/10/2026 (alvo interno; ver `docs/PLANO.md`) |
| Data da defesa | PREENCHER |

## 2. Tese em uma frase

O mecanismo de contemplação vigente no Sistema de Consórcios brasileiro — sorteio e lance,
fixados por regulação e nunca submetidos a avaliação comparativa — é dominado, sob critérios
explícitos de bem-estar dos participantes e de estabilidade financeira do grupo, por ao menos
um desenho alternativo admissível sob a mesma restrição regulatória; e essa dominância é
verificável por simulação multiagente calibrada exclusivamente em dados agregados públicos,
sem observação de lances individuais.

Duas afirmações compõem a tese, e é útil mantê-las separadas: a **afirmação substantiva** é a
dominância; a **afirmação metodológica** é que ela pode ser estabelecida a partir de observação
agregada. A segunda é o que faz o trabalho ser de engenharia, e não de economia aplicada.

## 3. Pergunta de pesquisa e hipóteses

**Pergunta.** Em que medida o mecanismo de contemplação vigente no Sistema de Consórcios
brasileiro é eficiente, sob critérios de bem-estar dos participantes e de estabilidade
financeira do grupo, quando comparado a desenhos alternativos de alocação admissíveis sob a
mesma restrição regulatória?

Desdobra-se em quatro questões subordinadas, enunciadas em `text/01-3-problema.md` *(22/11)*:

- **Q1.** O comportamento de lance que emerge sob as regras vigentes pode ser descrito pelos modelos estáticos de leilão, dispensando a simulação?
- **Q2.** É possível ajustar um modelo desse comportamento que reproduza os agregados publicados pelo regulador, dispondo-se apenas de observação agregada?
- **Q3.** Existe desenho alternativo admissível que supere o vigente sob os critérios adotados, de forma robusta à incerteza de calibração?
- **Q4.** A ordenação entre desenhos obtida com comportamento fixo se mantém quando os participantes adaptam o lance à regra em vigor?

**H1 — Insuficiência da teoria estática (auxiliar).** O lance que emerge de participantes que
aprendem por interação repetida sob as regras vigentes difere da previsão dos modelos estáticos
de leilão de valor privado, por causa da restrição de liquidez, da repetição da disputa e do
efeito de cada contemplação sobre os demais; logo, a avaliação exige simulação.
→ **Testada na seção 7.3.** Critério: ESTADO §4, 22/11.

**H2 — Adequação empírica.** É possível calibrar o modelo de comportamento por método de
momentos simulados, usando exclusivamente os agregados publicados pelo regulador, de modo que
ele reproduza momentos não empregados na calibração.
→ **Testada nas seções 7.1 e 7.2.**

**H3 — Dominância de desenho alternativo.** Existe ao menos um desenho alternativo de
contemplação, admissível sob as restrições da regulação vigente, que domina o desenho atual em
pelo menos um critério sem deteriorar os demais; e essa ordenação é robusta à incerteza de
calibração compatível com os dados observados. → **Testada nas seções 7.4 e 7.5.**

**H4 — Persistência da ordenação com lance adaptado (central).** A ordenação de H3 se mantém
quando os participantes adaptam o lance a cada regra, representados por agentes de aprendizado
por reforço treinados sob cada desenho; responde à crítica de Lucas à comparação com política
fixa. → **Testada na seção 7.6.** Critério: ESTADO §4, 22/11.

**Dependência entre hipóteses.** A rejeição de H2 invalida o uso do modelo para fins
prescritivos e retira sustentação a H3 e H4. H1 e H4 dependem de os agentes convergirem sob
$M_0$; se não convergirem, caem as duas, e H2 e H3 ficam. A ordem de execução é: calibração e
H2 → H3 → H1 → H4. *(Estrutura H1–H4 de 22/11, pendente do aval do orientador.)* *(23/11)* **H5 — Desenho robusto ao aprendizado (exploratória, formulada depois de H4):** existe desenho admissível que domina $M_0$ com lance adaptado; família, escolha no conjunto A e teste no B registrados em ESTADO §4.

**Agentes fora do laço de calibração.** O SMM usa a política paramétrica $\pi_\phi$; os agentes
de H1 e H4 treinam sobre o ambiente já calibrado e não são calibrados aos dados. Isso precisa
estar dito em 6.2 e reconhecido como limitação em 8.3.

## 4. O que este trabalho NÃO é

Seção mais importante do arquivo. Toda vez que alguém — você ou a IA — propuser ampliar escopo,
confira aqui primeiro.

- NÃO é um estudo jurídico da Lei 11.795/2008. A norma entra como restrição do espaço de
  desenhos admissíveis, não como objeto de interpretação.
- NÃO é uma proposta de reforma regulatória com redação normativa.
- NÃO reivindica estimar a distribuição individual de lances — dado não observável nas bases
  públicas. Reivindica identificar parâmetros comportamentais a partir de agregados.
- NÃO é um sistema de software para administradoras.
- NÃO modela o mercado secundário de cotas.
- NÃO modela a concorrência entre administradoras nem a formação de grupos.
- NÃO trata a taxa de administração nem o fundo de reserva como variáveis de escolha.
- NÃO cobre todos os segmentos: restringe-se a **imóveis**, no regime **posterior à
  Res. BCB 285/2023**. Demais segmentos e regimes, se entrarem, entram como sensibilidade.
- NÃO produz recomendação de investimento nem avaliação de administradora específica.

## 5. Notação canônica

Versão inicial, derivada de `text/02-5-formalizacao.md`. **Congela ao fim da Semana 1**
(sex 18/09). Até lá, alterar aqui é barato; depois, exige registro em `ESTADO.md` §4.
Nenhum símbolo aparece em qualquer capítulo sem estar nesta tabela.

### Grupo, tempo e cota

| Símbolo | Significado | Domínio/unidade |
|---|---|---|
| $N$ | Número de cotas do grupo | $\mathbb{N}$, cotas |
| $T$ | Prazo do grupo | $\mathbb{N}$, assembleias (meses) |
| $t$ | Índice da assembleia | $\{1,\dots,T\}$ |
| $i$ | Índice do participante | $\{1,\dots,N\}$ |
| $j$ | Índice da administradora *(15/11, ESTADO §4)* | $\{1,\dots,J\}$ |
| $g$ | Índice do grupo (subscrito: $N_g$, $T_g$) *(15/11)* | — |
| $C$ | Valor do crédito da cota | R$, normalizado a $1$ no modelo |
| $p$ | Parcela mensal | fração de $C$ |
| $\tau_a$ | Taxa de administração | fração de $C$ |
| $\tau_r$ | Fundo de reserva | fração de $C$ |

### Tipos (informação privada)

| Símbolo | Significado | Domínio/unidade |
|---|---|---|
| $\theta_i$ | Urgência do participante $i$ na antecipação do crédito | $\mathbb{R}_{>0}$ |
| $\delta_i$ | Fator de desconto implícito, $\delta_i = e^{-\theta_i}$, por ano ($\theta_i$ é taxa anual) *(19/11)* | $(0,1)$ |
| $\lambda_{i,t}$ | Liquidez disponível de $i$ em $t$ para antecipar parcelas | fração de $C$ |
| $F_\theta,\ F_\lambda$ | Distribuições dos tipos na população do grupo | — |
| $\bar\lambda$ | Escala da liquidez: $\lambda_i=\bar\lambda\,u_i$, $u_i\sim\text{Beta}$; no modelo, $\lambda_{i,t}=\lambda_i$ é constante no tempo *(21/11)* | fração de $C$ |

### Estado

| Símbolo | Significado | Domínio/unidade |
|---|---|---|
| $R_t$ | Saldo do fundo comum no início da assembleia $t$ | fração de $C$ |
| $A_t$ | Conjunto de cotas ativas e adimplentes em $t$ | $\subseteq\{1,\dots,N\}$ |
| $n_t$ | Cardinalidade de $A_t$ | $\mathbb{N}$ |
| $K_t$ | Cotas já contempladas até $t$ | $\mathbb{N}$ |
| $X_t$ | Cotas excluídas aguardando restituição | $\mathbb{N}$ |
| $s_t$ | Estado agregado, $s_t=(R_t,n_t,K_t,X_t,t)$ | — |
| $z_{i,t}$ | Estado individual de $i$ (contemplação, parcelas pagas, liquidez) | — |

### Ações e mecanismo

| Símbolo | Significado | Domínio/unidade |
|---|---|---|
| $b_{i,t}$ | Lance ofertado por $i$ em $t$ | $[0,\bar b_{i,t}]$, **percentual do próprio crédito** |
| $\bar b_{i,t}$ | Lance máximo viável dada a liquidez | fração de $C$ |
| $m_{i,t}$ | Modalidade do lance | $\{\text{livre},\text{embutido}\}$ |
| $g_t$ | Número de vagas de contemplação em $t$ (endógeno a $R_t$) | $\mathbb{N}_0$ |
| $g^s_t,\ g^b_t$ | Vagas por sorteio e por lance, $g^s_t+g^b_t=g_t$ | $\mathbb{N}_0$ |
| $\kappa_g$ | Vagas de sorteio de ativas previstas por assembleia. *Desde 19/11:* $\kappa_g=1$ no modelo base; no modelo de 16/11 (sensibilidade), $\kappa_g=\max(1,s_jN_g/T_g)$ com arredondamento aleatório | $\mathbb{R}_{\ge1}$ |
| $\bar r$ | Teto da soma restituída a excluídas por assembleia, além da primeira restituição *(19/11)* | fração de $C$ |
| $\eta$ | Fração das administradoras cujo contrato leva a sobra sem lance a novo sorteio *(19/11)* | $[0,1]$ |
| $\eta_0$ | Probabilidade de sorteio da sobra atribuída às administradoras cujo regulamento não foi lido; as conhecidas entram pela cláusula *(22/11; $\eta$ deixa de ser calibrado)* | $[0,1]$ |
| $s_j$ | Fração da capacidade ordinária mensal ($N_g/T_g$) reservada ao sorteio na administradora $j$ — só no modelo de 16/11 *(15/11)* | $\mathbb{R}_{>0}$ |
| $m_s,\ \sigma_s$ | Mediana e dispersão (escala log) de $s_j\sim\text{LogNormal}(\log m_s,\sigma_s)$ *(15/11)* | $\mathbb{R}_{>0}$ |
| $\bar b^{e}$ | Teto do lance embutido | fração de $C$ *(15/11)* |
| $h(\cdot)$ | Risco mensal de inadimplência que leva à exclusão, por faixa de $t/T$ *(15/11)* | $[0,1]$ |
| $\rho$ | Probabilidade de recolocação da vaga excluída *(15/11)* | $[0,1]$ |
| $M$ | Mecanismo de contemplação: regra $(s_t,\{b_{i,t}\})\mapsto$ conjunto de contemplados | — |
| $M_0$ | Mecanismo vigente (sorteio com precedência, seguido de lance) | — |
| $M_1,M_2,\dots$ | Desenhos alternativos avaliados no Capítulo 7. *19/11:* $M_1$ = sorteio das ativas ponderado pela espera, peso $(1+\text{meses desde a entrada})^{\beta}$, + lance pay-as-bid; $M_2$ = sorteio uniforme + lance de preço uniforme. (*16/11:* $M_1$ era o peso $\omega$ da excluída em sorteio comum, retirado) | — |
| $\beta$ | Expoente do peso pela espera no sorteio de $M_1$ ($\beta=0$ reproduz $M_0$) *(19/11)* | $\mathbb{R}_{\ge0}$ |
| $M_3$ | Família de desenhos sobre o lance de preço uniforme de $M_2$ *(22/11)*: $M_3^{r}(p)$ preço de reserva $p$; $M_3^{s}$ sorteio da sobra obrigatório; $M_3^{rs}(p)$ os dois; $M_3^{e}(\beta)$ sorteio ponderado pela espera. Escolhido: $M_3^{rs}(0{,}05)$ | — |
| $M_4$ | Desenho escolhido na busca de H5 *(23/11)*: $M_3^{rs}(0{,}05)$ com o sorteio das ativas ponderado pela espera, peso $(1+\text{meses desde a entrada})^{\beta}$, $\beta=0{,}25$. *(23/11, varredura de β)* $M_4(\beta)$: o mesmo desenho com expoente $\beta$; $M_4=M_4(0{,}25)$. A família de H5 incluía também variantes de lance fixo $M_4^{f}(p_f, n)$: até $n$ vencedores sorteados entre os que aceitam o preço postado $p_f$ | — |
| $p$ | Preço de reserva (lance mínimo) em $M_3^{r}$ e $M_3^{rs}$; preço pago $=\max(b_{(k+1)},p)$ *(22/11)* | fração de $C$ |
| $\mathcal{Q}(s,a)$ | Valor estimado da ação $a$ (lance) no estado $s$, tabela compartilhada pelos agentes *(22/11; não confundir com $Q(\Theta)$)* | — |
| $b^{st}_i$ | Lance previsto pela teoria estática para H1: $\min(\lambda_i+\bar b^e,\ v_i)$, $v_i=1-e^{-\theta_i\bar w_i/12}$ *(22/11)* | fração de $C$ |
| $\omega$ | Peso da cota excluída em sorteio comum — versão de 16/11 de $M_1$, fora da comparação *(16/11)* | $[0,1]$ |
| $p^{u}_t$ | Preço uniforme do lance em $M_2$: o $(g^b_t+1)$-ésimo maior lance ofertado *(16/11)* | fração de $C$ |

### Comportamento e calibração

| Símbolo | Significado | Domínio/unidade |
|---|---|---|
| $\pi_\phi$ | Política de lance paramétrica | $\pi_\phi:(z_{i,t},s_t)\mapsto b_{i,t}$ |
| $\phi$ | Vetor de parâmetros comportamentais | $\mathbb{R}^{d_\phi}$, $d_\phi\le 4$ |
| $\phi_0,\phi_1,\phi_2$ | Componentes de $\phi$ na política linear $b^*_{i,t}=\max(0,\ \phi_0+\phi_1\theta_i+\phi_2(T-t)/T)$ *(21/11)* | $\mathbb{R}$ |
| $\hat\Theta$ | Estimativa de $\Theta$ por SMM *(21/11)* | — |
| $\Theta$ | Vetor de parâmetros estruturais, $\Theta=(\phi,F_\theta,F_\lambda,\bar r,\eta)$; calibrados por SMM: $(\phi_0,\phi_1,\bar r)$ *(22/11; em 19/11, $(\phi_0,\bar r,\eta)$; em 16/11, $(\phi_0,m_s,\sigma_s)$)* | — |
| $\hat{\mu}$ | Vetor de momentos empíricos (dados do Bacen) | $\mathbb{R}^{d_\mu}$ |
| $\tilde{\mu}(\Theta)$ | Vetor de momentos simulados | $\mathbb{R}^{d_\mu}$ |
| $\Omega$ | Matriz de pesos do SMM | $\mathbb{R}^{d_\mu\times d_\mu}$, p.s.d. |
| $Q(\Theta)$ | Função objetivo, $(\hat\mu-\tilde\mu)^\top\Omega(\hat\mu-\tilde\mu)$ | $\mathbb{R}_{\ge0}$ |
| $\mu^{\text{cal}},\ \mu^{\text{tes}}$ | Partição dos momentos: calibração e teste (definida antes de ver ajuste) | — |
| $\Delta$ | Diferença simulado menos dado nos momentos de teste, $\tilde\mu^{\text{tes}}(\hat\Theta)-\hat\mu^{\text{tes}}$ *(21/11)* | $\mathbb{R}^{2}$ |
| $\Sigma$ | Covariância de $\Delta$: dado + simulação + incerteza de $\hat\Theta$ *(21/11)* | $\mathbb{R}^{2\times2}$ |
| $J$ | Estatística de Wald do teste de H2, $J=\Delta^\top\Sigma^{-1}\Delta$ *(21/11)* | $\mathbb{R}_{\ge0}$ |

### Critérios de avaliação

| Símbolo | Significado | Domínio/unidade |
|---|---|---|
| $U_i$ | Utilidade realizada do participante $i$ | unidades de $C$ |
| $\mathcal{W}(M)$ | Bem-estar agregado dos participantes sob o mecanismo $M$ | unidades de $C$ |
| $\mathcal{E}(M)$ | Dispersão do tempo de espera até a contemplação | assembleias |
| $\mathcal{S}(M)$ | Instabilidade do fundo (menor é melhor; nome de 22/11): fração das assembleias em que o sorteio previsto não ocorre por falta de saldo *(19/11)* | $[0,1]$ |
| $w_i$ | Tempo de espera de $i$ até a contemplação | assembleias |
| $e_i,\ \ell_i$ | Parte embutida e parte livre do lance pago por $i$ na contemplação *(19/11)* | fração de $C$ |
| $r_i$ | Assembleias restantes do prazo na contemplação de $i$ *(19/11)* | assembleias |
| $\mathcal{R}(M)$ | Tempo de restituição (menor é melhor; nome de 22/11): prazo médio entre a exclusão e a restituição das cotas excluídas *(19/11)* | assembleias |
| $a_{i,t}$ | Assembleias decorridas desde a entrada de $i$ no grupo, usado no peso de $M_1$ *(19/11)* | assembleias |

**Convenções.** Índice $i$ sempre participante, $t$ sempre assembleia. Valores monetários
sempre em fração do crédito $C$, nunca em reais, exceto em tabelas descritivas do Capítulo 5.
Lance sempre em percentual do próprio crédito — decorre do critério de desempate percentual
registrado em `ESTADO.md` §5.

## 6. Fontes de dados

| Fonte | Conteúdo | Periodicidade | Caminho local |
|---|---|---|---|
| Bacen — Banco de dados de consórcios | Doc. 4010/2080 (grupos, por administradora), Doc. 4110 (recursos por grupo), Dados por UF (contemplados por lance/sorteio) | Mensal e trimestral, desde 1997 | `data/raw/bacen/` |
| ABAC | Estatísticas agregadas do setor | Mensal | `data/raw/abac/` |

**Recorte adotado.** Segmento imóveis; período a partir de 01/01/2024 (vigência da
Res. BCB 285/2023). Séries anteriores são carregadas no painel mas marcadas por regime, e não
entram na calibração.

## 7. Convenções de escrita

- Norma: ABNT, conforme diretrizes da POLI-USP. Detalhe em `docs/GUIA-ABNT.md`.
- Cadeia de produção: markdown em `text/` → pandoc → LaTeX abnTeX2 → PDF.
- Idioma: português brasileiro. Resumo também em inglês.
- Voz: impessoal ("este trabalho propõe"), nunca primeira pessoa. Sem adjetivo valorativo.
- A Introdução **não antecipa resultados** — exigência expressa da EPUSP.
- Citação: sintaxe pandoc `[@chave2020]`, resolvida por `refs/refs.bib` e `refs/abnt.csl`.
- Matemática em LaTeX inline (`$x$`) e display (`$$`), compatível com pandoc.
- Figuras e tabelas: legenda acima em tabelas, abaixo em figuras; toda figura referenciada no
  texto antes de aparecer.
- Um arquivo `.md` por seção em `text/`, nomeado `NN-nome.md`, com frontmatter completo.

## 8. Instruções permanentes para a IA

1. **Nunca inventar referência bibliográfica.** Se a chave não existe em `refs/refs.bib` com PDF
   correspondente em `refs/pdfs/`, não cite. Se precisar de uma referência que não existe,
   escreva `[CITAR: descrição do que falta]`.
2. **Nunca inventar número de resultado.** Todo número no texto vem de um arquivo em `results/`.
   Se o resultado não existe ainda, escreva `[RESULTADO PENDENTE: qual]`.
3. **Usar exclusivamente a notação da seção 5.** Símbolo novo entra na tabela antes de aparecer
   no texto. Depois de 18/09, entrar na tabela exige decisão registrada.
4. **Respeitar o log de decisões** em `ESTADO.md` §4. Decisão registrada não se rediscute sem
   registrar a reabertura.
5. **Sinalizar mudança de escopo explicitamente.** Se a sugestão viola a seção 4 deste arquivo
   ou o corte de escopo em `docs/PLANO.md` §1, dizer isso antes de qualquer outra coisa.
6. **Checar insumos antes de escrever.** Se a seção depende de material que não está em disco,
   devolver a lista do que falta em vez do texto.
7. Preferir dizer "não sei" a produzir texto plausível sem lastro.
8. **Voz da monografia é distinta da voz da conversa.** No texto, impessoal e formal; e sem
   trejeitos de texto gerado — nada de "é importante notar", "vale destacar", listas de três
   adjetivos, ou parágrafo que abre anunciando o que o parágrafo vai dizer.
