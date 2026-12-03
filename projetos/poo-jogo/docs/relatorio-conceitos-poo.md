---
title: "Relatório de conceitos de programação orientada a objetos"
subtitle: "Consórcio: espera ou lance? — Laboratório de Programação Orientada a Objetos, Escola Politécnica da USP"
author: "Pedro Freitas Fassini e Antônio Freitas Fassini"
date: "Dezembro de 2026"
---

# 1 Introdução

Este relatório explica onde e por que os conceitos de encapsulamento, herança, polimorfismo e abstração foram empregados no projeto e, quando é o caso, onde deliberadamente não foram aplicados. Os exemplos foram extraídos do código, e os caminhos são relativos a `src/main/java/br/usp/poli/consorcio/`.

O projeto foi modelado segundo o *Domain-Driven Design* (EVANS, 2003), e essa escolha condiciona o uso dos quatro conceitos. No DDD, o modelo de domínio é o centro do software, e os recursos da orientação a objetos são os meios pelos quais o modelo expressa as regras do negócio. Assim, o encapsulamento é usado para proteger as invariantes do agregado; a herança aparece onde o domínio tem uma classificação natural; o polimorfismo permite que o domínio admita regras alternativas; e a abstração define o que o modelo representa e o que deixa de fora. As seções seguintes tratam de cada conceito nessa perspectiva.

# 2 Encapsulamento

O encapsulamento consiste em manter o estado de um objeto sob seu próprio controle, de modo que outros objetos solicitem operações em vez de alterar dados diretamente. No projeto, ele foi aplicado em dois níveis: o da classe e o do agregado.

No nível da classe, o exemplo central é o `Fundo`, que representa o fundo comum do grupo. O saldo é privado e só se altera pelos métodos `creditar` e `debitar`, que também atualizam os totais de entradas e de saídas. Com isso, duas invariantes do modelo de domínio são garantidas por construção: o saldo nunca é negativo, pois `debitar` recusa um valor maior que o saldo, e as entradas menos as saídas sempre igualam o saldo, pois não há outra forma de alterá-lo. A primeira corresponde à regra da Lei 11.795/2008, art. 23, que só permite contemplar havendo recursos.

```java
void debitar(Valor valor) {
    if (!cobre(valor)) {
        throw new RegraDeNegocioViolada("I1: o fundo não cobre " + valor + " (saldo " + saldo + ")");
    }
    saldo = saldo.menos(valor);
    saidas = saidas.mais(valor);
}
```

A `Cota` aplica o mesmo princípio: antes de cada transição, verifica se a situação atual a permite.

```java
void contemplarPorLance(int assembleia, Lance usado) {
    exigir(situacao.podeDarLance(), "só cota não contemplada dá lance (I6, I7)");
    exigir(usado.total() <= devedor.emFracao() + Valor.EPS, "lance acima do saldo devedor (I6)");
    ...
```

No nível do agregado, o encapsulamento é o que dá sentido ao conceito de agregado do DDD, um conjunto de objetos alterados em conjunto por meio de uma única raiz (EVANS, 2003; VERNON, 2013). Os métodos que alteram a `Cota` e o `Fundo` têm visibilidade de pacote, e não pública. Somente o `Grupo`, que está no mesmo pacote, pode chamá-los. Com isso, nenhum código externo consegue contemplar uma cota sem que haja sorteio ou lance, nem retirar dinheiro do fundo sem uma contemplação. O `Grupo` também não expõe o fundo e devolve as cotas em uma cópia somente para leitura. As classes que recebem vetores, como `RiscoPorIdade`, os copiam na entrada e na saída, para que quem os forneceu não os altere depois.

O projeto não tem métodos de alteração públicos (*setters*). Um `setSaldo` ou um `setSituacao` permitiria violar as regras do domínio, e os métodos de leitura existem apenas onde a leitura é necessária, para a interface, os testes e a pesquisa.

# 3 Herança

A herança foi usada em um único ponto do domínio, onde há uma classificação natural com comportamento padrão comum: as situações da cota. A classe abstrata `dominio/grupo/SituacaoCota` tem cinco subclasses, `NaoContemplada`, `Inadimplente`, `Contemplada`, `Excluida` e `Restituida`, correspondentes às situações que a norma prevê para uma cota. A classe base responde negativamente a todas as perguntas sobre o que a cota pode fazer, e cada subclasse redefine apenas o que permite. A regra de que, por padrão, nada é permitido fica escrita uma única vez.

```java
public abstract class SituacaoCota {
    public abstract String nome();
    public boolean pagaParcela() { return false; }
    public boolean podeDarLance() { return false; }
    ...
    public final boolean concorreAoSorteio() {
        return concorreComoAtiva() || concorreComoExcluida();
    }
}

public class Contemplada extends SituacaoCota {
    public String nome() { return "Contemplada"; }
    public boolean pagaParcela() { return true; }
    public boolean ocupaVaga() { return true; }
}
```

O método `concorreAoSorteio` é declarado `final` porque traduz uma regra que nenhum estado pode alterar: só concorre ao sorteio a cota não contemplada ou a excluída. A herança também foi usada nas exceções `RegraDeNegocioViolada` e `JogadaInvalida`, que estendem `RuntimeException` para serem capturadas pelo tipo nas bordas do sistema.

Em vários outros pontos, a herança foi considerada e descartada em favor da composição. As regras de contemplação poderiam ser subclasses de `Grupo`, cada uma redefinindo o sorteio ou o lance. Essa opção foi descartada porque a regra M4 combina o sorteio de M1 com o lance de M3, o que exigiria herança múltipla, e porque uma subclasse poderia alterar a ordem da assembleia, que é definida pela norma. Em vez disso, `RegraContemplacao` é composta por uma `RegraSorteio` e uma `RegraLance`. Do mesmo modo, a `Partida` não estende o `Grupo`, embora uma partida seja, em certo sentido, um grupo com um jogador: ela contém um grupo, porque pertence a outro contexto delimitado, com outra linguagem (caixa, aluguel, pontuação), e herdar exporia a partida aos detalhes internos do agregado. Os eventos de domínio implementam a interface `EventoDominio` em vez de estender uma classe base, porque compartilham apenas o contrato, e não implementação. Os objetos de valor são classes `final`, para impedir que alguém crie uma subclasse mutável de um objeto que deve ser imutável. Em resumo, a herança foi reservada para a relação "é um tipo de" com comportamento padrão comum, e a composição foi usada nos demais casos.

# 4 Polimorfismo

O polimorfismo permite que uma mesma chamada produza comportamentos diferentes conforme o objeto que a recebe. No projeto, ele é o mecanismo pelo qual o domínio admite variações sem condicionais.

O caso principal são as regras de contemplação. O `Grupo` escreve uma única vez as chamadas de sorteio e de apuração de lances, e o comportamento depende da regra configurada:

```java
sorteada = regra.getRegraSorteio().sortear(elegiveis, a, rng);
List<Vencedor> vencedores = regra.getRegraLance().apurar(fundo.getSaldo(), ofertas);
```

A primeira chamada pode executar um sorteio uniforme ou ponderado pelo tempo de espera; a segunda, um leilão em que cada vencedor paga o próprio lance ou um leilão de preço uniforme. É isso que permite ao modo regulador trocar a regra no meio de uma partida, pelo método `Grupo.trocarRegra`, sem nenhuma condicional.

Nos estados da cota, o polimorfismo por subtipo responde quanto custa ao fundo sortear uma cota. Para a cota não contemplada, o custo é uma carta inteira; para a excluída, o valor que ela pagou (BRASIL, 2008, art. 30). O `Grupo` não precisa saber qual é a situação:

```java
Valor custo = sorteada.getSituacao().custoDeContemplacao(sorteada);
```

O mesmo recurso permite que o jogo use o simulador do TCC sem modificá-lo. O `Grupo` pede a cada cota a sua oferta por meio de `politica.ofertar(cota, assembleia, prazo)`. Na simulação, a política é a `PoliticaParametrica` calibrada; no jogo, é uma `DecisaoJogador`, que responde com o lance escolhido na tela para a cota do jogador e repassa as demais à política calibrada. Nas portas de saída, `PublicadorEventos.publicar` registra os eventos no log do servidor, não faz nada no terminal e acumula os eventos em uma lista nos testes; `GeradorAleatorio` é um gerador real em produção e um gerador roteirizado nos testes.

Há também polimorfismo por sobrescrita e por sobrecarga. Os objetos de valor sobrescrevem `equals` e `hashCode`, de modo que dois lances com os mesmos valores são iguais mesmo sendo objetos diferentes; na entidade `Cota`, `equals` compara apenas o número, que é a sua identidade. O método `Grupo.constituir` tem duas versões, uma que recebe a política de exclusão, usada pelo jogo para proteger a cota do jogador, e outra que a obtém da configuração, usada na simulação.

As enumerações do projeto (`Canal`, `Finalidade`, `EstadoPartida`, `TipoDeImprevisto`, `ChanceDeVencer`, `Medalha`) não têm comportamento diferente por constante, porque nenhuma decisão depende delas além de comparações simples ou da leitura de um rótulo.

# 5 Abstração

A abstração consiste em representar o essencial de um conceito e omitir o que não é relevante para o problema. No DDD, a primeira abstração é a escolha do que o modelo de domínio representa (EVANS, 2003). O consórcio real envolve taxa de administração, fundo de reserva, seguro e correção do valor do bem. O modelo deixa esses elementos de fora porque o objeto do jogo é o mecanismo de contemplação, isto é, quem recebe o crédito e quando. A carta de crédito vale 1 (`Valor.CREDITO`), e todo valor monetário do domínio é uma fração dela. Valores em reais existem apenas no contexto do jogo, na classe `Cenario`.

No código, a abstração aparece nas interfaces que dizem o que um conceito faz sem dizer como: `RegraSorteio` sorteia entre as cotas elegíveis, `RegraLance` apura as ofertas, `PoliticaLance` define a oferta de uma cota e `PoliticaExclusao` decide quem deixa de pagar. Aparece também nas portas, que abstraem a tecnologia: `GeradorAleatorio` esconde o gerador do Java, `RepositorioPartida` esconde o mapa em memória, e os casos de uso, como `JogarAssembleia` e `CompararRegras`, escondem dos adaptadores o funcionamento interno da aplicação (COCKBURN, 2005). O domínio não sabe que existem HTTP, JSON ou terminal. A classe abstrata `SituacaoCota`, com o método abstrato `nome`, é o exemplo de abstração por classe.

A abstração também orienta a escrita dos métodos. O método `Grupo.realizarAssembleia` é uma sequência de chamadas cujos nomes correspondem às etapas da assembleia previstas na norma, e o detalhe de cada etapa fica em um método privado:

```java
int ativas = arrecadar();
boolean sorteioNaoRealizado = sortear(a, rng);
saldoAntesDoLance = fundo.getSaldo();
Valor menorLance = apurarLances(a, politica);
sortearSobra(a, rng);
cobrarEExcluir(a, rng);
renderFundo();
```

Em alguns pontos, optou-se por não abstrair. Não foram criadas interfaces para o `Grupo` nem para a `Partida`, porque há uma única implementação de cada e nenhuma razão prevista para trocá-la; uma interface apenas repetiria a lista de métodos. As classes `Distribuicoes` e `Momentos` são utilitárias, com métodos estáticos, porque implementam fórmulas sem estado. Também não se adotou `BigDecimal` como abstração de dinheiro, porque o simulador de referência do TCC usa ponto flutuante e as mesmas operações devem produzir os mesmos resultados nos dois lados.

# Referências

BRASIL. Lei nº 11.795, de 8 de outubro de 2008. Dispõe sobre o Sistema de Consórcio. *Diário Oficial da União*, Brasília, DF, 9 out. 2008.

COCKBURN, Alistair. *Hexagonal architecture*. 2005. Disponível em: https://alistair.cockburn.us/hexagonal-architecture/. Acesso em: 2 dez. 2026.

EVANS, Eric. *Domain-Driven Design*: tackling complexity in the heart of software. Boston: Addison-Wesley, 2003.

VERNON, Vaughn. *Implementing Domain-Driven Design*. [*S. l.*]: Addison-Wesley, 2013.
