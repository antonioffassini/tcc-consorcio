---
title: "Catálogo de padrões de projeto e trade-offs"
subtitle: "Consórcio: espera ou lance? — Laboratório de POO, EPUSP"
author: "Pedro Freitas Fassini e Antônio Freitas Fassini"
date: "01/12/2026"
---

Para cada padrão usado: o problema que ele resolveu no projeto, a alternativa considerada e descartada, o trade-off da escolha e um trecho do código. Caminhos relativos a `src/main/java/br/usp/poli/consorcio/`. No fim, os padrões considerados e **não** usados.

# Resumo

| Padrão | Problema no projeto | Alternativa considerada | Trade-off da escolha |
|---|---|---|---|
| Strategy (por composição) | cinco regras de contemplação que trocam peças diferentes (só o sorteio, só o lance, os dois) | uma subclasse de `Grupo` por regra (herança) | mais classes pequenas e uma indireção a mais, em troca de combinar sorteio e lance livremente e manter a ordem da assembleia num lugar só |
| State | a cota tem 5 situações, e cada uma permite coisas diferentes (pagar, concorrer, dar lance) | um `enum` de situação e `if`/`switch` no `Grupo` | 6 classes em vez de um `enum`, em troca de cada regra da situação ficar no próprio estado e o `Grupo` não ter `switch` |
| Builder | a configuração do grupo tem 22 parâmetros, quase todos com valor padrão | construtor com 22 argumentos, ou setters numa configuração mutável | uma classe a mais (`ConstrutorDeConfiguracao`), em troca de legibilidade e de uma configuração imutável e validada |
| Factory (método e classe) | montar regras (M0–M4), políticas e geradores sem que o chamador conheça as classes concretas | `new` espalhado pelo código | um nível de indireção; em troca, as definições de M0–M4 ficam num lugar só |
| Decorator | a cota do jogador precisa de comportamento diferente das outras (lance escolhido na tela, sem sorteio de inadimplência) | um `if (cota == jogador)` dentro do `Grupo` | uma classe envoltória por caso; em troca, o `Grupo` não sabe que existe jogador |
| Repository | guardar e recuperar partidas sem amarrar a aplicação a um meio de armazenamento | a aplicação guardar as partidas num `Map` próprio | uma interface a mais; em troca, trocar por banco de dados não mexe na aplicação |
| Observer (publicação de eventos) | avisar o log (e, no futuro, outros ouvintes) do que aconteceu na assembleia | o `Grupo` imprimir no console | o domínio só devolve eventos e a aplicação publica: mais uma porta, em troca de um domínio sem efeitos colaterais |
| Portas e adaptadores (hexagonal) + raiz de composição | o mesmo jogo precisa rodar na web, no terminal e numa linha de comando para o TCC | código da web chamando o domínio direto, ou um framework de injeção de dependência | mais interfaces e pacotes; em troca, três interfaces de usuário sobre os mesmos casos de uso e o domínio testável sem servidor |

# 1. Strategy (por composição)

**Problema.** O TCC compara cinco regras de contemplação. M1 só muda o sorteio; M2 só muda o lance; M3 muda o lance e o destino da sobra; M4 muda os dois. A ordem da assembleia (sorteio antes do lance, Res. BCB 285, art. 12, I) não pode mudar em nenhuma delas.

**Solução.** Duas interfaces independentes, `dominio/assembleia/RegraSorteio` e `RegraLance`, e uma classe `RegraContemplacao` que guarda uma de cada. O `Grupo` chama as duas na ordem certa; a estratégia só calcula.

```java
public interface RegraLance {
    List<Vencedor> apurar(Valor saldo, List<OfertaDeLance> ofertas);
}

public static RegraContemplacao m4() {                       // CatalogoDeRegras
    return new RegraContemplacao("M4", "...",
            new SorteioPonderado(1.0, 0.25), new LancePrecoUniforme(0.05), true);
}
```

O mesmo padrão aparece em `dominio/comportamento/PoliticaLance` (como cada cota oferta lance) e em `dominio/cobranca/PoliticaExclusao` (quem deixa de pagar).

**Alternativa descartada.** Herança: `GrupoM1 extends Grupo` sobrescrevendo `sortear`, `GrupoM2` sobrescrevendo `apurarLances`. Com cinco regras, o M4 precisaria combinar M1 e M3, e Java não tem herança múltipla; a ordem dos passos também ficaria exposta à sobrescrita.

**Trade-off.** Mais classes pequenas e uma chamada indireta por passo. Em troca: combinações livres, regra nova sem mudar o `Grupo`, e as estratégias não conseguem furar invariantes, porque não têm acesso ao fundo.

# 2. State

**Problema.** A cota passa por `NaoContemplada → Contemplada`, `NaoContemplada → Inadimplente → Excluida → Restituida`. Cada situação permite coisas diferentes: só a não contemplada dá lance (I6), só a excluída concorre à restituição, a contemplada continua pagando. Essas perguntas aparecem em vários passos da assembleia.

**Solução.** `dominio/grupo/SituacaoCota` (abstrata) e uma subclasse por estado. A base responde "não" a tudo; cada estado só sobrescreve o que permite. O `Grupo` pergunta à situação, sem saber qual é:

```java
public class Excluida extends SituacaoCota {
    public boolean concorreComoExcluida() { return true; }
    public boolean restituiNoEncerramento() { return true; }
    public Valor custoDeContemplacao(Cota cota) { return cota.getPago(); }   // Lei 11.795, art. 30
}

// em Grupo.sortearUma:
Valor custo = sorteada.getSituacao().custoDeContemplacao(sorteada);
```

As transições ficam na `Cota`, que confere a permissão antes (`exigir(situacao.podeDarLance(), ...)`).

**Alternativa descartada.** Um `enum Situacao` com `switch` no `Grupo` e na `Cota`. Funciona, mas cada regra nova ("inadimplente conta como ativa nos dados do Bacen, mas não paga") viraria mais um `case` em vários lugares.

**Trade-off.** Seis classes em vez de um `enum`, e um objeto novo a cada transição. Em troca, quando entrou o estado `Inadimplente` (o motor do TCC passou a modelar três vencimentos antes da exclusão), bastou uma classe nova: o `Grupo` não ganhou nenhum `if`.

# 3. Builder

**Problema.** `ConfiguracaoGrupo` tem 22 parâmetros (cotas, prazo, risco por idade, recolocação, política de lance, teto do embutido...). Quase todos têm valor padrão, e cada teste muda dois ou três.

**Solução.** `dominio/grupo/ConstrutorDeConfiguracao`, com um método por parâmetro e `construir()`, que valida tudo e devolve uma configuração imutável.

```java
ConfiguracaoGrupo cfg = new ConstrutorDeConfiguracao()
        .cotas(10).prazo(10)
        .liquidez(2, 5, 1.0).politicaDeLance(0.5, 0, 0)
        .construir();                                   // GrupoTest.sorteioVemAntesDoLance_I4
```

**Alternativa descartada.** Construtor com 22 argumentos (ilegível: `new ConfiguracaoGrupo(600, 200, 1.0, 0.0, null, ...)`) ou setters numa classe mutável (a configuração poderia mudar no meio de uma simulação).

**Trade-off.** Os campos aparecem duas vezes (no construtor e na configuração). Em troca: chamadas legíveis, padrões num lugar só (iguais aos do motor Python) e um objeto que, depois de criado, não muda.

# 4. Factory

**Problema.** Vários pontos precisam criar objetos sem conhecer as classes concretas: o jogo e o modo regulador criam as regras M0–M4 pelo nome; o `Grupo` cria as políticas descritas na configuração; a aplicação cria um gerador aleatório por semente.

**Solução.**

- `dominio/assembleia/CatalogoDeRegras`: `m0()` a `m4()`, `todas()`, `porNome("M3")`.
- `ConfiguracaoGrupo.criarPoliticaDeExclusao()` e `criarPoliticaDeLanceDosBots()` (métodos de fábrica).
- `dominio/aleatorio/FabricaDeGeradores`: interface com `criar(long semente)`; a implementação vem de `GeradorSplittable.fabrica()`.

```java
public PoliticaExclusao criarPoliticaDeExclusao() {
    if (riscosPorIdade != null) {
        return new RiscoPorIdade(cortesDeIdade, riscosPorIdade);
    }
    return new RiscoConstante(riscoMensal);
}
```

**Alternativa descartada.** `new LancePrecoUniforme(0.05)` espalhado pela web, pelo terminal e pelos testes. A definição de "M3" ficaria repetida e sujeita a divergir.

**Trade-off.** Um nível de indireção. Em troca, a definição de cada regra e de cada política está num lugar só, e a aplicação não depende de `SplittableRandom`.

# 5. Decorator

**Problema.** A cota do jogador é uma cota como as outras para o `Grupo`, mas (a) oferta o lance escolhido na tela, e não o da política calibrada, e (b) não pode ser sorteada para inadimplência, porque no jogo quem decide é o jogador.

**Solução.** Duas classes que implementam a mesma interface do objeto que envolvem e repassam tudo, menos o caso especial:

```java
public class ExclusaoProtegendoCota implements PoliticaExclusao {     // dominio/cobranca
    private final PoliticaExclusao demais;
    private final NumeroCota protegida;
    public boolean deixaDePagar(Cota cota, int assembleia, int prazo, GeradorAleatorio rng) {
        if (cota.getNumero().equals(protegida)) {
            return false;
        }
        return demais.deixaDePagar(cota, assembleia, prazo, rng);
    }
}
```

`dominio/comportamento/DecisaoJogador` faz o mesmo com `PoliticaLance`.

**Alternativa descartada.** `if (cota.getNumero() == 1)` dentro de `Grupo.cobrarEExcluir` e de `Grupo.apurarLances`. O núcleo passaria a saber que existe um jogo.

**Trade-off.** Duas classes envoltórias. Em troca, o `Grupo` é o mesmo no jogo e na simulação do TCC, o que permite comparar o Java com o Python.

# 6. Repository

**Problema.** A web precisa recuperar a partida pelo identificador a cada requisição.

**Solução.** A porta `aplicacao/porta/saida/RepositorioPartida` (`salvar`, `buscar`), um repositório por agregado (a `Partida` inteira, com o grupo dentro). Implementação atual: `adaptador/memoria/RepositorioPartidaEmMemoria` (um `HashMap` sincronizado).

**Alternativa descartada.** JPA com PostgreSQL, previsto no plano inicial. Para um jogo de uma sessão, a persistência entre reinícios não traz ganho que justifique o banco, o mapeamento objeto-relacional e a configuração do servidor.

**Trade-off.** As partidas somem se o servidor reiniciar. Em troca: nenhuma infraestrutura extra no deploy. Para ter banco, basta escrever outro adaptador da mesma porta; nada mais muda.

# 7. Observer (publicação de eventos de domínio)

**Problema.** O que acontece na assembleia (contemplação, exclusão, restituição) interessa a quem está fora do domínio: o log do servidor, a tela, a pesquisa. O domínio não deve saber quem são esses interessados.

**Solução.** O `Grupo` não publica nada: coleta eventos imutáveis (`dominio/evento/*`) e os devolve em `ResultadoAssembleia.getEventos()`. A aplicação os entrega à porta `PublicadorEventos`:

```java
for (EventoDominio evento : rodada.getResultado().getEventos()) {     // ServicoPartida.jogar
    publicador.publicar(evento);
}
```

Ouvintes atuais: `PublicadorNoLog` (servidor web), um publicador vazio (terminal) e uma lista (testes). A pesquisa também consome os eventos: `ResultadoSimulacao.registrar` soma os lances a partir dos `CotaContemplada`.

**Alternativa descartada.** O `Grupo` chamar `System.out.println`, ou guardar uma lista de ouvintes e notificá-los diretamente. A primeira prende o domínio ao console; a segunda daria ao domínio efeitos colaterais durante a assembleia.

**Trade-off.** Os eventos chegam depois da assembleia, não durante. Para o jogo e para a pesquisa isso basta, e o domínio continua sem efeitos colaterais.

# 8. Portas e adaptadores (arquitetura hexagonal) com raiz de composição

**Problema.** O mesmo jogo roda em três interfaces: web, terminal e uma linha de comando que o TCC usa para comparar o simulador Java com o Python.

**Solução.** Casos de uso como interfaces (`aplicacao/porta/entrada`), dependências externas como interfaces (`aplicacao/porta/saida`, `GeradorAleatorio`), e um único lugar que liga tudo, `Aplicacao.main`:

```java
ServicoPartida partidas = new ServicoPartida(new RepositorioPartidaEmMemoria(),
        new PublicadorNoLog(System.out, false), geradores);
new ServidorWeb(partidas, partidas, partidas, partidas, simulacao).iniciar(porta);
```

**Alternativa descartada.** Spring Boot com injeção automática de dependências. Daria a mesma separação, mas com anotações, inicialização mais lenta e uma camada de configuração que o projeto não precisa; a injeção manual cabe no `main` de `Aplicacao`, com cerca de 30 linhas de código.

**Trade-off.** Mais interfaces do que o mínimo. Em troca: o terminal foi escrito sem tocar nos casos de uso, e o domínio é testado sem servidor (a regra de dependência é verificada por `DependenciasTest`).

# 9. Padrões considerados e não usados

| Padrão | Onde poderia entrar | Por que não |
|---|---|---|
| **Template Method** | `Grupo.realizarAssembleia` como método-modelo, com passos sobrescritos por subclasses de regra | permitiria a uma subclasse alterar a ordem da assembleia, que é invariante (I4); a composição de estratégias resolve sem expor a ordem |
| **Singleton** | uma instância única de cada estado da cota | os estados não têm campos, e criar um objeto novo a cada transição é barato; o Singleton só traria inicialização estática e dificultaria testes |
| **Abstract Factory** | famílias de objetos por regra | as regras são compostas de duas peças independentes; o `CatalogoDeRegras` com métodos de fábrica já basta |
| **Command** | cada jogada como objeto (para desfazer) | o jogo não tem "desfazer"; a assembleia é irreversível, como na vida real |
