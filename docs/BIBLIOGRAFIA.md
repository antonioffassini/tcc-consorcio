# Bibliografia verificada — TCC Consórcios

Todas as referências do Bloco A foram conferidas em busca nesta sessão contra fonte
primária ou lista de referências de artigo publicado. Estão em `refs/refs.bib`.
As do Bloco B são candidatas que **não** verifiquei — não entraram no `.bib` e não
devem ser citadas até você confirmar.

Fluxo: baixar o PDF → `refs/pdfs/<chave>.pdf` → rodar o prompt P3 → fichamento em
`refs/fichamentos/`. A auditoria acusa toda citação sem PDF, então o `.bib` só fica
limpo quando os arquivos estiverem em disco.

---

## Controle de status

Ciclo: `candidata` → `verificada` → `pdf baixado` → `fichada` → `citada`.
Só entra em `refs/refs.bib` a partir de `verificada`. Atualize esta tabela ao mudar de estado.

Atualizado em 22/11 (noite): 23 PDFs conferidos na página de rosto (título, autores, periódico, volume, páginas) e gravados em `refs/pdfs/` com o nome da chave. "pdf baixado" abaixo = PDF em disco **e** dados do `.bib` conferidos contra ele.

**Regra de versão (22/11):** cita-se a versão que está no PDF. Working paper não sustenta citação ao artigo publicado.

| Chave | Status | Próxima ação |
|---|---|---|
| **Fontes institucionais** | | |
| brasil2008lei11795, bcb2009circ3432, bcb2023res285 | pdf baixado (25/09) | — |
| bcb2023res362, bcb2024in525, bcb2024res381 | pdf baixado (25/09); entradas criadas no `.bib` em 22/11 | — |
| bcb2026consorcios | verificada | salvar página/CSV de referência |
| abac2026anuario | verificada, **sem PDF**: o download (materiais.abac.org.br/anuario-do-sistema-de-consorcios-2026) exige formulário com nome e e-mail | Pedro preencher e baixar |
| portoseguro2025regulamento, itau2024condicoes, sicredi2026regulamento, santander2026regulamento | pdf baixado (22/11) | conferir as cláusulas citadas e trocar os [CITAR] (4.2, 4.3) |
| santander2025regulamento | verificada, **PDF indisponível** (404) | substituir no texto por `santander2026regulamento` |
| ademicon2024contrato | verificada, **PDF indisponível**: o arquivo de mesmo nome em Downloads (63 KB) é uma página HTML de erro, não o contrato | localizar a versão vigente no site da Ademicon |
| **ROSCAs** | | |
| besley1993economics | pdf baixado (22/11, AER via JSTOR; o WP MIT-CEPR 90-014 sai) | ler primeiro |
| besley1994rotating | pdf baixado (22/11, REStud 61(4), 701–719) — nova. Não é a candidata *Allocative Performance* (WP de 1992), que segue candidata | — |
| anderson2002economics | pdf baixado (22/11, QJE 117(3), 963–995) | — |
| klonner2003rotating | pdf baixado (22/11, IER via JSTOR) | — |
| klonner2008private | pdf baixado (renomeado em 22/11) | ler primeiro |
| vandenbrink1997microeconomics | pdf baixado (22/11, EDCC via JSTOR) | — |
| kovsted1999rotating, handa1999economics | verificada, **sem PDF**: ScienceDirect bloqueia o navegador do Claude | Pedro baixar no Chrome (JDE 60(1)) |
| kuo1993loans | verificada, sem PDF | não bloqueante |
| **Econometria de leilões** | | |
| guerre2000optimal | pdf baixado (renomeado em 22/11) | — |
| athey2002identification | pdf baixado (22/11); DOI corrigido para 10.1111/j.1468-0262.2002.00435.x | ler primeiro |
| campo2011semiparametric, aradillas2013identification | pdf baixado (22/11, JSTOR) | — |
| athey2007nonparametric | verificada, **sem PDF** (Elsevier bloqueia) | Pedro baixar no Chrome |
| vickrey1961counterspeculation | pdf baixado | — |
| krishna2010auction | verificada, **sem PDF** (Elsevier bloqueia) | Pedro baixar caps. 2 e parte II no Chrome |
| **Calibração e crítica de Lucas** | | |
| mcfadden1989method | pdf baixado (22/11; Econometrica 57(5), 995–1026) — promovida de candidata | sustenta 6.3 |
| duffie1993simulated | pdf baixado (22/11; Econometrica 61(4), 929–952) — promovida | sustenta 6.3 |
| gourieroux1993indirect | pdf baixado (22/11; JAE 8(S1), S85–S118) — promovida | sustenta 6.3 |
| lucas1976econometric | pdf baixado — **o PDF é a reimpressão** em Brunner e Meltzer (Ed.), *Theory, Policy, Institutions*, North-Holland, 1983, p. 257–284, que confirma o original (CRCS v. 1, 1976, p. 19–46); nota no `.bib` | sustenta 4.5 e H4 |
| **Aprendizado por reforço em mercados** | | |
| calvano2020artificial | pdf baixado (22/11, AER via JSTOR; o WP de dez./2019 sai) | — |
| calvano2021imperfect | pdf baixado (23/11) — **versão aceita** (jan. 2021) do repositório Cadmus/EUI; ScienceDirect recusa o PDF mesmo no Chrome de Pedro. Nota no `.bib` | ao citar página/numeração de seção, conferir com o publicado |
| banchio2022artificial | pdf baixado — **é a versão arXiv; o `.bib` cita o EC'22** | decidir: trocar a entrada para o arXiv ou baixar a versão ACM |
| khezr2025use | **verificação posta em dúvida (22/11)**: não achei o artigo no JoES; existe arXiv 2404.15633, "Artificial Intelligence for Multi-Unit Auction design", de Peyman Khezr e **Kendall** Taylor (o `.bib` diz "Kelvin") | reconferir na fonte; até lá, não citar |
| canese2021multiagent | pdf baixado (22/11, MDPI) | — |
| erev1998predicting | pdf baixado (22/11; AER 88(4), 848–881) — nova | sustenta H1 (RL como modelo de comportamento) |
| dutting2019optimal | pdf baixado (22/11; ICML, PMLR 97, 1706–1715) — nova | desenho com aprendizado ($M_3$, cap. 8) |
| **RL e sistemas multiagente: fundamentos** | | |
| watkins1992qlearning | pdf baixado (22/11; Machine Learning 8, 279–292) — nova | sustenta 6.2, H1, H4 |
| sutton2018reinforcement | pdf baixado (22/11, PDF dos autores, 2. ed., ©2018/2020) — nova. **Ficou em Downloads** (73 MB, acima do limite de cópia): mover à mão | sustenta 6.2 |
| busoniu2008comprehensive | pdf baixado (22/11, IEEE via USP) — nova | não estacionariedade; critério de convergência |
| hernandezleal2019survey | pdf baixado (22/11; JAAMAS 33, 750–797) — nova | limitação em 8.3 |
| **Simulação baseada em agentes** | | |
| axtell1996aligning | pdf baixado (22/11; CMOT 1(2), 123–141) — nova | **sustenta o docking (6.5)** |
| **Consórcio brasileiro** | | |
| vandoornik2024savings | pdf baixado (22/11; BCB WP 610, dez./2024; também BIS WP 1236) — nova | modelo teórico do desenho do consórcio; 3.6 e cap. 1 |
| vandoornik2024housing | pdf baixado (22/11; BCB WP 612, dez./2024) — nova | usa o sorteio como experimento natural; 3.6 |
| van Doornik, Gomes, Schoenherr e Skrastins (2024), AER 114(6), 1854–1881, DOI 10.1257/aer.20230585 | **verificada na página da AEA, sem PDF** (Cloudflare bloqueia o PDF; o WP 547 do BCB foi baixado, mas não sustenta a citação) | Pedro baixar no Chrome → `vandoornik2024financial.pdf` |
| Freoa (2014), dissertação, FD-USP, *Do contrato de participação em grupo de consórcio...* | candidata (teses.usp.br não abriu no navegador do Claude) | baixar; natureza jurídica do contrato (cap. 2) |
| **Bloqueadas no navegador do Claude, a baixar por Pedro** | | |
| sargent2015introductory | pdf baixado (23/11; WSC 2015, p. 1729–1740, informs-sim.org). Substitui Sargent (2013, J. Simulation), bloqueado pela T&F e sem cópia aberta | V&V do simulador (6.4) |
| zheng2022ai | pdf baixado (23/11; Sci. Adv. 8(18), eabk2607, via PMC no Chrome de Pedro) | desenho de política com RL multiagente |
| Asker, Fershtman e Pakes (2024), J. Economics & Management Strategy 33(2), 276–304 | candidata (Wiley bloqueia; DOI não conferido) | desenho do algoritmo muda o resultado (H4) |

---

## Antes das referências: dois achados institucionais que mudam o Capítulo 4

Apareceram na busca e são mais importantes que qualquer artigo desta lista, porque
afetam a formalização do modelo. Ambos precisam ser confirmados no normativo do
Bacen antes de virar hipótese de modelagem.

**1. O número de contemplações por lance é endógeno ao saldo do fundo comum.** A
administradora verifica o caixa do grupo, deduz os créditos dos contemplados por
sorteio, e só então define quantas contemplações por lance cabem naquela assembleia.
Se não há recurso, não há contemplação — mesmo com lance vencedor, e o valor ofertado
é devolvido.

Isso não é detalhe. Significa que o número de vencedores por rodada é uma variável de
estado, não um parâmetro; que existe um acoplamento direto entre inadimplência e
probabilidade de contemplação; e que o "leilão" do consórcio é de múltiplas unidades
com oferta estocástica. Nenhum dos modelos de ROSCA da literatura tem essa
característica — eles assumem um pote por período. **É possivelmente a sua principal
fonte de originalidade em relação a Klonner e a Besley-Coate-Loury.**

**2. O critério de desempate é percentual, não absoluto.** Quando dois consorciados do
mesmo grupo têm créditos de valores diferentes e ofertam lances iguais em valor,
vence quem ofertou o maior percentual do próprio crédito contratado. E o critério pode
variar por contrato.

Consequência para o modelo: a ação do agente é naturalmente o percentual do crédito,
não o valor em reais. Isso muda o espaço de ações e normaliza a heterogeneidade de
ticket entre participantes do mesmo grupo.

---

## Bloco A — Verificadas

### A.1 ROSCAs (Capítulo 3.2)

**Besley, Coate e Loury (1993).** *The Economics of Rotating Savings and Credit
Associations.* American Economic Review, 83(4), 792–810.
O artigo fundador. Compara alocação aleatória e por lance num modelo de poupança para
bem durável indivisível. O resultado central é o que você precisa: sob hipótese
razoável de preferências, a alocação aleatória é preferível **quando os indivíduos têm
gostos idênticos** — e essa conclusão não se sustenta quando há heterogeneidade.
É a formulação teórica exata da sua H3, e a heterogeneidade é justamente o que seu
modelo introduz. Comece a revisão por este.

**Kovsted e Lyk-Jensen (1999).** *Rotating Savings and Credit Associations: The Choice
between Random and Bidding Allocation of Funds.* Journal of Development Economics,
60(1), 143–172.
Trata diretamente da escolha entre os dois mecanismos — o mesmo par que a regulação
brasileira fixou. Precedente direto da pergunta de pesquisa.

**Klonner (2003).** *Rotating Savings and Credit Associations When Participants Are
Risk Averse.* International Economic Review, 44(3), 979–1005.
Modela a ROSCA como sequência de leilões ascendentes com participantes avessos a risco
e renda estocástica. É a ponte formal entre ROSCA e teoria de leilões, e a aversão a
risco é hipótese plausível para o consorciado brasileiro.

**Klonner (2008).** *Private Information and Altruism in Bidding Roscas.* The Economic
Journal, 118(528), 775–800.
**O precedente metodológico mais próximo do seu trabalho.** Apresenta técnica de
estimação estrutural semiparamétrica para leilões de ROSCA e identifica interações
entre características do grupo e comportamento dos participantes. Leia antes de
escrever o Capítulo 6 — ele já resolveu parte do problema de identificação que você
vai enfrentar, em contexto vizinho.

**Handa e Kirton (1999).** *The Economics of Rotating Savings and Credit Associations:
Evidence from the Jamaican 'Partner'.* Journal of Development Economics, 60(1), 173–194.
Evidência empírica em ROSCA de país em desenvolvimento. Útil como comparação de
magnitude, não como método.

**van den Brink e Chavas (1997).** *The Microeconomics of an Indigenous African
Institution: The Rotating Savings and Credit Association.* Economic Development and
Cultural Change, 45(4), 745–772.
Microfundamentação institucional. Secundário.

**Kuo (1993).** *Loans, Bidding Strategies and Equilibrium in the Discount Bid Rotating
Credit Association.* Academia Economic Papers, 21, 261–303.
Equilíbrio de estratégias de lance em ROSCA de lance com desconto. Difícil de obter —
periódico taiwanês. Se não achar, não é bloqueante.

### A.2 Econometria estrutural de leilões (Capítulo 3.4 e 6.3)

**Athey e Haile (2002).** *Identification of Standard Auction Models.* Econometrica,
70(6), 2107–2140.
**A referência que sustenta a viabilidade metodológica do seu TCC.** O resultado que
importa: o modelo mais simples — valores privados independentes e simétricos — é
identificado não-parametricamente **mesmo quando se observa apenas o preço de
transação de cada leilão**. Para modelos mais ricos, a identificação depende de
informação adicional: identidade do vencedor, algum lance além do preço, variação
exógena no número de participantes, ou covariáveis dos participantes. Você tem
variação no tamanho do grupo e covariáveis de grupo — ou seja, está dentro das
condições que o artigo mapeia. Esta é a citação que responde à pergunta "como você
pode estimar isso sem observar os lances".

**Athey e Haile (2007).** *Nonparametric Approaches to Auctions.* Handbook of
Econometrics, 6A, cap. 60, 3847–3965.
Capítulo de handbook. É o que você lê primeiro para se orientar no campo, antes do
artigo de 2002.

**Guerre, Perrigne e Vuong (2000).** *Optimal Nonparametric Estimation of First-Price
Auctions.* Econometrica, 68(3), 525–574.
O método de referência quando se observam todos os lances. Você cita como o que
**não** dá para fazer no seu caso, e é assim que se justifica o SMM.

**Campo, Guerre, Perrigne e Vuong (2011).** *Semiparametric Estimation of First-Price
Auctions with Risk-Averse Bidders.* The Review of Economic Studies, 78(1), 112–147.
Aversão a risco na estimação estrutural. Complementa Klonner (2003).

**Aradillas-López, Gandhi e Quint (2013).** *Identification and Inference in Ascending
Auctions with Correlated Private Values.* Econometrica, 81(2), 489–534.
Valores correlacionados em leilão ascendente. Relevante se você admitir que os
consorciados de um grupo têm valorações correlacionadas — o que é plausível, dado que
compartilham segmento de bem e, com frequência, região.

### A.3 Aprendizado por reforço em mercados (Capítulo 3.5)

**Banchio e Skrzypacz (2022).** *Artificial Intelligence and Auction Design.*
Proceedings of the 23rd ACM Conference on Economics and Computation (EC '22).
arXiv:2202.05947.
**A referência central da sua H1.** Estuda leilões repetidos jogados por agentes de
Q-learning e encontra que leilões de primeiro preço sem feedback adicional convergem
para resultados tacitamente colusivos — lances abaixo das valorações — enquanto os de
segundo preço convergem para o equilíbrio de Nash estático. Ou seja: **agentes que
aprendem divergem da previsão de equilíbrio estático, e a divergência depende do
formato do leilão.** É exatamente a estrutura da sua H1, num contexto vizinho, com
metodologia publicada. Se existe um artigo para ancorar seu trabalho, é este.

**Calvano, Calzolari, Denicolò e Pastorello (2020).** *Artificial Intelligence,
Algorithmic Pricing, and Collusion.* American Economic Review, 110(10), 3267–3297.
O trabalho que legitimou a agenda de agentes de Q-learning em modelos econômicos
canônicos, publicado no periódico mais exigente da área. Mostra que os algoritmos
aprendem consistentemente a cobrar preços supracompetitivos sem comunicação entre si,
e que o resultado é robusto a assimetrias de custo e demanda, ao número de jogadores e
a formas de incerteza. Cite-o para justificar a escolha metodológica: agentes simples
que aprendem produzem resultados economicamente interpretáveis e replicáveis.
Código e dados estão públicos no openICPSR.

**Calvano et al. (2021).** *Algorithmic Collusion with Imperfect Monitoring.*
International Journal of Industrial Organization, 79, 102712.
Extensão para monitoramento imperfeito — situação do consorciado, que não observa os
lances dos demais. Diretamente aplicável.

**Khezr e Taylor (2025).** *The Use of Artificial Intelligence for Auction Design.*
Journal of Economic Surveys.
Survey recente do campo. Serve para o posicionamento do 3.6 e para garantir que você
não perdeu trabalho relevante.

**Canese et al. (2021).** *Multi-Agent Reinforcement Learning: A Review of Challenges
and Applications.* Applied Sciences, 11(11), 4948.
Revisão técnica de MARL. Referência de método para o 6.2.

---

## Bloco B — Candidatas não verificadas

Apareceram como citações em listas de referência de terceiros ou vieram do meu
conhecimento prévio, e **não** confirmei contra fonte primária. Confirme antes de
usar. Não estão no `refs.bib`.

| Candidata | O que seria | Por que importa |
|---|---|---|
| Besley, Coate e Loury — *On the Allocative Performance of ROSCAs* | Existe como working paper (Princeton 163; BU IED 26, 1992). A versão publicada e seus dados bibliográficos precisam ser confirmados | Complemento direto do artigo de 1993 |
| Calomiris e Rajaraman (1998) | Sobre o papel das ROSCAs: bens duráveis indivisíveis vs. seguro contra eventos | Citado por Klonner; fundamenta a interpretação de urgência |
| Anderson e Baland (2002), QJE | ROSCAs e alocação intradomiciliar | Motivação alternativa para participação |
| Gouriéroux, Monfort e Renault (1993) | Inferência indireta | Base metodológica do seu SMM |
| McFadden (1989), Econometrica | Método de momentos simulados | Idem |
| Duffie e Singleton (1993), Econometrica | Estimação por momentos simulados para séries temporais | Idem |
| Klonner e Rai | Racionamento de crédito e inadimplência em ROSCAs sul-indianas | Ponte com o seu critério de estabilidade do fundo |
| Guerre, Perrigne e Vuong (2009) | Aversão a risco e identificação | Complemento de Campo et al. (2011) |

As três de SMM são as mais urgentes de confirmar, porque sustentam o Capítulo 6.3
inteiro. São referências canônicas e certamente existem — mas eu não as verifiquei
nesta sessão, e a regra do projeto é que isso significa que elas não entram.

---

## Sobre a literatura brasileira: um resultado negativo relevante

**Atualização de 22/11:** a busca achou uma linha de pesquisa sobre consórcio, em inglês, de van Doornik (BCB/BIS), Gomes, Schoenherr e Skrastins: AER 2024 (efeito do acesso ao crédito, com o sorteio como experimento natural), BCB WP 610 (*Savings-and-Credit Contracts*, modelo teórico do contrato) e BCB WP 612 (habitação e fecundidade). Nenhum desses trabalhos avalia regras alternativas de contemplação: eles usam o sorteio como fonte de variação aleatória ou modelam o contrato como mecanismo de seleção. Isso sustenta o ineditismo do 3.6 com mais força do que a busca vazia sustentava. O parágrafo abaixo é de 12/09.

Busquei literatura acadêmica brasileira sobre o mecanismo de contemplação — desenho,
comportamento de lance, eficiência alocativa — e **não localizei nada**. O que aparece
é material institucional da ABAC, conteúdo comercial de administradoras, e literatura
jurídica sobre consórcios públicos, que é outro objeto inteiramente.

Isso é bom sinal para a originalidade e ruim para o rigor: ausência de resultado em
busca aberta não é prova de ausência de literatura. Antes de afirmar ineditismo no
Capítulo 3.6 — e a banca vai cobrar essa afirmação —, esgote as bases próprias:

- **BDTD** (Biblioteca Digital Brasileira de Teses e Dissertações)
- **Biblioteca Digital de Teses e Dissertações da USP**
- **Catálogo de Teses e Dissertações da CAPES**
- **SciELO** e **SPELL** (periódicos de administração e economia)
- **Working papers do próprio Banco Central** — o regulador publica série de trabalhos
  técnicos e é o candidato mais provável a ter estudado o próprio setor

Strings sugeridas, em português e inglês: *consórcio contemplação lance eficiência*;
*consórcio mecanismo alocação*; *consórcio reserva técnica atuarial*; *Brazilian
consortium ROSCA*; *consorcio bidding allocation Brazil*.

Registre a busca — bases, strings, datas, resultados — enquanto executa. A seção 3.1
exige isso, e reconstruir depois é retrabalho.

---

## Ordem de leitura sugerida

1. Athey e Haile (2007) — orientação no campo
2. Besley, Coate e Loury (1993) — a pergunta teórica
3. Klonner (2008) — o precedente metodológico mais próximo
4. Banchio e Skrzypacz (2022) — a âncora da H1
5. Athey e Haile (2002) — a justificativa de identificação
6. Calvano et al. (2020) — a legitimação metodológica
7. O restante, conforme os capítulos exigirem

Os quatro primeiros bastam para você escrever o Capítulo 3.6 em rascunho e defender a
tese numa conversa com o Cugnasca.
