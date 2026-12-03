---
title: "Catálogo de padrões de projeto e análise de trade-offs"
subtitle: "Consórcio: espera ou lance? — Laboratório de Programação Orientada a Objetos, Escola Politécnica da USP"
author: "Pedro Freitas Fassini e Antônio Freitas Fassini"
date: "Dezembro de 2026"
---

# 1 Introdução

Este relatório apresenta os padrões de projeto empregados no jogo, o problema que cada um resolveu, as alternativas consideradas e o compromisso assumido na escolha. Os padrões vêm de três fontes. Os padrões táticos do *Domain-Driven Design* (agregado, entidade, objeto de valor, evento de domínio, repositório e fábrica) organizam o modelo de domínio (EVANS, 2003; VERNON, 2013). Os padrões de projeto clássicos (Strategy, State, Builder, Decorator e Observer) resolvem problemas pontuais dentro desse modelo (GAMMA et al., 1994). A arquitetura de portas e adaptadores organiza o sistema como um todo (COCKBURN, 2005).

A relação entre as fontes é de complementaridade. Evans (2003) observa que vários padrões de projeto clássicos, em particular Strategy, são úteis para expressar conceitos do domínio, e no projeto eles foram usados com esse fim: a regra de contemplação é uma estratégia porque o próprio domínio admite regras diferentes. A Tabela 1 resume a análise, no formato pedido pelo enunciado, e as seções seguintes detalham cada padrão com trechos do código. Os caminhos são relativos a `src/main/java/br/usp/poli/consorcio/`.

**Tabela 1 — Padrões utilizados, problema, alternativa e compromisso**

| Padrão | Problema no projeto | Alternativa considerada | Trade-off da escolha |
|---|---|---|---|
| Agregado (DDD) | A contemplação altera a cota e o fundo ao mesmo tempo, sob regras que dependem dos dois | Cotas e fundo como objetos independentes, alterados por um serviço | Toda alteração passa pelo `Grupo`, que concentra a lógica da assembleia; em troca, nenhuma regra da norma pode ser contornada |
| Objeto de valor (DDD) | Valores monetários, lances e perfis circulam por todo o modelo e não podem ser alterados por engano | Tipos primitivos (`double`) e classes mutáveis | Mais classes e criação de objetos a cada operação; em troca, validação na construção e ausência de efeitos colaterais |
| Evento de domínio (DDD) com Observer | O jogo, o registro e a pesquisa precisam saber o que ocorreu na assembleia | O `Grupo` escrever no console ou chamar os interessados | Os eventos chegam ao fim da assembleia, e não durante; em troca, o domínio não tem efeitos colaterais nem conhece os interessados |
| Repositório (DDD) | A aplicação precisa recuperar a partida a cada requisição | JPA com banco de dados, previsto no plano inicial | As partidas se perdem quando o servidor reinicia; em troca, nenhuma infraestrutura adicional, com a possibilidade de trocar a implementação sem alterar a aplicação |
| Fábrica (DDD e GoF) | Criar regras, políticas e geradores sem que o chamador conheça as classes concretas | Instanciação direta espalhada pelo código | Um nível de indireção; em troca, a definição de cada regra fica em um único lugar |
| Strategy | Cinco regras de contemplação que alteram partes diferentes da assembleia | Uma subclasse de `Grupo` por regra | Mais classes e uma chamada indireta por passo; em troca, combinação livre das partes e ordem da assembleia protegida |
| State | A cota tem cinco situações, cada uma com permissões diferentes | Enumeração e condicionais no `Grupo` | Seis classes em vez de uma enumeração; em troca, cada regra fica no próprio estado e um estado novo não altera o `Grupo` |
| Builder | A configuração do grupo tem 22 parâmetros, quase todos com valor padrão | Construtor com 22 argumentos ou configuração mutável | Os campos aparecem em duas classes; em troca, legibilidade e configuração imutável e validada |
| Decorator | A cota do jogador precisa de comportamento diferente das demais | Condicional específica para o jogador dentro do `Grupo` | Uma classe envoltória por caso; em troca, o núcleo não sabe que existe um jogador |
| Portas e adaptadores | O mesmo jogo é usado pela web, pelo terminal e pela linha de comando do TCC | Interface web chamando o domínio diretamente, ou framework de injeção de dependência | Mais interfaces e pacotes; em troca, três interfaces sobre os mesmos casos de uso e domínio testável sem servidor |

# 2 Padrões táticos do Domain-Driven Design

## 2.1 Agregado

O problema central da modelagem foi decidir onde ficam as regras que envolvem mais de um objeto. A Lei 11.795/2008, art. 23, só permite contemplar quando há recursos no fundo, e a contemplação altera simultaneamente a situação da cota e o saldo do fundo. Evans (2003) define o agregado como um conjunto de objetos tratado como unidade para fins de alteração, acessado por uma única raiz, que garante as invariantes do conjunto. Vernon (2013) recomenda que a fronteira do agregado seja traçada em torno das invariantes verdadeiras do negócio.

No projeto, `dominio/grupo/Grupo` é a raiz e contém as cotas e o fundo. Os métodos que alteram `Cota` e `Fundo` têm visibilidade de pacote, e a única forma de contemplar uma cota é pedir uma assembleia ao grupo. A alternativa considerada foi manter cotas e fundo como objetos independentes, coordenados por um serviço de aplicação. Essa solução deixaria as regras distribuídas e permitiria, por exemplo, que um teste ou um adaptador contemplasse uma cota sem debitar o fundo. O compromisso aceito é a concentração da lógica da assembleia no `Grupo`, que é a maior classe do projeto, em troca da garantia de que nenhuma regra da norma pode ser contornada.

## 2.2 Entidade e objeto de valor

A `Cota` é uma entidade: tem identidade (`NumeroCota`) e muda de situação ao longo da vida do grupo. Duas cotas com o mesmo saldo e o mesmo perfil continuam diferentes. Os demais conceitos que só importam pelo que valem foram modelados como objetos de valor imutáveis (EVANS, 2003): `Valor`, que representa uma quantia em fração do crédito; `Lance`, com as partes livre e embutida; `Perfil`, com a urgência e a liquidez do consorciado; e `ResultadoAssembleia`, `OfertaApurada`, `Imprevisto` e `Placar`.

```java
public final class Lance {
    private final Valor livre;
    private final Valor embutido;
    public Lance(Valor livre, Valor embutido) {
        if (livre.emFracao() < 0 || embutido.emFracao() < 0) {
            throw new IllegalArgumentException("Lance não pode ser negativo");
        }
        ...
```

A alternativa seria representar essas grandezas por `double` e classes mutáveis. O custo da escolha é um número maior de classes e a criação de um objeto novo em cada operação aritmética; o ganho é a validação no momento da construção e a impossibilidade de um valor ser alterado por quem o recebeu.

## 2.3 Evento de domínio e Observer

O que ocorre na assembleia interessa a quem está fora do núcleo: a interface do jogo, o registro do servidor e a pesquisa. Vernon (2013) descreve os eventos de domínio como registros imutáveis de fatos relevantes para o negócio. No projeto, o `Grupo` cria eventos (`CotaContemplada`, `CotaInadimplente`, `CotaExcluida`, `VagaRecolocada`, `AssembleiaRealizada`, entre outros) e os devolve no `ResultadoAssembleia`, sem publicá-los. A camada de aplicação os entrega à porta `PublicadorEventos`, segundo o padrão Observer (GAMMA et al., 1994):

```java
for (EventoDominio evento : rodada.getResultado().getEventos()) {
    publicador.publicar(evento);
}
```

Os ouvintes atuais são `PublicadorNoLog`, no servidor web, um publicador vazio no terminal e uma lista nos testes. O contexto de pesquisa também consome os eventos: `ResultadoSimulacao.registrar` soma os valores de lance a partir dos eventos `CotaContemplada`. A alternativa de o `Grupo` escrever no console ou manter uma lista de ouvintes foi descartada por introduzir efeitos colaterais no domínio. O compromisso é que os eventos só ficam disponíveis ao fim da assembleia, o que basta para todos os usos atuais.

## 2.4 Repositório

A interface web recupera a partida pelo identificador a cada requisição. Evans (2003) propõe o repositório como abstração de uma coleção de agregados, que esconde o meio de armazenamento. A porta `aplicacao/porta/saida/RepositorioPartida` oferece `salvar` e `buscar` e guarda a `Partida` inteira, que é a raiz do agregado do contexto do jogo e contém o grupo. A implementação atual, `adaptador/memoria/RepositorioPartidaEmMemoria`, usa um mapa sincronizado.

O plano inicial previa JPA com PostgreSQL. Essa alternativa foi descartada porque, para um jogo jogado em uma sessão, a persistência entre reinícios não compensa o banco de dados, o mapeamento objeto-relacional e a configuração do servidor. O compromisso aceito é a perda das partidas em andamento quando o servidor reinicia. Como a aplicação depende apenas da porta, um repositório com banco de dados pode ser acrescentado sem alteração do restante do código.

## 2.5 Fábrica

Vários pontos do código precisam criar objetos sem conhecer as classes concretas. As regras M0 a M4 são montadas em `dominio/assembleia/CatalogoDeRegras`; as políticas de exclusão e de lance são criadas pela própria configuração, por métodos de fábrica; a aplicação obtém geradores aleatórios pela interface `FabricaDeGeradores`. O DDD usa a fábrica para encapsular a criação de objetos complexos (EVANS, 2003), e o método de fábrica é um dos padrões criacionais de Gamma et al. (1994).

```java
public PoliticaExclusao criarPoliticaDeExclusao() {
    if (riscosPorIdade != null) {
        return new RiscoPorIdade(cortesDeIdade, riscosPorIdade);
    }
    return new RiscoConstante(riscoMensal);
}
```

A alternativa seria instanciar as classes diretamente onde necessário. Nesse caso, a definição de cada regra se repetiria na interface web, no terminal e nos testes, com risco de divergência. O compromisso é um nível adicional de indireção.

# 3 Padrões de projeto clássicos

## 3.1 Strategy

O TCC compara cinco regras de contemplação, e elas não diferem nas mesmas partes da assembleia: M1 altera apenas o sorteio, M2 apenas o lance, M3 o lance e o destino da sobra, M4 o sorteio e o lance. Em todas, a ordem da assembleia, com o sorteio antes do lance (BANCO CENTRAL DO BRASIL, 2023, art. 12, I), deve ser preservada. O padrão Strategy encapsula algoritmos intercambiáveis por trás de uma interface comum (GAMMA et al., 1994). No projeto, há duas interfaces independentes, `RegraSorteio` e `RegraLance`, e a classe `RegraContemplacao` guarda uma implementação de cada:

```java
public static RegraContemplacao m4() {
    return new RegraContemplacao("M4", "...",
            new SorteioPonderado(1.0, 0.25), new LancePrecoUniforme(0.05), true);
}
```

As estratégias apenas calculam: `RegraLance.apurar` recebe o saldo e as ofertas e devolve os vencedores, sem acesso ao fundo. O mesmo padrão é usado em `PoliticaLance`, que define como cada cota oferta, e em `PoliticaExclusao`, que define quem deixa de pagar. A alternativa considerada foi a herança, com uma subclasse de `Grupo` por regra. Ela foi descartada porque M4 combina partes de M1 e de M3, o que exigiria herança múltipla, e porque uma subclasse poderia sobrescrever a ordem da assembleia. O compromisso é o aumento do número de classes pequenas e uma chamada indireta em cada passo.

## 3.2 State

A cota passa pelas situações não contemplada, inadimplente, contemplada, excluída e restituída, e cada uma permite operações diferentes: só a não contemplada dá lance, só a excluída concorre à restituição, a contemplada continua pagando. O padrão State permite que um objeto altere seu comportamento quando seu estado interno muda, delegando as decisões a um objeto que representa o estado (GAMMA et al., 1994). No projeto, `dominio/grupo/SituacaoCota` é a classe abstrata, com uma subclasse para cada situação. A classe base responde negativamente a todas as perguntas, e cada estado redefine apenas o que permite:

```java
public class Excluida extends SituacaoCota {
    public boolean concorreComoExcluida() { return true; }
    public boolean restituiNoEncerramento() { return true; }
    public Valor custoDeContemplacao(Cota cota) { return cota.getPago(); }
}
```

O `Grupo` consulta a situação sem saber qual é (`sorteada.getSituacao().custoDeContemplacao(sorteada)`), e a `Cota` confere a permissão antes de cada transição. A alternativa era uma enumeração com condicionais no `Grupo` e na `Cota`. O compromisso é a existência de seis classes em vez de uma enumeração. O ganho ficou evidente durante o desenvolvimento: quando o modelo do TCC passou a representar o atraso de três vencimentos antes da exclusão, bastou acrescentar a classe `Inadimplente`, sem nenhuma alteração no `Grupo`.

## 3.3 Builder

A configuração de um grupo (`ConfiguracaoGrupo`) tem 22 parâmetros, quase todos com valor padrão, e cada teste altera poucos deles. O padrão Builder separa a construção de um objeto complexo de sua representação (GAMMA et al., 1994). A classe `ConstrutorDeConfiguracao` oferece um método por parâmetro e o método `construir`, que valida os valores e devolve uma configuração imutável:

```java
ConfiguracaoGrupo cfg = new ConstrutorDeConfiguracao()
        .cotas(10).prazo(10)
        .liquidez(2, 5, 1.0).politicaDeLance(0.5, 0, 0)
        .construir();
```

Um construtor com 22 argumentos seria ilegível, e uma configuração com métodos de alteração poderia mudar durante uma simulação. O compromisso é a repetição dos campos nas duas classes.

## 3.4 Decorator

A cota do jogador participa do grupo como qualquer outra, mas oferta o lance escolhido na tela e não pode ser sorteada para inadimplência. O padrão Decorator acrescenta responsabilidades a um objeto envolvendo-o em outro que implementa a mesma interface (GAMMA et al., 1994). A classe `dominio/cobranca/ExclusaoProtegendoCota` implementa `PoliticaExclusao`, envolve a política original e repassa todas as decisões, exceto a da cota protegida:

```java
public boolean deixaDePagar(Cota cota, int assembleia, int prazo, GeradorAleatorio rng) {
    if (cota.getNumero().equals(protegida)) {
        return false;
    }
    return demais.deixaDePagar(cota, assembleia, prazo, rng);
}
```

`dominio/comportamento/DecisaoJogador` faz o mesmo com `PoliticaLance`. A alternativa seria uma condicional específica para a cota do jogador dentro do `Grupo`, o que faria o núcleo depender do jogo. Com o padrão, o mesmo `Grupo` é usado no jogo e na simulação comparada com o TCC.

# 4 Padrão arquitetural: portas e adaptadores

O mesmo jogo precisava funcionar em três interfaces: a web, o terminal e a linha de comando usada para comparar o simulador Java com o do TCC. Cockburn (2005) propõe isolar o núcleo da aplicação atrás de portas, de modo que ele possa ser conduzido igualmente por usuários, programas e testes automatizados, e desenvolvido sem os dispositivos e bancos de dados com que será usado. No projeto, os casos de uso são interfaces em `aplicacao/porta/entrada`, as dependências externas são interfaces em `aplicacao/porta/saida` e em `dominio/aleatorio`, e um único ponto, o método `main` de `Aplicacao`, conecta as implementações:

```java
ServicoPartida partidas = new ServicoPartida(new RepositorioPartidaEmMemoria(),
        new PublicadorNoLog(System.out, false), geradores);
new ServidorWeb(partidas, partidas, partidas, partidas, simulacao).iniciar(porta);
```

A alternativa considerada foi o framework Spring Boot, com injeção automática de dependências. Ele produziria a mesma separação, mas com anotações, inicialização mais lenta e configuração adicional; a injeção manual ocupa poucas linhas. O compromisso é um número de interfaces maior que o mínimo necessário para uma única interface de usuário. O ganho é que a versão de terminal foi escrita sem alterar os casos de uso, e que o domínio é testado sem servidor.

# 5 Padrões considerados e não utilizados

O padrão Template Method foi considerado para a assembleia, com o método `realizarAssembleia` definindo o esqueleto e subclasses redefinindo os passos. Foi descartado porque permitiria a uma subclasse alterar a ordem da assembleia, que é regra da norma. O Singleton foi considerado para os estados da cota, que não têm atributos; foi descartado porque criar um objeto novo a cada transição tem custo desprezível e o Singleton dificultaria os testes. O Abstract Factory não se mostrou necessário, porque as regras são compostas por duas partes independentes e o catálogo com métodos de fábrica é suficiente. O Command, que permitiria desfazer jogadas, não se aplica: a assembleia é irreversível no jogo, como no consórcio real.

# Referências

BANCO CENTRAL DO BRASIL. Resolução BCB nº 285, de 2023. Dispõe sobre a constituição e o funcionamento de grupos de consórcio. Brasília, DF: BCB, 2023.

BRASIL. Lei nº 11.795, de 8 de outubro de 2008. Dispõe sobre o Sistema de Consórcio. *Diário Oficial da União*, Brasília, DF, 9 out. 2008.

COCKBURN, Alistair. *Hexagonal architecture*. 2005. Disponível em: https://alistair.cockburn.us/hexagonal-architecture/. Acesso em: 2 dez. 2026.

EVANS, Eric. *Domain-Driven Design*: tackling complexity in the heart of software. Boston: Addison-Wesley, 2003.

GAMMA, Erich; HELM, Richard; JOHNSON, Ralph; VLISSIDES, John. *Design patterns*: elements of reusable object-oriented software. [*S. l.*]: Addison-Wesley, 1994.

VERNON, Vaughn. *Implementing Domain-Driven Design*. [*S. l.*]: Addison-Wesley, 2013.
