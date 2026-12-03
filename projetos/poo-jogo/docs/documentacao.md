---
title: "Consórcio: espera ou lance?"
subtitle: "Documentação do projeto — Laboratório de Programação Orientada a Objetos, Escola Politécnica da USP"
author: "Pedro Freitas Fassini e Antônio Freitas Fassini"
date: "Dezembro de 2026"
---

# 1 Introdução

Este documento apresenta o jogo educacional *Consórcio: espera ou lance?*, desenvolvido para a disciplina de Laboratório de Programação Orientada a Objetos. O jogo trata do mecanismo de contemplação do Sistema de Consórcios brasileiro, isto é, da regra que decide, a cada mês, quais participantes de um grupo recebem a carta de crédito. O jogador assume o papel de uma pessoa que deseja comprar um imóvel, ingressa em um grupo de 240 consorciados simulados e decide, assembleia a assembleia, se aguarda o sorteio ou se oferece um lance para antecipar a contemplação.

Das duas frentes previstas no enunciado, optou-se pelo jogo educacional. A aplicação é executada em um servidor web, com o código de negócio em Java e a interface em HTML, CSS e JavaScript, e pode também ser jogada no terminal. O grupo é formado por dois integrantes, situação autorizada pelo professor como exceção ao número mínimo de quatro.

O endereço da aplicação em execução é https://mac0413-simulador-de-consorcio.onrender.com/. O código-fonte está no diretório `projetos/poo-jogo/` do repositório do grupo, e os demais itens da entrega (diagramas UML e os quatro relatórios analíticos) estão em `docs/`.

# 2 O problema socioeconômico

O consórcio é uma modalidade de compra parcelada coletiva regulada pela Lei 11.795/2008 e pela Resolução BCB 285/2023. Os participantes de um grupo pagam parcelas mensais a um fundo comum e, em cada assembleia, os recursos arrecadados são usados para conceder cartas de crédito, atribuídas por sorteio e por lance. Como não há cobrança de juros, a modalidade é procurada por famílias que não teriam acesso a financiamento em condições semelhantes. Segundo dados da Associação Brasileira de Administradoras de Consórcios divulgados pela imprensa, o sistema reunia cerca de 13 milhões de participantes ativos em maio de 2026, dos quais aproximadamente 2,9 milhões no segmento de imóveis em fevereiro do mesmo ano.

O problema tratado pelo jogo é de educação financeira. O participante de um consórcio raramente compreende a regra que define quando receberá o bem, e alguns equívocos recorrentes têm custo concreto. É comum supor que o lance representa um pagamento adicional, quando ele corresponde à antecipação de parcelas e reduz o saldo devedor (BANCO CENTRAL DO BRASIL, 2023, art. 12). Também se ignora que o lance embutido é descontado da própria carta, de modo que o contemplado recebe um crédito menor (art. 13), e que o participante excluído por inadimplência perde o direito ao bem e recebe apenas o valor pago, quando sorteado ou no encerramento do grupo (BRASIL, 2008, art. 30). Por fim, a disponibilidade de recursos próprios altera significativamente o tempo de espera, o que torna o mecanismo desigual entre participantes com reservas diferentes.

O público-alvo é composto por pessoas que avaliam ingressar em um consórcio, por estudantes em atividades de educação financeira e por educadores interessados em discutir regras de alocação. Para estes últimos, o jogo oferece um modo regulador que compara a regra vigente com quatro alternativas.

O comportamento dos 239 participantes simulados não foi definido arbitrariamente. Ele provém do modelo calibrado com dados públicos do Banco Central no Trabalho de Conclusão de Curso dos autores, que avalia computacionalmente o mecanismo de contemplação sob orientação do Prof. Dr. Paulo Sergio Cugnasca. O jogo e o TCC compartilham o domínio de conhecimento, mas não o código: o TCC é escrito em Python, e a única ligação entre os dois é um formato de arquivo JSON, usado para conferir que ambos produzem os mesmos resultados estatísticos.

# 3 Mecânica do jogo

Cada partida começa com a escolha de um personagem e de uma regra de contemplação. Os três personagens diferem nas duas características que mais influenciam o resultado do mecanismo, a reserva financeira e a urgência. Ana tem pouco dinheiro guardado e precisa do imóvel em três anos; Bruno dispõe de uma reserva elevada e precisa do imóvel em um ano; Carla ocupa uma posição intermediária. A cada assembleia, o jogador escolhe o valor do lance livre, pago com o próprio caixa, e do lance embutido, limitado a 30% da carta, ou opta por aguardar o sorteio.

A tela da assembleia mostra as duas etapas na ordem em que a norma as estabelece. Primeiro ocorre o sorteio; em seguida, são exibidos os cinco maiores lances, a posição do lance do jogador e o ponto de corte até o qual o fundo conseguiu pagar. Essa visualização permite ao jogador entender por quanto perdeu e por que um fundo com mais de uma carta disponível nem sempre contempla mais de um lance, já que cada contemplação custa ao fundo uma carta menos o lance oferecido.

Enquanto não é contemplado, o jogador paga aluguel e recebe mensalmente a sobra de sua renda, que se acumula no caixa. Com probabilidade de 18% em cada assembleia, é sorteada uma carta de imprevisto. Algumas reduzem o caixa (o conserto do carro, uma despesa médica), outras o aumentam (o décimo terceiro salário) e outras apresentam situações comuns entre consorciados, como a promessa de contemplação garantida, sem efeito financeiro mas acompanhadas de uma orientação. O efeito das cartas é medido em meses de sobra do personagem, de modo que o impacto relativo é semelhante para todos.

Ao digitar o lance, o jogador vê uma estimativa da chance de vencer, calculada a partir dos menores lances vencedores das seis últimas assembleias com contemplação por lance. Após cada rodada, o jogo apresenta até três observações que relacionam o ocorrido à regra correspondente. A partida termina quando o jogador é contemplado, e a pontuação final combina a rapidez da contemplação, o cumprimento do prazo de urgência, o caixa preservado e o uso de lance embutido:

$$\text{pontos} = 1000 - 8\,a + 400\,\mathbb{1}[a \le u] + 1000\,\frac{c}{C} - 1000\,e,$$

em que $a$ é a assembleia da contemplação, $u$ o prazo de urgência, $c$ o caixa final, $C$ o valor da carta e $e$ a fração de lance embutido usada. Medalhas reconhecem escolhas específicas, como ter sido contemplado sem embutido ou ter vencido com margem inferior a um ponto percentual sobre o maior lance perdedor.

O modo regulador simula o grupo do personagem escolhido sob as cinco regras de contemplação estudadas no TCC, com as mesmas sementes aleatórias, e compara o tempo médio de espera dos participantes mais e menos urgentes e com mais e menos reserva.

# 4 Modelagem com Domain-Driven Design

O projeto foi modelado segundo o *Domain-Driven Design* (DDD), abordagem proposta por Evans (2003) na qual o software se organiza em torno de um modelo do domínio de negócio, expresso em uma linguagem compartilhada entre especialistas e desenvolvedores. A escolha se justifica pela natureza do problema. A regra de contemplação é definida por lei e por norma do Banco Central, com vocabulário próprio (grupo, cota, fundo comum, assembleia, contemplação, exclusão), e o valor do jogo depende de essa regra estar correta. O modelo de domínio foi elaborado antes do código e apresentado no seminário de Tópicos Avançados de POO, e o código o segue.

Três ideias do DDD orientam a estrutura do projeto. A primeira é a **linguagem ubíqua**: os nomes das classes e dos métodos são os termos da norma, de modo que `Grupo.realizarAssembleia`, `Cota.contemplarPorLance` e o evento `CotaExcluida` podem ser lidos por quem conhece o consórcio. A segunda é o **agregado**: o `Grupo` é a raiz de um agregado que contém as cotas e o fundo, e toda alteração em ambos passa por ele, o que garante as regras que dependem dos dois ao mesmo tempo, como a de que só se contempla havendo recursos (BRASIL, 2008, art. 23). A terceira são os **contextos delimitados**: o mesmo núcleo é usado por dois contextos com linguagens distintas, o do jogo (`partida`), que fala de caixa, aluguel e pontuação, e o da pesquisa (`pesquisa`), que fala de réplicas, séries e momentos estatísticos (EVANS, 2003; VERNON, 2013).

A organização em camadas segue a arquitetura de portas e adaptadores proposta por Cockburn (2005), na qual o núcleo da aplicação não depende de tecnologia de entrada ou de saída. As dependências apontam sempre para dentro:

```
adaptador (web, terminal, linha de comando, memória, log, gerador aleatório)
   → aplicacao (casos de uso e portas)
      → partida (contexto do jogo)     pesquisa (contexto do TCC)
         → dominio (núcleo: Grupo, Cota, Fundo, regras de contemplação, eventos)
```

O núcleo (`dominio`) é escrito em Java sem bibliotecas externas. A camada de aplicação define os casos de uso como interfaces (`IniciarPartida`, `JogarAssembleia`, `TrocarRegra`, `CompararRegras`, `SimularGrupo`) e as dependências externas como portas (`RepositorioPartida`, `PublicadorEventos`, `GeradorAleatorio`). Os adaptadores implementam essas portas para a web, para o terminal e para a linha de comando usada na comparação com o TCC. Os diagramas de classes e de casos de uso estão em `docs/uml/` e no arquivo `docs/pdf/02-diagramas-uml.pdf`.

# 5 Execução

A execução local requer Java 21 e Maven 3.9. A partir do diretório `projetos/poo-jogo`, o comando `mvn test` executa os testes e gera o relatório de cobertura em `target/site/jacoco/index.html`; `mvn package` gera o arquivo `target/consorcio-jogo.jar`, que é iniciado com `java -jar target/consorcio-jogo.jar` e fica disponível em `http://localhost:8080`. O argumento `terminal` inicia a versão de terminal, e o argumento `docking`, seguido dos arquivos de entrada e de saída, executa a simulação no formato usado pelo TCC.

A versão publicada é construída pelo serviço Render a partir do `Dockerfile` do projeto. O processo de construção compila o código e executa todos os testes antes de publicar, de modo que uma versão com teste falho não chega ao servidor. O procedimento está descrito em `docs/deploy.md`. No plano gratuito do serviço, a aplicação é suspensa após quinze minutos sem acesso, e o primeiro acesso seguinte leva cerca de um minuto.

# 6 Escopo

O jogo reproduz o mecanismo de contemplação como a norma o define: arrecadação, sorteio, inclusive o de cotas excluídas para restituição, lance livre e embutido, sorteio da sobra, inadimplência com exclusão após três vencimentos, recolocação de vagas e restituição no encerramento do grupo. Estão implementadas cinco regras de contemplação, a vigente e as quatro alternativas avaliadas no TCC.

Ficaram fora do escopo, por decisão deliberada, a taxa de administração, o fundo de reserva, o seguro, a correção do valor do bem, a exclusão de participantes já contemplados, contas de usuário e a persistência em banco de dados. As partidas são mantidas na memória do servidor, o que é suficiente para um jogo de uma sessão; a troca por um banco de dados exigiria apenas um novo adaptador da porta `RepositorioPartida`. Os valores em reais, as cartas de imprevisto e a fórmula de pontuação são escolhas do jogo e não resultados do TCC.

# Referências

BANCO CENTRAL DO BRASIL. Resolução BCB nº 285, de 2023. Dispõe sobre a constituição e o funcionamento de grupos de consórcio. Brasília, DF: BCB, 2023.

BRASIL. Lei nº 11.795, de 8 de outubro de 2008. Dispõe sobre o Sistema de Consórcio. *Diário Oficial da União*, Brasília, DF, 9 out. 2008.

COCKBURN, Alistair. *Hexagonal architecture*. 2005. Disponível em: https://alistair.cockburn.us/hexagonal-architecture/. Acesso em: 2 dez. 2026.

EVANS, Eric. *Domain-Driven Design*: tackling complexity in the heart of software. Boston: Addison-Wesley, 2003.

PARTICIPANTES ativos de consórcios automotivos se aproximam de 10 milhões. *Autodata*, 26 jun. 2026. Disponível em: https://www.autodata.com.br/noticias/2026/06/26/participantes-ativos-de-consorcios-automotivos-se-aproximam-de-10-milhoes/107205/. Acesso em: 1 dez. 2026.

PARTICIPANTES ativos do consórcio crescem 12,6% no bimestre. *Estado de Minas*, mar. 2026. Disponível em: https://www.em.com.br/mundo-corporativo/2026/03/amp/7384076-participantes-ativos-do-consorcio-crescem-126-no-bimestre.html. Acesso em: 1 dez. 2026.

VERNON, Vaughn. *Implementing Domain-Driven Design*. [*S. l.*]: Addison-Wesley, 2013.
