# Roteiro de fala v2 — Seminário de DDD (TAPOO)

*23/11/2026 · feito para os 33 slides atuais (`Seminario-DDD-Consorcio.pdf`), sem mudar nenhum slide. Substitui a seção "Roteiro slide a slide" do guia de 17/11. Checklist de ensaio, plano B do dia e a troca com o grupo 3 continuam valendo no guia antigo.*

> **Pendente:** a conversa com o Gemini ainda não foi incorporada. Quando ela chegar, entra nos slides marcados com ◆ (onde há espaço para exemplo externo) e na seção de perguntas.

---

## 0. Três regras desta versão

1. **Cada repetição dos slides ganha um ângulo novo.** O deck volta cinco vezes ao art. 23, quatro à ordem sorteio → lance e quatro à ideia de contexto. A fala nunca repete o que já foi dito: em cada volta o mesmo fato é visto por outro lado (econômico, linguístico, transacional, formal, defensivo). O mapa está na seção 1. Quem fala deve conhecê-lo, para não "explicar de novo".
2. **Exemplo de fora antes, consórcio depois.** Nos blocos de teoria (2 a 4), cada conceito abre com um exemplo clássico, de fora do consórcio, que a plateia já conhece (nota de dinheiro, pedido de compra, NF-e). O consórcio entra como segunda aplicação, então o caso (5a e 5b) é a terceira vez que o conceito aparece, e a mais funda.
3. **O slide mostra, a fala explica o porquê.** Não ler tabela. Ler, no máximo, uma linha de tabela, e sempre a mais surpreendente.

**Marcadores:** ⏱ tempo do slide · ❓ a pergunta que o slide responde · 🔁 ângulo novo (onde o slide repete um tema) · 🖱 clique · ➜ ponte para o próximo · ◆ espaço para exemplo do Gemini.

---

## 1. Mapa anti-repetição

| Tema que se repete | Onde aparece | Ângulo de cada aparição |
|---|---|---|
| **Art. 23** (só se contempla com dinheiro) | 17 · 18 · 20 · 22 · 26 | **17 econômico:** o número de vagas não é fixado por ninguém, sai do caixa. **18 linguístico:** a regra vira um predicado com nome, `cobre`. **20 transacional:** cota e fundo mudam juntos, então não podem estar em contextos diferentes. **22 formal:** I1 sozinha não basta, precisa de I2. **26 defensivo:** a regra aparece duas vezes no código, como pergunta e como guarda |
| **Ordem sorteio → lance** | 15 · 17 · 22 · 23 · 26 | **15 POO:** a estratégia troca o "como", a raiz guarda o "quando". **17 regulatório:** a precedência protege quem não tem liquidez. **22:** é uma invariante sobre sequência, não sobre estado (rara). **23:** a regra de parada, que contraria a intuição. **26:** Template Method sem herança |
| **Contexto delimitado** | 9 · 20 · 21 · 31 | **9:** definição pelo significado. **20:** o caso negativo, quando *não* separar. **21:** poder, ou seja, quem se adapta a quem. **31:** resumo em uma frase |
| **Linguagem ubíqua** | 7 · 18 · 19 · 31 | **7:** definição e custo da tradução. **18:** o especialista é um texto, e isso tem vantagem e defeito. **19:** a linguagem como ferramenta de achar bug. **31:** resumo |
| **`CotaContemplada`** | 7 · 13 · 18 · 25 | **7:** nome vindo da lei. **13:** o que é um evento (fato no passado). **18:** linha da tabela, não comentar. **25:** dois consumidores que contam diferente |
| **Agregado** | 12 · 20 · 22 · 26 · 31 | **12:** regras de Vernon com exemplo de pedido. **20:** o agregado decide a fronteira do contexto. **22:** o que ele garante. **26:** como garante, em código. **31:** resumo |

---

## 2. Tempos

Fala total de **41 min**, com 4 de folga até o teto de 45. Mais tempo para o miolo (blocos 2, 3 e 4) e para o caso (5a e 5b); abertura, ferramentas, limites e tendências foram comprimidos.

| Bloco | Slides | Quem | Antes | **Agora** | Relógio ao terminar |
|---|---|---|---|---|---|
| Abertura | 1–3 | Pedro | 3 | **2:00** | 2:00 |
| 1. Definição e contexto | 4–6 | Pedro | 4 | **2:30** | 4:30 |
| 2. Conceitos estratégicos | 7–10 | Pedro | 6 | **7:00** | 11:30 |
| 3. Conceitos táticos | 11–13 | Antônio | 5 | **6:30** | 18:00 |
| 4. POO e arquitetura | 14–16 | Antônio | 4 | **4:30** | 22:30 |
| 5a. Caso: linguagem e contextos | 17–21 | Pedro | 5 | **7:00** | 29:30 |
| 5b. Caso: agregado ao código | 22–26 | Antônio | 5 | **7:30** | 37:00 |
| 6. Ferramentas | 27 | Antônio | 2 | **1:00** | 38:00 |
| 7. Vantagens, limites, pesquisa | 28–29 | Antônio | 3 | **1:30** | 39:30 |
| 8. Tendências e síntese | 30–33 | Pedro | 2 | **1:30** | 41:00 |

Pedro fala 20 min e Antônio 21. **Marcos de relógio:** 11:30 no fim do slide 10, 22:30 no fim do 16, 37:00 no fim do 26.

---

## 3. Roteiro slide a slide

### Abertura · Pedro · 2:00

**1 · Capa** ⏱ 0:15
"Boa tarde. Eu sou o Pedro, este é o Antônio. Vamos falar de modelagem com DDD, e em vez de um exemplo de livro vamos usar um domínio que estamos implementando de verdade: o consórcio."

**2 · Cem cotas, uma carta por mês** ⏱ 1:15 · ❓ quem leva?
"Cem pessoas, cada uma paga 1% do valor do crédito por mês. No fim do mês o fundo tem exatamente uma carta de crédito. Noventa e nove vão continuar esperando. Quem leva?"
*(pausa de dois segundos)*
"A lei responde em uma frase: primeiro sorteio; se sobrar dinheiro, lance. Parece uma regra de bingo. Mas, nessa frase, há uma pergunta escondida que um sistema precisa responder toda vez: *quantas* pessoas levam neste mês? A resposta não está no contrato, está no caixa. Guardem isso, porque é a regra que vai decidir o desenho do modelo inteiro."
Rodapé em uma frase: "a conta é didática, sem taxa de administração".

**3 · Roteiro** ⏱ 0:30
"São oito partes. A promessa é uma só: nenhum conceito vai ficar no abstrato. Cada um vai aparecer duas vezes: primeiro num exemplo que vocês conhecem, depois no consórcio." ➜ "E a primeira pergunta é: por que alguém precisou inventar isso?"

---

### 1. Definição e contexto · Pedro · 2:30

**4 · O problema que o DDD ataca** ⏱ 0:50 · ❓ por que mais uma metodologia?
Ler a frase grande e parar dois segundos. Depois:
"Pensem em onde um sistema de banco quebra. Quase nunca é porque o banco de dados não aguentou. Quebra porque alguém implementou 'juros' achando que era simples e era composto, ou porque 'cliente' no cadastro não é o mesmo 'cliente' da cobrança. O erro mora na tradução entre o que o negócio quer dizer e o que o código faz. DDD é a disciplina de diminuir essa tradução."

**5 · De onde vem** ⏱ 0:50
Não ler os cartões. Contar como uma história em quatro tempos:
"2003: o Evans dá nome às coisas. É o livro azul; o exemplo dele é um sistema de transporte de carga, cheio de rotas e escalas, nada a ver com web. 2013: o Vernon pergunta 'tá, e como implementa?', e é dele a parte de agregados e eventos que vamos usar. 2015: o Evans solta um resumo gratuito, que é a nossa referência para o mapa de contextos. 2021: o Khononov liga tudo a microsserviços e a estratégia de negócio. Ou seja, o vocabulário tem vinte anos; o que mudou foi onde ele é aplicado."

**6 · Quando vale a pena** ⏱ 0:50
"A coluna da direita é tão importante quanto a da esquerda. Se o sistema é um cadastro de alunos, DDD é cerimônia: vocês vão escrever dez classes para fazer um INSERT." Um item da esquerda: "O domínio tem vocabulário próprio." Fechar: "O consórcio tem tudo da esquerda: lei própria, regras que interagem entre si e uma pesquisa em cima. Se DDD não valer aqui, não vale em lugar nenhum." ➜ "Começando pelo conceito que sustenta todos os outros."

---

### 2. Conceitos estratégicos · Pedro · 7:00

**7 · Linguagem ubíqua** ⏱ 1:45 · ❓ qual é o conceito central? · 🔁 *definição e custo da tradução*
◆ *exemplo externo do Gemini, se houver um melhor*
"Exemplo de fora: em 1999 a NASA perdeu a sonda Mars Climate Orbiter porque um time calculava em unidade inglesa e o outro esperava unidade métrica. Os dois códigos estavam certos, cada um na sua língua. O erro estava na fronteira, na tradução que ninguém escreveu.
Linguagem ubíqua é a decisão de que não haverá tradução *dentro* de um contexto: a palavra da lei, a palavra da reunião e o nome da classe são a mesma palavra. Sigam as três caixas: 'contemplação' no art. 22, 'a cota foi contemplada' na conversa, `CotaContemplada` no código.
A consequência prática é a do rodapé, e é a frase para anotar: se o termo muda na conversa, muda no código. Renomear uma classe é barato. Manter dois nomes para a mesma coisa custa caro, e esse custo não aparece de uma vez: vai entrando aos poucos, a cada pessoa nova no projeto."

**8 · Subdomínios** ⏱ 1:30 · ❓ onde gastar esforço?
◆
"Pensem num app de entrega de comida. Fazer o casamento entre pedido, restaurante e entregador em tempo real é o que faz a empresa ganhar ou perder: é núcleo. O cadastro de cardápio precisa existir, mas não diferencia ninguém: é suporte. Pagamento e login, ninguém deveria escrever do zero: é genérico, compra-se.
A classificação serve para uma decisão de alocação, a mesma de um gestor de portfólio: onde vai o melhor time e o melhor modelo. No nosso caso, o mecanismo de contemplação é núcleo, e é ele que recebe DDD completo. A partida do jogo é suporte, com modelo mais simples. Persistência e gerador aleatório são genéricos.
Detalhe que costuma passar: o gerador aleatório é genérico *como tecnologia*, mas o sorteio é núcleo *como regra*. Vamos ver no bloco 4 que isso vira uma porta."

**9 · Contexto delimitado** ⏱ 2:00 · ❓ e quando a mesma palavra muda de sentido? · 🔁 *definição pelo significado*
◆
"Exemplo clássico: 'produto'. Para vendas, produto tem preço e descrição. Para o estoque, tem peso, dimensões e posição na prateleira. Para a contabilidade, é uma conta de custo. Tentar fazer uma classe `Produto` que sirva aos três dá aquela classe com quarenta campos, metade nula em cada uso. A saída do DDD é aceitar que são três modelos, cada um válido dentro de uma fronteira.
Na tabela, a linha que importa é 'ganhar'." *(apontar)* "No jogo, ganhar é ser contemplado antes de a urgência vencer. No núcleo, a palavra não existe: a lei não tem vencedor; todo mundo em dia acaba contemplado, a única diferença é *quando*. Se o conceito de 'ganhar' vazar para o núcleo, o modelo passa a mentir sobre a lei.
Por isso o rodapé: a fronteira é de linguagem, não de pasta. Duas pastas com a mesma língua são um contexto. Uma pasta com duas línguas são dois contextos mal separados."

**10 · Mapa de contextos** ⏱ 1:45
"Se há vários contextos, eles precisam conversar, e o mapa descreve como e *quem manda*. Um exemplo brasileiro para cada um dos que mais aparecem:
— **Conformista:** quem emite nota fiscal eletrônica não negocia o layout com a Receita. Aceita o modelo do de cima como ele é.
— **Linguagem publicada:** o próprio XML da NF-e. Um esquema documentado e versionado que qualquer sistema pode ler, sem compartilhar código.
— **Camada anticorrupção:** quando você integra com um sistema legado de banco, escreve um tradutor para que os nomes e as gambiarras dele não contaminem o seu modelo.
— **Cliente/fornecedor:** o de baixo pede, o de cima planeja e entrega. É uma relação de prioridade entre times.
Três desses vão aparecer no nosso mapa: cliente/fornecedor, conformista e linguagem publicada. Guardem a NF-e, porque a nossa ponte com o TCC funciona do mesmo jeito."
➜ **Passagem:** "Isso é o desenho no atacado: fronteiras e relações. O Antônio mostra agora as peças com que se constrói um modelo por dentro."

---

### 3. Conceitos táticos · Antônio · 6:30

**11 · Entidade e objeto de valor** ⏱ 2:15 · ❓ o que tem identidade?
◆
"Uma nota de cem reais. Se eu te devo cem e te pago com outra nota de cem, você não reclama. Para você, a nota é um objeto de valor: vale pelo que ela é, e duas iguais são intercambiáveis. Agora, para o Banco Central rastreando falsificação, cada nota tem número de série e história: é uma entidade. O mesmo objeto do mundo pode ser entidade ou valor, e quem decide é o contexto. Isso amarra com o que o Pedro acabou de mostrar.
No consórcio: a cota 137 continua sendo a 137 depois de pagar, dar lance ou ser contemplada. Dois cotistas com o mesmo saldo e o mesmo perfil continuam sendo cotas diferentes. Já um lance de 12% é igual a qualquer outro lance de 12%.
Agora o código." *(apontar o `record`)* "Em Java 21 o `record` é feito para isto: campos finais, `equals` e `hashCode` por valor gerados pelo compilador. O que o compilador não faz é a regra, e ela vai no construtor compacto: a validação roda uma vez, na construção, e daí em diante nenhum `Lance` negativo existe no sistema. Não é preciso checar em cada método que recebe um lance; o tipo já garante.
Ganho menos óbvio: o tipo carrega a unidade. Todos os nossos valores são fração do crédito. Se fossem `double` soltos, nada impediria somar um percentual de lance com um número de assembleia. É o mesmo erro da sonda da NASA, agora dentro do código."

**12 · Agregado e raiz** ⏱ 2:30 · ❓ qual é a unidade de consistência? · 🔁 *regras de Vernon, exemplo de fora*
◆
"Exemplo clássico: um pedido de compra com itens e um limite de crédito. A regra 'o total do pedido não passa do limite' envolve todos os itens ao mesmo tempo. Se qualquer parte do sistema puder mexer num item direto, alguém adiciona um item e estoura o limite sem que ninguém perceba. A solução é dizer: pedido e itens formam um agregado, e só se fala com o pedido. `pedido.adicionarItem(...)`, nunca `item.setQuantidade(...)`.
As quatro regras da esquerda são isso. O Vernon resume em quatro conselhos que valem decorar: modele dentro do agregado só as invariantes verdadeiras; prefira agregados pequenos; referencie outros agregados só pela identidade; e entre agregados, aceite consistência eventual.
No consórcio, a raiz é o `Grupo`, com as cotas e o fundo dentro. A frase-chave: o jogo nunca altera uma cota. Pede ao grupo que faça a assembleia.
Vou já antecipar a objeção, porque é boa: 'mas o Vernon manda agregado pequeno, e um grupo tem centenas de cotas'. A resposta vem no slide 22; por enquanto, fiquem com a primeira regra dele, que tem precedência sobre a segunda: o tamanho é o tamanho da invariante."

**13 · Os outros blocos** ⏱ 1:45 · 🔁 *o que é um evento*
Não ler os seis. Dar uma ideia por par:
"**Evento de domínio** é um fato, no passado, que importa ao especialista: `CotaContemplada`, não `ContemplarCota`. O tempo verbal é a regra. Um comando pode ser recusado; um fato já aconteceu e não se discute.
**Repositório** dá a ilusão de uma coleção em memória: o domínio pede 'me dá a partida 42' e não sabe se veio de Postgres ou de um mapa.
**Fábrica** existe quando criar o objeto válido é complicado: `Grupo.constituir` sorteia os perfis de todas as cotas antes de o grupo existir. Um construtor com quinze parâmetros seria o sintoma.
**Serviço de domínio** é a operação que não tem dono natural. Apurar os lances envolve todas as ofertas e o saldo; não é responsabilidade de uma cota.
**Módulo:** reparem nos nomes dos pacotes, `assembleia` e `cobranca`, e não `controllers`, `services`, `repositories`. Quem abre o projeto deve ver do que o sistema trata, não o framework que ele usa."
A invariante, só apontar: "a invariante a gente explora no caso."

---

### 4. POO e arquitetura · Antônio · 4:30

**14 · Anêmico ou rico** ⏱ 1:45 · ❓ o que DDD muda em POO?
"O Fowler chamou o da esquerda de modelo anêmico: tem cara de orientação a objetos, mas é procedural. O objeto é um saco de getters e setters, e a regra mora num serviço qualquer. O problema não é estético. Nesse código, nada impede que um segundo serviço faça `fundo.setSaldo(-3)`. A invariante existe só na cabeça de quem escreveu o primeiro `if`.
À direita vale o princípio *tell, don't ask*: não pergunte o saldo ao fundo para decidir no lugar dele; mande o grupo fazer a assembleia, e ele protege as próprias regras. Imaginem o caixa eletrônico: você não pede o saldo e depois abre a gaveta para pegar o dinheiro; você pede o saque, e quem recusa é a máquina.
O rodapé é a frase do bloco: encapsulamento deixa de ser esconder campo atrás de getter e passa a ser proteger invariante. Um setter público é uma porta aberta para qualquer invariante."

**15 · Padrões com nomes do domínio** ⏱ 1:45 · 🔁 *POO: a estratégia troca o "como", a raiz guarda o "quando"*
"Dois padrões do GoF, com uma diferença: o nome da classe é do domínio, não do padrão. Ninguém aqui escreve `SorteioStrategy`.
**Strategy, por composição.** Uma regra de contemplação é um par: como sortear e como apurar lance. M0 é a regra vigente; M1 e M2 são as alternativas que o TCC avalia. M1 troca só o sorteio; M2 troca só o lance. Por isso a regra é composta de duas peças, e não uma hierarquia de herança: com herança teríamos uma subclasse por combinação.
Isso já deixou de ser hipótese. Esse desenho veio do simulador Python do TCC, onde um mecanismo é literalmente um par `(lance, sorteio)` numa dataclass imutável. Depois que este slide foi feito, o TCC acrescentou mais duas regras, M3 e M4, como novas combinações dessas peças. É o aberto/fechado na prática: estendeu sem reescrever a assembleia.
**State.** Cada situação da cota responde às perguntas que o grupo faz: posso dar lance? concorro ao sorteio? quanto custo se for sorteada? Sem State, essas perguntas viram `if (sit == A || sit == B)` espalhados pelo código, que é exatamente o que o motor Python tem hoje. Com State, adicionar uma situação nova é adicionar uma classe, e o compilador mostra todo lugar que precisa responder a ela.
O rodapé é o mais importante: a ordem sorteio → lance fica no agregado. A estratégia decide *como*; a raiz decide *quando*. É o princípio de Hollywood, 'não nos chame, nós chamamos você': as estratégias são chamadas pelo grupo, na ordem dele."

**16 · Isolar o domínio** ⏱ 1:00
"Uma frase só, porque o grupo 3 faz isso em detalhe: camadas, hexagonal, *clean* e *onion* discordam nos nomes e concordam numa regra: a dependência aponta para o domínio. É a inversão de dependência do SOLID aplicada à arquitetura inteira.
Um exemplo nosso que mostra por que isso é DDD e não só arquitetura: o sorteio precisa de aleatoriedade, mas o domínio não importa `java.util.Random`. Ele declara uma porta, `GeradorAleatorio`. No teste, injetamos um gerador com semente fixa e verificamos que o sorteio é uniforme. No jogo, o adaptador usa o gerador real. A regra fica no domínio; a tecnologia fica do lado de fora."
➜ **Passagem:** "Com as peças na mesa, vamos montar o modelo de verdade. O Pedro começa pelo lado estratégico do caso."

---

### 5a. O caso: linguagem e contextos · Pedro · 7:00

**17 · O consórcio, em um desenho** ⏱ 1:30 · ❓ o que exatamente estamos modelando? · 🔁 *art. 23 econômico; precedência regulatória*
"Agora a terceira volta: os mesmos conceitos, com o peso do domínio real. Sigam o dinheiro da esquerda para a direita: parcelas entram, o fundo acumula, o sorteio gasta primeiro, o lance gasta o que sobrou, e sai crédito ou restituição.
As três regras numeradas são as que fazem o domínio ser difícil:
— **A 1, art. 23:** o número de contemplações do mês não é um parâmetro, é uma consequência do caixa. Num mês bom, saem três cartas; num mês com muita gente excluída, pode não sair nenhuma. Quem modela isso como 'uma contemplação por mês' erra o domínio.
— **A 2, a precedência do sorteio:** não é detalhe de procedimento. É o que impede que o consórcio vire um leilão puro em que quem tem dinheiro leva tudo. O sorteio é a cota de quem não tem liquidez.
— **A 3:** o mesmo fundo paga crédito a quem está em dia e devolve dinheiro a quem foi excluído. Duas finalidades, um caixa. Isso vai voltar no slide 25.
Agora refazemos o caminho dos conceitos, na mesma ordem: linguagem, contextos, agregado, comportamento, eventos e código."

**18 · A lei é o especialista** ⏱ 1:15 · 🔁 *o especialista é um texto*
"No livro do Evans, o especialista do domínio é uma pessoa: você senta com ele e vai refinando o modelo, o que ele chama de *knowledge crunching*. No consórcio, o especialista é um texto: a Lei 11.795 e a Resolução 285 do Banco Central.
Isso tem uma vantagem e um defeito. A vantagem: o texto é preciso, citável, e não muda de ideia na reunião seguinte. O defeito: o texto não responde pergunta. Quando ele é ambíguo, ninguém esclarece, e a ambiguidade vira uma decisão de modelagem que precisa ser registrada com o motivo.
Uma linha da tabela: 'recursos suficientes', art. 23, vira `Fundo.cobre(valor)`. Reparem que a lei ganhou um *predicado* com nome. Ninguém precisa reler o artigo para entender o `if`.
Todos os artigos foram conferidos no texto oficial, no Planalto e no site do Banco Central, e não em resumo."

**19 · `ATIVA`** ⏱ 1:45 · **Momento-âncora 1** · 🔁 *a linguagem acha bug*
Devagar:
"Este é o código do simulador do TCC, nosso, escrito antes de pensarmos em DDD. Primeira linha: os estados da cota. `ATIVA` vale zero e, pelo uso, quer dizer 'ainda não contemplada'. Segunda linha: a contagem de cotas ativas. Ela soma `ATIVA` *e* `CONTEMPLADA`.
Então a mesma palavra quer dizer duas coisas, a cinco linhas de distância. O programa não estava errado: os números saíam certos. Mas qualquer pessoa nova que lesse `ATIVA` ia entender errado uma das duas linhas.
Quem tem razão? A lei, art. 21: ativo *inclui* o contemplado. A contagem estava certa; o nome do estado, não. No Java, o estado vira `NaoContemplada`, e `ativa()` vira uma pergunta que duas situações respondem com sim.
E a história não acabou aí. Depois, o simulador ganhou um quinto estado, `INADIMPLENTE`, e a mesma pergunta voltou: o inadimplente conta como ativo? Para os dados do Banco Central, conta. Para o art. 21, o inadimplente não contemplado não é ativo. A mesma palavra, agora com dois donos: a lei e o regulador que publica os dados.
Moral: linguagem ubíqua não é documentação bonita; é uma ferramenta para achar problema. O código já discordava da lei, e ninguém tinha notado."

**20 · Três contextos?** ⏱ 1:15 · **Momento-âncora 2** · 🖱 pergunta, depois resposta · 🔁 *o caso negativo*
"Pergunta para vocês." *(ler o título e esperar um segundo)* "Assembleia, Fundo e Cobrança parecem três assuntos. Têm nomes diferentes, poderiam ser três times. Três contextos?"
🖱 "Não. E essa foi uma decisão revista: a primeira versão do nosso modelo tinha três.
Dois testes derrubaram a ideia. O primeiro é transacional: cada contemplação muda a cota e o fundo juntos, sob o art. 23. Se o fundo fosse outro contexto, a assembleia teria de perguntar o saldo, receber a resposta e contemplar, e nesse meio-tempo o saldo poderia ter mudado. Seria consistência eventual exatamente onde a lei exige consistência imediata. O segundo é linguístico: 'saldo', 'cota' e 'contemplação' querem dizer o mesmo nos três. Não há fronteira de língua; logo, não há contexto.
O que sobra são três *módulos* dentro de um contexto. A lição geral: o agregado decide a fronteira mínima do contexto. Você não pode cortar um contexto no meio de uma invariante."

**21 · O mapa do projeto** ⏱ 1:15 · 🔁 *quem se adapta a quem*
"Da esquerda para a direita, perguntando em cada seta: quem se adapta a quem?
**Partida → núcleo, cliente/fornecedor:** o jogo pede o que precisa, por exemplo uma porta para a decisão do jogador, e o núcleo oferece. Mas o núcleo não aprende a palavra 'ganhar'.
**Pesquisa → núcleo, conformista:** a pesquisa aceita o modelo do núcleo como ele é e só traduz eventos em estatísticas. Ela não tem poder de negociar e nem precisa.
**Pesquisa ↔ TCC em Python, linguagem publicada:** lembrem da NF-e. Java e Python não compartilham uma linha de código. Compartilham um JSON documentado, cujo primeiro campo é `"versao": "docking-1"`. Esse campo é o que faz dele uma linguagem publicada, e não um formato qualquer: quando o contrato mudar, muda a versão, e os dois lados sabem.
Para que serve essa ponte: rodar as duas implementações com os mesmos parâmetros e comparar as distribuições dos resultados. Uma segunda implementação, em outra linguagem, como verificação da primeira."
➜ **Passagem:** "Definimos a língua e as fronteiras. Agora o Antônio entra no agregado, onde a regra vira código."

---

### 5b. O caso: agregado, comportamento, eventos, código · Antônio · 7:30

**22 · Invariantes** ⏱ 1:45 · ❓ o que o agregado garante? · 🔁 *formal: I1 precisa de I2; I4 é sobre sequência*
Não ler as oito. Três, cada uma com um porquê:
"**I1, saldo nunca negativo:** é o art. 23. Mas sozinha ela é fácil de cumprir com trapaça: basta criar dinheiro. Por isso existe a **I2**, conservação: entradas menos saídas é igual ao saldo. I1 diz que não falta dinheiro; I2 diz que ninguém fabricou dinheiro. Uma sem a outra não vale nada, e é por isso que estão no mesmo agregado.
**I4, sorteio antes do lance:** reparem que ela é estranha. Quase toda invariante é sobre *estado*: um número maior que zero, uma lista sem duplicata. Esta é sobre *ordem*: nenhuma foto do objeto mostra se ela foi violada. Por isso não dá para garantir com validação; só dá garantindo que a sequência está escrita num lugar só.
E a resposta prometida no slide 12: sim, o agregado é grande. O Vernon recomenda agregado pequeno por causa de concorrência, isto é, dois usuários travando o mesmo objeto. Aqui a invariante olha o fundo de todos, então o tamanho mínimo é o grupo. E não há disputa: o jogo roda em memória, um jogador por partida. Numa administradora real, com milhares de grupos, cada grupo continua sendo um agregado, e grupos diferentes não se tocam.
O rodapé fecha: cada invariante tem um dono no código."

**23 · Uma assembleia** ⏱ 1:30 · 🖱 um passo por clique · 🔁 *a regra de parada*
Um clique por passo, uma frase por passo, e demorar no 2:
"1, arrecadação: cada cota ativa paga, e o fundo credita. 🖱
2, sorteio, e aqui está o detalhe contraintuitivo: o sorteio para na *primeira* falta de dinheiro. Se a cota sorteada custa mais do que há no fundo, os sorteios do mês acabam, mesmo que uma excluída mais barata, que pagou pouco, coubesse no saldo. Parece ineficiente, mas é o comportamento do simulador de referência, e o jogo tem de reproduzi-lo; senão, os dois modelos divergem e o docking acusa. 🖱
3, lance, com o que sobrou: o lance abate saldo devedor. É antecipação de parcela, não pagamento a mais. 🖱
4, exclusão. 🖱
5, registro: os eventos e o saldo voltam no resultado.
Como sabemos que está certo? Por testes de resposta conhecida: sem lance, a espera média até a contemplação tem de dar (T+1)/2, que é a média de uma posição uniforme numa fila de T. O teste não depende do gerador aleatório, então vale nas duas linguagens."

**24 · Ciclo de vida da cota** ⏱ 1:30 · ❓ o que cada situação permite?
"Partindo de `NaoContemplada`, há duas saídas. Contemplada, por sorteio ou lance, se o fundo cobre o crédito; e ela continua pagando, porque contemplação não é quitação. Ou excluída.
A seta mais interessante é a da exclusão: o excluído sai do lance, mas continua no sorteio, agora para receber de volta o que pagou. A mesma operação, sortear, tem custos diferentes conforme o estado: para quem está ativo, custa uma carta inteira; para o excluído, custa o que ele pagou. Esse 'quanto custo se for sorteado' é um método do estado, e o grupo não precisa saber a diferença. É polimorfismo fazendo o trabalho que seriam quatro `if`.
`Restituida` é estado final: nenhuma seta sai dela. No código, isso quer dizer que nenhum método dela muda nada."

**25 · `CotaContemplada`** ⏱ 1:30 · **Momento-âncora 3** · 🔁 *dois consumidores contam diferente*
"Este é o mesmo evento do slide 7, agora completo. Dois detalhes de POO antes da história.
Primeiro: o número da cota é `NumeroCota`, não `int`. Reparem que o campo seguinte, `assembleia`, é `int`. Se os dois fossem `int`, trocar a ordem dos argumentos compilaria e geraria um bug silencioso. Com tipos diferentes, o compilador recusa.
Segundo: o evento é um `record` imutável. Fato não se edita.
Agora o `finalidade`. Para a lei, sortear um excluído e devolver o dinheiro dele também é contemplação, art. 22. Os dados do Banco Central contam só contemplações de cotas ativas. Se o modelo seguisse o Banco Central, mentiria sobre a lei; se seguisse só a lei, a pesquisa não bateria com os dados. A solução foi um atributo: o domínio registra tudo como a lei manda, e a pesquisa filtra `CREDITO` para comparar com o Bacen. Cada consumidor lê o mesmo fato do seu jeito: o jogo para a tela, a pesquisa para as estatísticas, o log para auditoria. Ninguém precisou mudar o núcleo."

**26 · O agregado no código** ⏱ 1:45 · 🔁 *Template Method sem herança; a regra aparece duas vezes*
"À esquerda, o método público do agregado. Cinco linhas, cinco passos, numa ordem que está escrita aqui e em nenhum outro lugar. É um *Template Method* sem herança: o esqueleto é fixo, e os passos variáveis chegam como estratégias. Os passos são privados, então ninguém de fora consegue chamar `apurarLances()` antes de `sortear()`. A I4 está garantida pela visibilidade.
À direita, o `debitar`. Reparem que o art. 23 aparece duas vezes no desenho. No sorteio, aparece como *pergunta*: `cobre(custo)?`, e, se não cobre, o sorteio para; é a regra de negócio decidindo. No `debitar`, aparece como *guarda*: se alguém chegar aqui sem perguntar, a exceção `RecursosInsuficientes` estoura. É defesa em profundidade. A exceção tem nome do domínio, e não `IllegalStateException`, porque quem lê o stack trace deve ler a lei.
Outro detalhe: `saldo = saldo.menos(v)`. O `Valor` é imutável e devolve um novo valor; o `Fundo` é entidade e troca de referência. Entidade muda, valor não.
**E com todas as letras:** isto é o desenho que o código Java vai seguir, não código rodando. O que roda hoje é o simulador Python do TCC, que é a especificação de referência."

---

### 6. Ferramentas · Antônio · 1:00

**27 · Ferramentas** ⏱ 1:00
"Três cartões em uma frase: Event Storming é pôr os eventos do domínio numa parede, em post-its laranja, com quem entende do negócio; o mapa de contextos já vimos; e diagramas em Mermaid ficam versionados junto com o código.
O quarto é o que eu quero mostrar: o ArchUnit transforma a regra de dependência num teste. Se alguém importar Spring dentro do pacote de domínio, o build quebra. Arquitetura que só está num diagrama apodrece; arquitetura que está num teste se defende sozinha."

### 7. Vantagens, limites e pesquisa · Antônio · 1:30

**28 · Vantagens e limites** ⏱ 0:50
Um de cada lado, os dois do nosso projeto:
"Vantagem: mudar a regra é trocar uma política, e isso aconteceu de fato no TCC com M3 e M4. Limite: risco de cerimônia. Temos `Valor`, `Parcela`, `Credito` e `SaldoDevedor`, e os quatro embrulham um `double`. A pergunta honesta é se cada um carrega uma regra própria. `SaldoDevedor` carrega, porque fica entre zero e um. Um tipo que não carrega regra nenhuma é só burocracia."

**29 · O que diz a pesquisa** ⏱ 0:40
"Uma revisão sistemática de 36 estudos: os ganhos aparecem justamente nos conceitos que usamos, que são linguagem ubíqua, contexto delimitado e eventos. E a lacuna também é a nossa: há pouca avaliação empírica. Muito relato, pouca medição."
➜ **Passagem:** "O Pedro fecha com o que vem por aí e com o que vale levar daqui."

### 8. Tendências e síntese · Pedro · 1:30

**30 · Tendências** ⏱ 0:30
◆
"Os três cartões são uma pergunta só: onde pôr a fronteira física. A lição dos últimos anos é que o contexto delimitado é a fronteira certa, mas que a separação física pode esperar. Começar como monólito modular e separar quando doer. O nosso jogo é isso em pequena escala."

**31 · Três ideias** ⏱ 0:45 · 🖱 uma por clique
Ler cada título e dizer só o "foi assim que":
🖱 "A linguagem é o código: foi assim que achamos o `ATIVA`."
🖱 "O agregado é a fronteira da invariante: o art. 23 decidiu o tamanho do grupo."
🖱 "O contexto é a fronteira da língua: por isso o Fundo não virou contexto, e a Partida virou."
Fecho, voltando ao slide 2: "Começamos perguntando quem leva a carta. A resposta continua sendo da lei. O que o DDD fez foi dar a cada pedaço dessa resposta um lugar no código, com o mesmo nome que a lei usa."

**32 · Referências** ⏱ 0:05 — "Todas conferidas na fonte; a lei e a resolução no texto oficial."
**33 · Perguntas** ⏱ 0:10 — os dois à frente.

---

## 4. Perguntas prováveis (até 30 s cada, conclusão primeiro)

**Sobre DDD**
- **"DDD não é só OO bem feita?"** A parte tática se parece com boa OO. A estratégica não tem equivalente: decide fronteiras de modelo e de time. O slide 20 é uma decisão em que nenhuma classe mudou, só a fronteira.
- **"Agregado com centenas de cotas não é grande demais?"** Resposta no slide 22: o tamanho é o da invariante; a recomendação de agregado pequeno existe por concorrência, que aqui não há.
- **"Diferença entre DDD e hexagonal?"** DDD diz *o que* modelar e com que palavras; a hexagonal diz *onde* o modelo fica protegido. São complementares.
- **"Event sourcing, CQRS?"** Não. Os eventos notificam o jogo e a pesquisa; o estado é guardado direto. Event sourcing não resolveria nenhum problema que temos.
- **"Por que não microsserviços?"** Um núcleo, um time e um deploy. Separar traria consistência eventual onde a lei exige consistência imediata.
- **"E quando a lei é ambígua?"** Vira decisão registrada, com o motivo. Exemplo: o `finalidade` (slide 25).

**Sobre POO e Java**
- **"Por que `double` e não `BigDecimal`?"** Tudo está em fração do crédito, sem centavos, e o simulador de referência usa ponto flutuante. Com as mesmas operações na mesma ordem, a conservação fecha com a mesma tolerância nos dois lados. Reais aparecem só no adaptador web.
- **"Se `Valor` é record com `double`, o `equals` não quebra com arredondamento?"** Quebra, e de propósito: o `equals` do record compara exato. A tolerância fica nas operações de domínio que decidem, como `cobre`, e não na igualdade. Igualdade com tolerância deixaria de ser transitiva.
- **"State com classe ou com `enum`?"** Um `enum` com métodos resolveria hoje. A vantagem de interface selada (Java 17) com uma classe por estado é que um `switch` sobre ela é verificado como exaustivo (Java 21): se entrar um estado novo, como o `INADIMPLENTE` que já apareceu no Python, o compilador aponta todo lugar que precisa responder. *É uma opção de implementação, não algo pronto.*
- **"Por que Strategy por composição e não herança?"** Porque M1 troca só o sorteio e M2 só o lance. Com herança, cada combinação seria uma subclasse; com composição, as duas peças se combinam livremente, e foi assim que M3 e M4 entraram no TCC.
- **"Por que o domínio não usa JPA direto?"** Entidade JPA pede construtor vazio e campos mutáveis, o oposto de um objeto que se valida na construção. O mapeamento para o banco fica no adaptador, e o ArchUnit garante que o domínio não importa o framework.
- **"Exceção ou retorno de erro no `debitar`?"** A decisão de negócio é o `cobre`, que retorna `boolean`. A exceção só estoura se alguém pular a pergunta, ou seja, se houver bug. Exceção para bug, retorno para regra.

**Sobre o projeto**
- **"Como sabem que o Java faz o mesmo que o Python?"** Testes de resposta conhecida, como (T+1)/2 e a conservação, e o docking pelo JSON `docking-1`: mesmos parâmetros, muitas réplicas, comparação de distribuições. Não bit a bit, porque os geradores aleatórios são diferentes.
- **"O que são M1 e M2?"** Alternativas que o TCC compara. M1 pondera o sorteio pela espera; M2 faz todos os vencedores do lance pagarem o mesmo preço, o do primeiro lance recusado. As duas estão especificadas e implementadas no simulador Python.
- **"O código está pronto?"** O modelo está desenhado, e o simulador Python roda. O Java segue esse desenho para a entrega de POO de 01/12. *Conferir o estado real do Java antes do dia e dizer exatamente isso.*

---

## 5. Plano B de tempo (ajustado aos novos tempos)

- **Atrasado mais de 2 min no slide 10:** no 10, só conformista e linguagem publicada; no 13, só evento e módulo.
- **Atrasado no slide 16:** pular o 27 (uma frase) e, no 28, só o limite.
- **Atrasado no slide 22:** no 23, cliques sem fala nos passos 4 e 5.
- **Nunca cortar:** 19, 20, 22, 25, 26 e 31.
