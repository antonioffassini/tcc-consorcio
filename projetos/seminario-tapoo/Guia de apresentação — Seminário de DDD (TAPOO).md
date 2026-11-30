# Guia de apresentação — Seminário de DDD (TAPOO)

Nov 17, 2026 · @Pedro Freitas Fassini

## A espinha do seminário

O seminário defende uma tese só: **em DDD, o modelo é o lugar onde as regras do negócio passam a valer, e o consórcio prova isso porque o especialista do domínio já está escrito em lei.** Tudo o que for dito serve a essa frase.

A apresentação tem quatro atos. Cada um responde a uma pergunta que a plateia faria se pudesse interromper.

1. **A pergunta (slides 1 a 3).** “Cem pessoas pagam uma parcela por mês; o dinheiro dá para uma carta de crédito. Quem leva?” O problema aparece antes da teoria, para que cada conceito depois tenha onde se apoiar. A mesma pergunta volta no fechamento.
2. **O vocabulário (slides 4 a 16).** Por que DDD existe, depois a visão estratégica (língua, subdomínios, contextos), depois a tática (entidade, objeto de valor, agregado), e por fim onde DDD encosta em POO e em arquitetura. Nenhum conceito vem com exemplo genérico: todos usam uma peça do consórcio.
3. **A prova (slides 17 a 26).** O caso refaz o caminho na mesma ordem: linguagem → contextos → agregado → comportamento → eventos → código. A plateia reconhece cada conceito pela segunda vez, agora com peso real. É aqui que o seminário se diferencia dos outros.
4. **O balanço (slides 27 a 33).** Ferramentas, limites, o que a pesquisa acadêmica diz, tendências e três ideias para levar.

**Três momentos-âncora** sustentam o caso e devem ser ditos com ênfase, porque são as descobertas que só este grupo tem:

- **A palavra `ATIVA`** (slide 19): o código do TCC usava uma palavra para duas coisas. É a linguagem ubíqua na prática.
- **O art. 23 da Lei 11.795** (slides 20 e 22): só se contempla com dinheiro no fundo. É isso que decide o tamanho do agregado e derruba a ideia de três contextos.
- **A `finalidade` do evento** (slide 25): a lei e o Banco Central contam contemplações de jeitos diferentes; o modelo respeita os dois.

**Regra da fala:** cada slide responde a uma pergunta. Diga a pergunta antes da resposta (“por que o fundo não é um contexto próprio?”) e feche com a ponte para o próximo slide. A plateia acompanha perguntas; listas ela esquece.

## Divisão e tempos

São 39 minutos de fala, com folga de 6 até o teto de 45; Pedro fala cerca de 20 minutos e Antônio cerca de 19. A divisão equilibrada responde ao critério “participação de todos os integrantes” do enunciado. Por isso o caso é dividido ao meio: Pedro cuida da parte estratégica, Antônio da parte tática.

| Bloco | Slides | Quem | Min | Relógio ao terminar |
| --- | --- | --- | --- | --- |
| Abertura: a pergunta | 1–3 | Pedro | 3 | 3:00 |
| 1. Definição e contexto | 4–6 | Pedro | 4 | 7:00 |
| 2. Conceitos estratégicos | 7–10 | Pedro | 6 | 13:00 |
| 3. Conceitos táticos | 11–13 | Antônio | 5 | 18:00 |
| 4. POO e arquitetura | 14–16 | Antônio | 4 | 22:00 |
| 5a. Caso: linguagem e contextos | 17–21 | Pedro | 5 | 27:00 |
| 5b. Caso: agregado, comportamento, eventos, código | 22–26 | Antônio | 5 | 32:00 |
| 6. Ferramentas | 27 | Antônio | 2 | 34:00 |
| 7. Vantagens, limites e pesquisa | 28–29 | Antônio | 3 | 37:00 |
| 8. Tendências e síntese | 30–33 | Pedro | 2 | 39:00 |

**Passagens de fala** (cada uma com uma frase pronta, para não haver silêncio na troca):

- **Slide 10 → 11, Pedro passa para Antônio:** “Isso é o desenho no atacado. O Antônio mostra agora as peças com que se constrói o modelo por dentro.”
- **Slide 16 → 17, Antônio passa para Pedro:** “Com as peças na mesa, vamos montar o modelo de verdade. O Pedro começa pelo lado estratégico do caso.”
- **Slide 21 → 22, Pedro passa para Antônio:** “Definimos a língua e as fronteiras. Agora o Antônio entra no agregado, onde as regras viram código.”
- **Slide 29 → 30, Antônio passa para Pedro:** “O Pedro fecha com o que vem por aí e com o que vale levar daqui.”

Quem não está falando fica ao lado da tela, não sentado, e passa os slides do colega. Isso mostra grupo, não duas apresentações coladas.

## Roteiro slide a slide

Cada entrada traz a pergunta que o slide responde, o essencial a dizer e a ponte para o próximo. Está escrito como fala, mas não é para decorar: é para saber o que dizer e onde parar. As mesmas falas estão nas notas do apresentador de cada slide.

### Abertura (Pedro, 3 min)

**1 · Capa.** Apresente o grupo e o tema em uma frase: “Vamos falar de modelagem com DDD usando um domínio real que estamos implementando, o consórcio.”

**2 · Cem cotas, uma carta por mês.** *Pergunta: quem leva?* Conte a situação: cem pessoas, cada uma paga 1% do crédito por mês; o fundo junta o equivalente a uma carta. A lei responde: primeiro sorteio, depois lance com o que sobrar. Diga que a conta é didática (sem taxa de administração). Ponte: “Parece simples. As regras que ficam escondidas aqui são o que vamos modelar.”

**3 · Roteiro.** Mostre os oito blocos em 20 segundos. Diga a promessa: “cada conceito vai aparecer aplicado a esse consórcio”.

### 1. Definição e contexto (Pedro, 4 min)

**4 · O problema que o DDD ataca.** *Pergunta: por que mais uma metodologia?* A complexidade que derruba sistemas de negócio é a regra mal entendida, não o framework. Leia a frase do slide e pare dois segundos.

**5 · De onde vem.** Percorra a linha do tempo da esquerda para a direita: Evans criou o vocabulário (2003); Vernon mostrou como implementar (2013); Evans resumiu os padrões de graça (2015); Khononov ligou tudo a microsserviços e eventos (2021). Ponte: “Mas DDD não serve para tudo.”

**6 · Quando vale a pena.** Leia só os títulos das duas colunas e um item de cada. Feche: “Nosso caso está inteiro na coluna da esquerda: lei própria, regras que interagem e uma pesquisa em cima.”

### 2. Conceitos estratégicos (Pedro, 6 min)

**7 · Linguagem ubíqua.** *Pergunta: o que é o conceito central?* Siga as três caixas: lei → conversa → código, a mesma palavra nos três. A regra prática no rodapé é a frase para a plateia anotar.

**8 · Subdomínios.** *Pergunta: onde gastar esforço?* Núcleo, suporte e genérico, sempre com o exemplo em laranja do consórcio.

**9 · Contexto delimitado.** *Pergunta: e quando a mesma palavra muda de sentido?* Leia a linha “ganhar” da tabela: no núcleo, não existe. Essa é a linha que a plateia lembra.

**10 · Mapa de contextos.** Os seis padrões em 60 segundos. Diga quais três aparecem no caso: cliente/fornecedor, conformista e linguagem publicada. Passa a fala para o Antônio.

### 3. Conceitos táticos (Antônio, 5 min)

**11 · Entidade e objeto de valor.** *Pergunta: o que tem identidade?* A cota 137 continua a 137; um lance de 12% é igual a qualquer outro de 12%. Aponte o `record` do Java 21 e o construtor compacto que valida uma vez.

**12 · Agregado e raiz.** *Pergunta: qual é a unidade de consistência?* As quatro regras à esquerda, o desenho à direita. Frase-chave: “O jogo nunca altera uma cota; pede ao grupo para fazer a assembleia.”

**13 · Os outros blocos.** Um por um, cada um com o exemplo do projeto em laranja, sem se alongar.

### 4. POO e arquitetura (Antônio, 4 min)

**14 · Anêmico ou rico.** *Pergunta: o que DDD muda em POO?* Compare os dois códigos. Frase-chave: “encapsulamento é proteger uma invariante, não esconder um campo atrás de um getter”.

**15 · Padrões com nomes do domínio.** Strategy para a regra de contemplação (M0, M1 e M2 são a regra vigente e as duas alternativas que o TCC avalia); State para a situação da cota. Feche com o rodapé: a ordem sorteio → lance fica fora do alcance das estratégias.

**16 · Isolar o domínio.** Uma frase sobre a família de arquiteturas e uma referência explícita ao grupo 3 (hexagonal). Não entre em portas e adaptadores. Passa a fala para o Pedro.

### 5a. O caso: linguagem e contextos (Pedro, 5 min)

**17 · O consórcio, em um desenho.** *Pergunta: o que exatamente estamos modelando?* Siga o fluxo do dinheiro da esquerda para a direita e aponte as três regras numeradas no desenho. Diga: “agora vamos refazer o caminho dos conceitos, nesta ordem”.

**18 · A lei é o especialista.** Leia duas linhas da tabela: contemplação (art. 22) e recursos suficientes (art. 23). Diga que os artigos foram conferidos no texto oficial.

**19 · `ATIVA`.** **Momento-âncora 1.** Aponte as duas linhas do Python e conte devagar: o estado `ATIVA` quer dizer “não contemplada”, mas a contagem de ativas soma as contempladas. A lei dá razão à contagem. Fecho: “o código já discordava da lei, e ninguém tinha notado”.

**20 · Três contextos?** **Momento-âncora 2.** Faça a pergunta do título para a plateia e espere um segundo; clique para a resposta. Diga que esta foi uma decisão revista no projeto: a primeira versão tinha três contextos.

**21 · O mapa do projeto.** Percorra da esquerda para a direita: jogo (cliente), núcleo, pesquisa (conformista), TCC em Python (linguagem publicada). Feche com o rodapé: o único acoplamento é um esquema JSON. Passa a fala para o Antônio.

### 5b. O caso: agregado, comportamento, eventos, código (Antônio, 5 min)

**22 · Invariantes.** *Pergunta: o que o agregado garante?* Não leia as oito. Leia I1 (art. 23), I2 (conservação) e I4 (sorteio antes do lance), e diga a frase do rodapé.

**23 · Uma assembleia.** Os cinco passos, um por clique se quiser ritmo. Destaque o 2: o sorteio para na primeira falta de dinheiro.

**24 · Ciclo de vida da cota.** Siga as setas a partir de `NaoContemplada`. Frase-chave: “o excluído sai do lance, mas continua no sorteio, agora para receber de volta o que pagou”.

**25 · `CotaContemplada`.** **Momento-âncora 3.** Para a lei, sortear um excluído também é contemplação; o Banco Central conta só as ativas. O atributo `finalidade` deixa o domínio fiel à lei e a pesquisa fiel ao Banco Central.

**26 · O agregado no código.** Aponte a ordem fixa dos passos e o `throw` do art. 23. **Diga com todas as letras** que é o esboço do desenho e que a implementação Java está em construção. Honestidade aqui vale nota; ser pego depois custa caro.

### 6 e 7. Ferramentas, limites e pesquisa (Antônio, 5 min)

**27 · Ferramentas.** Quatro cartões em 40 segundos; gaste o resto no teste do ArchUnit: “se alguém importar Spring no domínio, o build quebra”.

**28 · Vantagens e limites.** Um item de cada lado com exemplo. O melhor limite para citar: “o tamanho do agregado é difícil; grande demais vira gargalo, pequeno demais deixa invariante sem dono”.

**29 · O que diz a pesquisa.** Revisão sistemática de 36 estudos: os ganhos aparecem nos mesmos conceitos que usamos, e falta avaliação empírica. Passa a fala para o Pedro.

### 8. Tendências e fechamento (Pedro, 2 min)

**30 · Tendências.** Microsserviços, eventos, monólito modular. Frase final do slide: “o nosso jogo é um monólito modular em pequena escala”.

**31 · Três ideias para levar.** Um clique por ideia. Volte à pergunta do slide 2: “quem leva a carta é decidido por regras que agora têm um lugar no código”.

**32 · Referências.** Não leia. Diga: “todas conferidas na fonte; a lei e a resolução no texto oficial”.

**33 · Perguntas.** Os dois à frente. Quem foi perguntado responde; o outro completa se tiver algo a acrescentar.

## Perguntas prováveis

O critério “capacidade de discussão e argumentação” se ganha aqui. Responda em até 30 segundos, comece pela conclusão e, se não souber, diga que não sabe e o que faria para descobrir.

**“DDD não é só orientação a objetos bem feita?”** A parte tática se parece com boa OO. A parte estratégica (linguagem, contextos, mapa de contextos) não tem equivalente em OO: é sobre fronteiras de modelo e de equipe. O slide 20 é uma decisão puramente estratégica.

**“Um agregado com centenas de cotas não é grande demais?”** A recomendação usual é agregado pequeno, por causa de concorrência. Aqui as invariantes envolvem o grupo inteiro (o art. 23 olha o fundo de todos), e o jogo roda em memória, com um jogador por partida. Não há disputa de escrita. Num sistema de administradora real, com milhares de grupos, o agregado continuaria sendo um grupo, e não o sistema todo.

**“Por que `double` e não `BigDecimal`?”** Tudo está em fração do crédito, sem centavos, e o simulador de referência do TCC usa ponto flutuante. Com as mesmas operações na mesma ordem, os dois lados fecham a conservação com a mesma tolerância. Quando o jogo mostrar reais, a conversão fica no adaptador web.

**“Qual a diferença entre DDD e arquitetura hexagonal?”** DDD diz *o que* modelar e com que palavras; a hexagonal diz *onde* o modelo fica protegido de framework e banco. São complementares. Usamos as duas, mas o tema do seminário é o primeiro.

**“Vocês usam event sourcing ou CQRS?”** Não. Os eventos aqui notificam o jogo e a pesquisa; o estado do grupo é guardado diretamente. Event sourcing seria uma extensão possível, mas não tem motivo neste problema.

**“Como sabem que o Java faz o mesmo que o Python?”** De dois jeitos. Testes de resposta conhecida (por exemplo, sem lance, a espera média até a contemplação é (T+1)/2). E o docking: as duas implementações rodam com os mesmos parâmetros e o TCC compara as distribuições dos resultados. A comparação é em distribuição, não bit a bit, porque os geradores aleatórios são diferentes.

**“O que são M1 e M2?”** Alternativas à regra vigente que o TCC compara: M1 pondera o sorteio, M2 cobra um preço único de todos os vencedores do lance. **Seja honesto:** as duas ainda estão sendo especificadas no TCC, e o desenho por Strategy existe justamente para trocá-las sem mexer no agregado.

**“E quando a lei é ambígua?”** Vira decisão de modelagem registrada, com o motivo. Exemplo real: a lei chama de contemplação também o sorteio do excluído, e o Banco Central não conta assim. A saída foi o atributo `finalidade` (slide 25).

**“O código está pronto?”** Não. O modelo está desenhado, e o simulador Python de referência roda no TCC; a implementação Java está em construção para a entrega de POO. O slide 26 diz isso. Nunca diga o contrário.

**“Por que não microsserviços?”** Um contexto de núcleo, uma equipe, um deploy. Separar em serviços traria consistência eventual exatamente onde a lei exige consistência imediata (art. 23).

## Ensaio, checklist do dia e plano B

O enunciado exige pelo menos um ensaio com cronômetro e a revisão cruzada dos slides; façam os dois antes do dia e guardem o tempo de cada ensaio.

**Ensaio**

- [ ] Revisão cruzada: Pedro revisa os slides 11–16 e 22–29; Antônio revisa 1–10, 17–21 e 30–33. Cada um anota uma crítica por bloco.
- [ ] Ensaio 1, corrido, com cronômetro, comparando com a coluna “Relógio ao terminar” da tabela de tempos.
- [ ] Ensaio 2 só das passagens de fala e dos três momentos-âncora (slides 19, 20 e 25).
- [ ] Um responde às perguntas prováveis do outro, em voz alta, em até 30 segundos cada.
- [ ] Mandar o deck ao grupo 3 (Arquitetura Hexagonal) e conferir se o vocabulário bate (“portas”, “adaptadores”, “domínio”).

**No dia**

- [ ] Abrir no modo Apresentar e testar os cliques dos slides 20, 23 e 31, que revelam por etapas.
- [ ] Levar o PDF exportado num pendrive e no e-mail, caso a internet da sala falhe.
- [ ] Relógio visível para quem fala. Marcos: 13 min no slide 10, 22 min no slide 16, 32 min no slide 26.

**Plano B de tempo**

- **Atrasado mais de 3 minutos no slide 16:** pular o slide 13 (outros blocos) e o 27 (ferramentas), citando-os em uma frase.
- **Atrasado no slide 26:** no 22, ler só a I1; no 28, só um item de cada coluna.
- **Adiantado:** no 24, contar a transição do encerramento do grupo; no 29, ler a lacuna empírica com calma.
- **Nunca corte** os slides 19, 20, 25, 26 e 31. São o que diferencia o seminário.

## Revisão do encadeamento: o que mudou nos slides

A versão anterior tinha 31 slides e cobria todo o conteúdo, mas tinha três falhas de narrativa. A versão atual, com 33 slides, corrige as três e acrescenta acabamento.

| Problema encontrado | Correção | Slides |
| --- | --- | --- |
| Abria pela teoria; o consórcio só aparecia no slide 16, e a plateia passava 15 minutos sem saber para que servia cada conceito | Novo gancho: “100 cotas, uma carta por mês: quem leva?”. O problema vem antes da teoria e volta no fechamento | 2 (novo), 31 |
| O caso abria com um parágrafo para ler | O fluxo do dinheiro virou desenho (parcelas → fundo → sorteio → lance → crédito), com as três regras numeradas logo abaixo | 17 |
| O caso não seguia a ordem dos conceitos: o ciclo de vida da cota vinha antes da assembleia que o provoca | Ordem nova, a mesma dos blocos 2 e 3: linguagem → contextos → invariantes → assembleia → estados → eventos → código | 18–26 |
| Não havia fechamento: das tendências ia direto para as referências | Novo slide “Três ideias para levar”, uma por clique, cada uma ligada a um momento-âncora | 31 (novo) |
| Tendências terminava solto | Frase final que amarra ao projeto: “o nosso jogo é um monólito modular em pequena escala” | 30 |
| Divisão de fala desequilibrada (Pedro com cerca de 23 minutos) | Bloco 7 passou para o Antônio; roteiro e notas atualizados | 3, 28–29 |

**Acabamento acrescentado**

- **Motivo visual:** a grade de cem cotas abre a apresentação (capa e slide 2) e dá corpo à pergunta inicial.
- **Barra de progresso** no rodapé, com os oito blocos e o atual destacado: a plateia sabe onde está sem um slide divisório.
- **Linha do tempo de verdade** no slide 5, em vez de quatro cartões soltos.
- **Revelação por clique** nos slides 20 (pergunta, depois resposta), 23 (um passo da assembleia por clique) e 31 (uma ideia por clique). O ritmo fica com quem fala.
- **Entradas animadas e escalonadas** nos cartões e diagramas, curtas (menos de um segundo) para não atrasar a fala.
- **Código alinhado:** os comentários dos trechos Java agora ficam em coluna, como num editor.
- **Notas do apresentador reescritas** a partir deste guia, com quem fala, tempo, pergunta do slide, cliques e frase de passagem.

**O que não mudou, de propósito:** o conteúdo de DDD e as referências. A sequência estratégico → tático → POO e arquitetura → caso segue a ordem do Evans e cobre os nove itens do enunciado.

**Ainda depende de vocês:** o slide 20 apresenta como decidida a troca de três contextos por um contexto com três módulos. Se não concordarem, é o slide a mudar antes de apresentar.
