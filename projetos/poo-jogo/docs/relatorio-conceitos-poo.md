---
title: "Relatório de conceitos de POO aplicados"
subtitle: "Consórcio: espera ou lance? — Laboratório de POO, EPUSP"
author: "Pedro Freitas Fassini e Antônio Freitas Fassini"
date: "01/12/2026"
---

Para cada um dos quatro conceitos: onde foi usado, por que, e onde foi deliberadamente **não** usado. Todos os exemplos são do código do projeto (caminhos relativos a `src/main/java/br/usp/poli/consorcio/`).

Um critério atravessa o projeto: **o domínio fala a língua da lei.** Os objetos são os da Lei 11.795/2008 e da Resolução BCB 285/2023 (grupo, cota, fundo comum, assembleia, contemplação), e os conceitos de POO estão a serviço de fazer as regras da norma valerem dentro desses objetos.

# 1. Encapsulamento

**Ideia:** cada objeto guarda o próprio estado e decide como ele muda; quem está fora pede, não mexe.

**Onde e por quê.**

1. **O fundo não pode ficar negativo** (Lei 11.795, art. 23: só se contempla com recursos). O saldo de `dominio/grupo/Fundo` é privado e só muda por `creditar` e `debitar`, que além disso somam entradas e saídas. Assim, as duas invariantes do fundo (saldo ≥ 0 e entradas − saídas = saldo) são garantidas por construção:

   ```java
   void debitar(Valor valor) {
       if (!cobre(valor)) {
           throw new RegraDeNegocioViolada("I1: o fundo não cobre " + valor + " (saldo " + saldo + ")");
       }
       saldo = saldo.menos(valor);
       saidas = saidas.mais(valor);
   }
   ```

2. **Só o grupo contempla.** Os métodos que mudam a `Cota` (`contemplarPorSorteio`, `contemplarPorLance`, `excluir`...) e o `Fundo` (`creditar`, `debitar`) têm visibilidade de **pacote**, não pública. Só o `Grupo`, no mesmo pacote, os chama. Ninguém de fora consegue contemplar uma cota sem passar pelo sorteio ou pelo lance, nem tirar dinheiro do fundo sem uma contemplação. É o encapsulamento no nível do agregado, não só da classe.

3. **Coleções protegidas.** `Grupo.getCotas()` devolve uma cópia somente leitura; não existe `getFundo()`. `RiscoPorIdade` copia os vetores que recebe e os que devolve (`clone()`), para que quem passou o vetor não o altere depois.

4. **A cota confere a própria regra antes de mudar:**

   ```java
   void contemplarPorLance(int assembleia, Lance usado) {
       exigir(situacao.podeDarLance(), "só cota não contemplada dá lance (I6, I7)");
       exigir(usado.total() <= devedor.emFracao() + Valor.EPS, "lance acima do saldo devedor (I6)");
       ...
   ```

**Onde não foi aplicado (e por quê).** Não há *setters* no projeto. Um `setSaldo` ou `setSituacao` público abriria caminho para violar as invariantes. Os *getters* existem só onde a leitura é necessária (tela, testes, pesquisa).

# 2. Herança

**Ideia:** uma classe especializa outra, herdando comportamento e redefinindo parte dele.

**Onde e por quê.**

1. **Situações da cota** (`dominio/grupo/SituacaoCota` e as subclasses `NaoContemplada`, `Inadimplente`, `Contemplada`, `Excluida`, `Restituida`). É o único lugar do domínio com herança de implementação, e ela serve a um propósito preciso: a classe base responde "não" a todas as perguntas e cada estado só redefine o que permite. Assim, a regra "por padrão, não pode" fica escrita uma vez só:

   ```java
   public abstract class SituacaoCota {
       public abstract String nome();
       public boolean pagaParcela() { return false; }
       public boolean podeDarLance() { return false; }
       ...
       public final boolean concorreAoSorteio() {          // final: não pode ser redefinido
           return concorreComoAtiva() || concorreComoExcluida();
       }
   }

   public class Contemplada extends SituacaoCota {
       public String nome() { return "Contemplada"; }
       public boolean pagaParcela() { return true; }       // contemplada continua pagando
       public boolean ocupaVaga() { return true; }
   }
   ```

   O método `concorreAoSorteio` é `final`, porque é uma regra da lei (invariante I5) que nenhum estado pode mudar.

2. **Exceções:** `RegraDeNegocioViolada` e `JogadaInvalida` estendem `RuntimeException`, para serem capturadas por tipo nas bordas (seção 4 do relatório de boas práticas).

**Onde deliberadamente não foi aplicada.**

| Tentação | O que fizemos | Por quê |
|---|---|---|
| `GrupoM1 extends Grupo`, `GrupoM2 extends Grupo` para as regras de contemplação | composição: `RegraContemplacao` guarda uma `RegraSorteio` e uma `RegraLance` | o M4 combina o sorteio do M1 com o lance do M3, e Java não tem herança múltipla; além disso, uma subclasse poderia alterar a ordem da assembleia (sorteio antes do lance), que é regra da norma |
| `Partida extends Grupo` (a partida "é um" grupo com jogador) | composição: `Partida` contém um `Grupo` | a partida tem outra língua (caixa em reais, aluguel, placar) e outras regras; herdar exporia à partida os detalhes internos do grupo e misturaria os dois contextos |
| uma classe base abstrata para os eventos | interface `EventoDominio`, e cada evento é uma classe `final` independente | os eventos não compartilham implementação, só o contrato (`getAssembleia`, `descricao`) |
| `Valor`, `Lance`, `Perfil` herdando de uma base "ObjetoDeValor" | classes `final` independentes | não há código comum a reaproveitar; `final` impede que alguém crie uma subclasse mutável de um objeto de valor |

Resumo da decisão: **herança para "é um tipo de" com comportamento padrão comum; composição para todo o resto.**

# 3. Polimorfismo

**Ideia:** o mesmo chamado produz comportamentos diferentes conforme o objeto que o recebe.

**Onde e por quê.**

1. **Polimorfismo por interface nas regras de contemplação.** O `Grupo` escreve uma vez só "sorteia" e "apura os lances", e o comportamento depende da regra escolhida:

   ```java
   sorteada = regra.getRegraSorteio().sortear(elegiveis, a, rng);          // SorteioUniforme ou SorteioPonderado
   List<Vencedor> vencedores = regra.getRegraLance().apurar(fundo.getSaldo(), ofertas);   // pay-as-bid ou preço uniforme
   ```

   É isso que permite ao modo regulador do jogo trocar a regra no meio da partida (`Grupo.trocarRegra`) sem nenhum `if`.

2. **Polimorfismo por subtipo nos estados da cota.** Quanto custa ao fundo sortear uma cota? Para a não contemplada, uma carta inteira; para a excluída, o que ela pagou (Lei, art. 30). O `Grupo` não pergunta qual é a situação:

   ```java
   Valor custo = sorteada.getSituacao().custoDeContemplacao(sorteada);
   ```

3. **A cota do jogador e as cotas simuladas.** O `Grupo` pede `politica.ofertar(cota, a, prazo)` a todas as cotas. No jogo, a política é uma `DecisaoJogador`, que responde com o lance escolhido na tela para a cota 1 e repassa as demais à `PoliticaParametrica` calibrada. O mesmo `Grupo` serve ao jogo e à simulação do TCC.

4. **Portas de saída.** `PublicadorEventos.publicar` escreve no log no servidor web, não faz nada no terminal e guarda numa lista nos testes. `GeradorAleatorio` é um gerador real em produção e um gerador roteirizado nos testes.

5. **Sobrescrita de `equals` e `hashCode`** nos objetos de valor (`Valor`, `Lance`, `NumeroCota`, `Perfil`): dois lances iguais são iguais, mesmo sendo objetos diferentes. Na entidade `Cota`, `equals` compara só o número (a identidade).

6. **Sobrecarga:** `Grupo.constituir` tem duas versões (com política de exclusão explícita, usada pelo jogo para proteger o jogador, e sem, usada pela simulação); `LancePayAsBid` tem construtor com e sem lance mínimo.

**Onde não foi aplicado.** Os enums (`Canal`, `Finalidade`, `EstadoPartida`) são só rótulos, sem comportamento por constante: não há decisão que dependa deles além de comparações simples.

# 4. Abstração

**Ideia:** expor o essencial e esconder os detalhes; modelar só o que o problema precisa.

**Onde e por quê.**

1. **O que o modelo deixa de fora.** O consórcio real tem taxa de administração, fundo de reserva, seguro, correção do bem. O modelo abstrai tudo isso porque o objeto do jogo é o **mecanismo de contemplação**: quem recebe e quando. A carta de crédito vale 1 (`Valor.CREDITO`), e todo dinheiro é fração dela. Os reais só aparecem no contexto do jogo (`Cenario.valorDaCarta`).

2. **Interfaces como abstração de comportamento:** `RegraSorteio`, `RegraLance`, `PoliticaLance`, `PoliticaExclusao`. Cada uma diz *o que* (sortear entre elegíveis; apurar ofertas) e esconde *como*.

3. **Portas como abstração de tecnologia:** `GeradorAleatorio` esconde o `SplittableRandom`; `RepositorioPartida` esconde o `HashMap`; os casos de uso (`JogarAssembleia`, `CompararRegras`...) escondem dos adaptadores o funcionamento interno da aplicação. O domínio não sabe que existe HTTP, JSON ou terminal.

4. **Classe abstrata:** `SituacaoCota`, com o método abstrato `nome()`.

5. **Métodos que nomeiam a intenção.** `Grupo.realizarAssembleia` é uma sequência de seis chamadas com nome de passo da norma; o detalhe de cada passo fica num método privado:

   ```java
   int ativas = arrecadar();
   boolean sorteioNaoRealizado = sortear(a, rng);
   Valor menorLance = apurarLances(a, politica);
   sortearSobra(a, rng);
   cobrarEExcluir(a, rng);
   renderFundo();
   ```

**Onde deliberadamente não abstraímos.**

- **Não criamos interface para o `Grupo` nem para a `Partida`.** Há uma única implementação de cada e nenhuma razão para trocá-la; uma interface só duplicaria a lista de métodos.
- **`Distribuicoes` e `Momentos` são classes utilitárias estáticas**, não objetos: são fórmulas sem estado (lognormal, Beta, média, mediana).
- **Não usamos `BigDecimal` como abstração de dinheiro.** O simulador de referência do TCC usa ponto flutuante, e queremos as mesmas contas dos dois lados.
