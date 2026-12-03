---
title: "Relatório de boas práticas de programação e de orientação a objetos"
subtitle: "Consórcio: espera ou lance? — Laboratório de Programação Orientada a Objetos, Escola Politécnica da USP"
author: "Pedro Freitas Fassini e Antônio Freitas Fassini"
date: "Dezembro de 2026"
---

# 1 Introdução

Este relatório descreve as práticas de programação adotadas no projeto e indica, para cada uma, as classes e os trechos de código em que foi aplicada. A maior parte das decisões decorre da modelagem segundo o *Domain-Driven Design* (EVANS, 2003), que já impõe critérios de nomenclatura, de divisão de responsabilidades e de isolamento do modelo de domínio. Por essa razão, as práticas são apresentadas a partir das ideias do DDD que as motivaram, e os princípios SOLID aparecem como consequência. Ao final, registram-se os pontos em que o código se afasta dessas práticas e o motivo de cada afastamento.

Os caminhos citados são relativos a `src/main/java/br/usp/poli/consorcio/`.

# 2 Linguagem ubíqua e nomenclatura

Evans (2003) propõe que o código use a mesma linguagem empregada pelos especialistas do domínio, de modo que o modelo e a implementação não se distanciem. No projeto, essa linguagem vem da Lei 11.795/2008 e da Resolução BCB 285/2023. As classes centrais se chamam `Grupo`, `Cota` e `Fundo`; os métodos que alteram uma cota se chamam `contemplarPorSorteio`, `contemplarPorLance`, `deixarDePagar`, `excluir` e `restituirPorSorteio`; os eventos se chamam `CotaContemplada`, `CotaExcluida` e `AssembleiaRealizada`. O método `Grupo.realizarAssembleia` executa seis passos privados cujos nomes correspondem às etapas da assembleia descritas na norma:

```java
int ativas = arrecadar();
boolean sorteioNaoRealizado = sortear(a, rng);
saldoAntesDoLance = fundo.getSaldo();
Valor menorLance = apurarLances(a, politica);
sortearSobra(a, rng);
cobrarEExcluir(a, rng);
renderFundo();
```

Termos que não existem na norma e foram introduzidos pelo modelo do TCC, como a urgência e a liquidez de um consorciado, estão documentados como tais na classe `dominio/valor/Perfil`.

Além do vocabulário, o código segue convenções de forma. Métodos que alteram estado usam verbo no infinitivo (`debitar`, `trocarRegra`); métodos que respondem a uma pergunta começam por `pode`, `concorre`, `foi` ou `fez` (`podeDarLance`, `concorreAoSorteio`, `foiContemplada`, `fezTodasAsAssembleias`); fábricas estáticas usam `de`, `constituir` ou `comecar` (`Valor.de`, `Grupo.constituir`, `Partida.comecar`); eventos são nomeados como fatos no particípio. Todo o código está em português, por coerência com a linguagem do domínio.

# 3 Separação de responsabilidades, coesão e acoplamento

A separação de responsabilidades ocorre em dois níveis. No nível da arquitetura, o código está dividido em camadas segundo o padrão de portas e adaptadores (COCKBURN, 2005): o núcleo do domínio (`dominio`), dois contextos que o utilizam (`partida`, para o jogo, e `pesquisa`, para a comparação com o TCC), a aplicação (`aplicacao`), que coordena os casos de uso, e os adaptadores (`adaptador`), que tratam de HTTP, terminal, linha de comando, memória e geração de números aleatórios. As dependências apontam apenas para dentro, de modo que o núcleo não conhece a web, o JSON ou o terminal. Essa regra não depende de disciplina: o teste `arquitetura/DependenciasTest` lê as declarações `import` de cada pacote e falha se o domínio importar uma camada externa ou uma biblioteca, ou se a aplicação importar um adaptador.

No nível das classes, cada uma tem um único motivo para mudar, o que corresponde ao princípio da responsabilidade única. O `Fundo` guarda o saldo e garante as invariantes do dinheiro, mas não decide quem é contemplado. A `Cota` controla o próprio ciclo de vida, mas não sabe se há recursos no fundo. As regras de lance, como `assembleia/LancePrecoUniforme`, apenas calculam os vencedores e devolvem uma lista; quem altera o fundo e as cotas é o `Grupo`. A classe `partida/Professor` só redige as dicas de cada rodada, e `adaptador/web/VisaoDaPartida` só converte o modelo nos mapas que viram JSON. A coesão resultante é visível na organização dos pacotes: tudo o que trata de dinheiro e cotas está em `dominio/grupo`, tudo o que trata das regras de contemplação está em `dominio/assembleia`.

# 4 Agregado, invariantes e encapsulamento

O agregado é o padrão do DDD que define uma fronteira de consistência: um conjunto de objetos alterados em conjunto, sob as mesmas regras, por meio de uma única raiz (EVANS, 2003; VERNON, 2013). No projeto, o `Grupo` é a raiz e contém as cotas e o fundo. A contemplação altera os dois ao mesmo tempo, já que a cota passa a contemplada e o fundo paga o crédito, e por isso ambos ficam dentro da mesma fronteira.

Essa decisão se traduz em encapsulamento. Os métodos que alteram uma cota ou o fundo não são públicos, mas visíveis apenas no pacote `dominio/grupo`, de modo que somente o `Grupo` pode chamá-los:

```java
void debitar(Valor valor) {
    if (!cobre(valor)) {
        throw new RegraDeNegocioViolada("I1: o fundo não cobre " + valor + " (saldo " + saldo + ")");
    }
    saldo = saldo.menos(valor);
    saidas = saidas.mais(valor);
}
```

O método `Grupo.getCotas()` devolve uma cópia somente para leitura, e não há método que exponha o fundo. As invariantes listadas no modelo de domínio do seminário estão, cada uma, no objeto que pode garanti-la: o saldo não negativo (I1) e a conservação do dinheiro (I2) no `Fundo`; a ordem sorteio-lance (I4) na sequência de `Grupo.realizarAssembleia`; as restrições sobre quem concorre, quem dá lance e quem é contemplado (I5 a I8) nos estados da cota e nas verificações da `Cota` antes de cada transição.

# 5 Objetos de valor e imutabilidade

O DDD distingue entidades, que têm identidade e mudam ao longo do tempo, de objetos de valor, definidos apenas por seus atributos (EVANS, 2003). A `Cota` é uma entidade, identificada pelo `NumeroCota`. São objetos de valor `Valor`, `Lance`, `Perfil`, `NumeroCota`, `ResultadoAssembleia`, `OfertaApurada`, `Cenario`, `Imprevisto`, `ReguaDeLances` e `Placar`, além de todos os eventos. Essas classes têm campos `private final`, não oferecem métodos que alterem o estado e sobrescrevem `equals` e `hashCode` quando a igualdade é usada. Operações devolvem novos objetos: `Valor.mais` devolve outro `Valor`, e `Placar.comMedalhas` devolve um novo placar em vez de alterar o existente. Coleções e vetores recebidos ou devolvidos são copiados, como em `RiscoPorIdade`, que clona os vetores de cortes e taxas, e em `ResultadoAssembleia`, que guarda listas não modificáveis.

# 6 Princípios SOLID

Além da responsabilidade única, discutida na seção 3, os demais princípios aparecem da seguinte forma.

O princípio aberto-fechado se observa nas regras de contemplação. As alternativas M2, M3 e M4 foram incluídas como novas classes (`LancePrecoUniforme`, `SorteioPonderado`) e novas combinações em `CatalogoDeRegras`, sem modificação do `Grupo`. Da mesma forma, a versão de terminal do jogo foi escrita sem alteração dos casos de uso.

A substituição de Liskov é verificada por teste. `GrupoTest.conservacaoERestricoesEmTodasAsRegras` executa o mesmo grupo com as cinco regras e confere as mesmas invariantes em todas, o que só é possível porque qualquer implementação de `RegraSorteio` ou de `RegraLance` pode substituir outra. Nos estados da cota, a classe base responde negativamente a todas as perguntas e cada subclasse apenas acrescenta permissões, sem restringir o contrato da base.

A segregação de interfaces se manifesta nas portas de entrada, uma por caso de uso. O adaptador de terminal recebe apenas `IniciarPartida` e `JogarAssembleia`; o de linha de comando recebe apenas `SimularGrupo`. O serviço `ServicoPartida` implementa quatro dessas interfaces, mas cada cliente vê somente as que usa.

A inversão de dependência é a base da arquitetura de portas e adaptadores. O domínio define a interface `GeradorAleatorio`, implementada por `adaptador/aleatorio/GeradorSplittable` em produção e por `GeradorRoteirizado` nos testes. A aplicação define `RepositorioPartida` e `PublicadorEventos`, implementadas na camada de adaptadores. A escolha das implementações concretas é feita em um único ponto, o método `main` de `Aplicacao`.

# 7 Tratamento de erros nas bordas

O projeto distingue dois tipos de erro. A violação de uma invariante do domínio indica defeito no código chamador e lança `dominio/grupo/RegraDeNegocioViolada`, como ao tentar debitar do fundo um valor maior que o saldo ou contemplar duas vezes a mesma cota. Esse erro não é tratado: os testes o detectam. A jogada que as regras do jogo não permitem, como um lance maior que o caixa ou um embutido acima do teto, lança `partida/JogadaInvalida`, com mensagem redigida para o jogador. Esse erro é tratado nas bordas. O adaptador web o converte em resposta HTTP 400 com a mensagem; o adaptador de terminal exibe a mensagem e repete a pergunta:

```java
} catch (JogadaInvalida | IllegalArgumentException e) {
    responderJson(troca, 400, erro(e.getMessage()));
} catch (Exception e) {
    e.printStackTrace();
    responderJson(troca, 500, erro("Erro interno: " + e.getMessage()));
}
```

A validação ocorre na construção dos objetos, de modo que um objeto inválido não chega a existir. `ConfiguracaoGrupo` rejeita parâmetros fora da faixa válida, `Valor` rejeita números não finitos, `NumeroCota` rejeita números menores que um e `Cenario` rejeita um prazo de urgência posterior ao fim do grupo. Na entrada do formato de comparação com o TCC, `pesquisa/EsquemaDocking` rejeita parâmetros desconhecidos, como faz a implementação em Python.

# 8 Constantes, comentários e reprodutibilidade

Valores fixos têm nome e origem declarada. `Valor.EPS`, a tolerância numérica, é a mesma constante do simulador do TCC. Em `pesquisa/ParametrosDoTcc`, cada parâmetro calibrado é uma constante, e o comentário da classe indica o arquivo de resultados de onde foi copiado. Os comentários são usados para explicar a razão de uma decisão, em geral relacionando o código à norma, e não para repetir o que o código já diz:

```java
/** Excluída sorteada recebe o que pagou (Lei 11.795, art. 30). Invariante I8: uma vez só. */
void restituirPorSorteio(int assembleia) {
```

Toda aleatoriedade passa pela porta `GeradorAleatorio` e é inicializada com uma semente. A mesma semente produz o mesmo grupo, o que é verificado por `GrupoTest.mesmaSementeMesmoGrupo` e permite tanto testes determinísticos quanto a comparação entre regras com as mesmas sementes no modo regulador. As cartas de imprevisto usam um gerador separado, para que a presença das cartas não altere a sequência do grupo.

# 9 Afastamentos das boas práticas

Alguns pontos do código se afastam deliberadamente das práticas descritas. O roteamento de `adaptador/web/ServidorWeb` é uma sequência de condicionais, e não uma tabela de rotas ou um framework, porque são sete rotas e um framework acrescentaria configuração desproporcional ao problema. Os valores monetários usam `double` em vez de `BigDecimal`, porque o simulador de referência do TCC usa ponto flutuante e as mesmas operações nos dois lados produzem os mesmos resultados dentro da tolerância; valores em reais só existem na interface. O `Grupo` mantém em campos privados os contadores da assembleia em andamento, o que simplifica a passagem de dados entre os passos e é aceitável porque esses campos são reiniciados a cada assembleia e nunca são expostos. As classes `Professor`, `Distribuicoes` e `Momentos` têm apenas métodos estáticos, por serem cálculos sem estado. Por fim, as partidas são mantidas em memória e se perdem se o servidor reiniciar, limitação aceitável para um jogo de uma sessão.

# Referências

COCKBURN, Alistair. *Hexagonal architecture*. 2005. Disponível em: https://alistair.cockburn.us/hexagonal-architecture/. Acesso em: 2 dez. 2026.

EVANS, Eric. *Domain-Driven Design*: tackling complexity in the heart of software. Boston: Addison-Wesley, 2003.

VERNON, Vaughn. *Implementing Domain-Driven Design*. [*S. l.*]: Addison-Wesley, 2013.
