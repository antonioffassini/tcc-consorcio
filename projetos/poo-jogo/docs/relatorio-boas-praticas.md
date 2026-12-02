---
title: "Relatório de boas práticas de programação e de POO"
subtitle: "Consórcio: espera ou lance? — Laboratório de POO, EPUSP"
author: "Pedro Freitas Fassini e Antônio Freitas Fassini"
date: "01/12/2026"
---

Cada prática abaixo aponta a classe ou o trecho em que foi aplicada. No fim, o que **não** seguimos e por quê. Caminhos relativos a `src/main/java/br/usp/poli/consorcio/`.

# 1. Princípios SOLID

## S — Responsabilidade única

Cada classe tem um motivo para mudar.

| Classe | Única responsabilidade | O que ela deliberadamente não faz |
|---|---|---|
| `dominio/grupo/Fundo` | guardar o dinheiro e garantir saldo ≥ 0 e entradas − saídas = saldo | não decide quem é contemplado |
| `dominio/grupo/Cota` | ciclo de vida de uma posição no grupo (pagar, ser contemplada, ser excluída) | não sabe se há dinheiro no fundo |
| `dominio/assembleia/LancePrecoUniforme` | calcular vencedores e preço de um leilão de preço uniforme | não mexe no fundo nem nas cotas: devolve uma lista de `Vencedor` |
| `partida/Professor` | escrever as dicas de uma rodada | não altera a partida |
| `adaptador/web/VisaoDaPartida` | transformar o modelo em mapas que viram JSON | o modelo não sabe que JSON existe |
| `aplicacao/ServicoPartida` | roteiro do caso de uso: carregar, pedir a ação, publicar eventos, salvar | nenhuma regra de negócio |

Exemplo: a apuração do lance só calcula; quem aplica o resultado é o `Grupo` (`Grupo.apurarLances`):

```java
List<Vencedor> vencedores = regra.getRegraLance().apurar(fundo.getSaldo(), ofertas);
for (Vencedor v : vencedores) {
    Lance usado = v.getUsado();
    Valor saida = Valor.CREDITO.menos(usado.getEmbutido());
    fundo.creditar(usado.getLivre());   // o lance livre entra no fundo...
    fundo.debitar(saida);               // ...e o crédito (menos o embutido) sai
    v.getCota().contemplarPorLance(a, usado);
```

## O — Aberto para extensão, fechado para modificação

As regras de contemplação M2, M3 e M4 entraram como **classes novas** (`LancePrecoUniforme`, `SorteioPonderado`) e **combinações novas** em `CatalogoDeRegras`, sem mudar uma linha de `Grupo`. Para criar uma regra M5, basta implementar `RegraSorteio` ou `RegraLance` e registrá-la no catálogo.

O mesmo vale para os adaptadores: o jogo ganhou a versão de terminal (`adaptador/terminal/JogoNoTerminal`) sem mudar os casos de uso.

## L — Substituição de Liskov

Qualquer implementação de uma interface do domínio pode entrar no lugar de outra sem quebrar o `Grupo`. O teste `GrupoTest.conservacaoERestricoesEmTodasAsRegras` roda o mesmo grupo com as cinco regras e verifica as mesmas invariantes em todas: o contrato de `RegraSorteio` e `RegraLance` é o mesmo para todas as implementações.

Nos estados da cota, a classe base `SituacaoCota` responde "não" a tudo e cada estado só **acrescenta** permissões; nenhum estado lança exceção onde a base não lançaria, exceto `custoDeContemplacao`, cuja exceção na base é justamente o contrato ("quem não concorre ao sorteio não tem custo").

## I — Segregação de interfaces

As portas de entrada são **uma interface por caso de uso** (`aplicacao/porta/entrada`): `IniciarPartida`, `JogarAssembleia`, `TrocarRegra`, `ConsultarPartida`, `CompararRegras`, `SimularGrupo`. Cada adaptador recebe só o que usa:

```java
public JogoNoTerminal(IniciarPartida iniciarPartida, JogarAssembleia jogarAssembleia)   // 2 portas
public CliDocking(SimularGrupo simularGrupo)                                            // 1 porta
```

O `ServicoPartida` implementa quatro dessas interfaces, mas o terminal não enxerga `TrocarRegra`.

## D — Inversão de dependência

O domínio define as interfaces de que precisa e não depende de quem as implementa:

- `dominio/aleatorio/GeradorAleatorio` é implementada por `adaptador/aleatorio/GeradorSplittable` (produção) e por `GeradorRoteirizado` (teste).
- `aplicacao/porta/saida/RepositorioPartida` é implementada por `adaptador/memoria/RepositorioPartidaEmMemoria`.
- `aplicacao/porta/saida/PublicadorEventos` é implementada por `adaptador/log/PublicadorNoLog` e, nos testes, por uma lista (`publicados::add`).

Quem decide qual implementação usar é um único lugar, a raiz de composição `Aplicacao.main`. Nenhuma outra classe faz `new` de adaptador.

# 2. Separação de responsabilidades em camadas, baixo acoplamento e alta coesão

```
adaptador → aplicacao → (partida, pesquisa) → dominio
```

- **Coesão por pacote.** Tudo o que é dinheiro e cota está em `dominio/grupo`; tudo o que é regra de contemplação, em `dominio/assembleia`; tudo o que é jogo, em `partida`.
- **Acoplamento só para dentro**, verificado automaticamente: `arquitetura/DependenciasTest` lê os `import` de cada pacote e falha se o domínio importar algo de fora (inclusive bibliotecas como Jackson) ou se a aplicação importar um adaptador.
- **O domínio é Java puro.** Jackson só aparece em `adaptador/cli` e `adaptador/web`; `com.sun.net.httpserver`, só em `adaptador/web`.

# 3. Nomenclatura consistente (linguagem ubíqua)

Os nomes vêm da lei e da resolução, não de jargão técnico: `Grupo`, `Cota`, `Fundo`, `contemplarPorSorteio`, `restituirPorSorteio`, `CotaExcluida`, `assembleia`. Um especialista em consórcio lê `Grupo.realizarAssembleia` e reconhece os passos.

Convenções seguidas em todo o código:

| Tipo de nome | Convenção | Exemplos |
|---|---|---|
| Ação que muda estado | verbo no infinitivo | `contemplarPorLance`, `debitar`, `trocarRegra` |
| Pergunta | `pode...`, `concorre...`, `foi...`, `fez...` | `podeDarLance()`, `concorreAoSorteio()`, `foiContemplada()`, `fezTodasAsAssembleias()` |
| Fábrica estática | `de`, `constituir`, `comecar`, `criar...` | `Valor.de(0.3)`, `Grupo.constituir(...)`, `Partida.comecar(...)` |
| Evento | fato no particípio | `CotaContemplada`, `AssembleiaRealizada`, `GrupoEncerrado` |
| Porta de entrada | caso de uso no infinitivo | `JogarAssembleia`, `CompararRegras` |

Termos do modelo que não existem na lei (`urgencia`, `liquidez`) estão documentados como tais em `dominio/valor/Perfil`.

# 4. Tratamento de erros nas bordas do sistema

Há dois tipos de erro, tratados de forma diferente:

| Erro | Exceção | Quem lança | Quem trata |
|---|---|---|---|
| **Erro de programação** (violar uma invariante) | `dominio/grupo/RegraDeNegocioViolada` | `Fundo.debitar` (I1), `Cota.contemplarPorSorteio` (I7), `Grupo.realizarAssembleia` (passar do prazo) | ninguém: se aparecer, há um defeito no chamador, e o teste pega |
| **Erro do usuário** (jogada que as regras do jogo não permitem) | `partida/JogadaInvalida`, com mensagem escrita para o jogador | `Partida.jogar` (lance maior que o caixa, embutido acima do teto) | as bordas: `ServidorWeb.tratarApi` devolve HTTP 400 com a mensagem; `JogoNoTerminal.jogar` mostra a mensagem e pergunta de novo |

Na borda web (`ServidorWeb.tratarApi`):

```java
} catch (JogadaInvalida | IllegalArgumentException e) {
    responderJson(troca, 400, erro(e.getMessage()));
} catch (Exception e) {
    e.printStackTrace();
    responderJson(troca, 500, erro("Erro interno: " + e.getMessage()));
}
```

**Validação na construção:** objeto inválido não chega a existir. `ConfiguracaoGrupo` valida no construtor os parâmetros que têm faixa válida (cotas, prazo, probabilidades, teto do embutido); `Valor` recusa `NaN` e infinito; `NumeroCota` recusa número menor que 1; `Cenario` recusa urgência fora do prazo. A borda de entrada do docking (`pesquisa/EsquemaDocking.configuracaoDe`) recusa parâmetro desconhecido em vez de ignorá-lo, como o lado Python.

# 5. Imutabilidade dos objetos de valor

`Valor`, `Lance`, `Perfil`, `NumeroCota`, `ConfiguracaoGrupo`, `ResultadoAssembleia`, `Cenario`, `Placar` e todos os eventos têm campos `private final` e nenhum método que os altere. Operações devolvem objetos novos (`Valor.mais` devolve outro `Valor`). Coleções e vetores são copiados na entrada e na saída para que ninguém de fora altere o estado (`RiscoPorIdade` faz `cortes.clone()`; `ResultadoAssembleia` guarda `Collections.unmodifiableList(new ArrayList<>(eventos))`).

# 6. Encapsulamento das mudanças de estado

Os métodos que mudam uma cota ou o fundo não são públicos: têm visibilidade de pacote (`void contemplarPorSorteio(int assembleia)`, `void debitar(Valor valor)`). Só o `Grupo`, que está no mesmo pacote, chama esses métodos. Assim, a ordem da assembleia e as invariantes ficam num lugar só. Os testes que precisam exercitar a `Cota` diretamente (`FundoECotaTest`) estão no mesmo pacote de teste.

`Grupo.getCotas()` devolve uma cópia somente leitura; não existe `getFundo()`.

# 7. Constantes nomeadas e rastreáveis

- `Valor.EPS` (tolerância numérica), igual à constante `EPS` do motor Python, com comentário dizendo de onde vem.
- `pesquisa/ParametrosDoTcc`: cada parâmetro calibrado é uma constante, com o arquivo de origem citado no Javadoc (`results/parametros_modelo.csv`).
- `Professor.MAXIMO_DE_DICAS`, `Partida.COTA_DO_JOGADOR`.

# 8. Comentários que explicam o porquê

Comentário só onde o código não diz sozinho, em geral para ligar a regra à norma:

```java
/** Excluída sorteada recebe o que pagou (Lei 11.795, art. 30). Invariante I8: uma vez só. */
void restituirPorSorteio(int assembleia) {
```

```java
break; // como o motor: na primeira falha, acabam os sorteios do mês
```

# 9. Reprodutibilidade e testabilidade

Toda aleatoriedade passa por `GeradorAleatorio` com semente. Mesma semente, mesmo jogo (testado em `GrupoTest.mesmaSementeMesmoGrupo`). Isso permite testes determinísticos e a comparação justa entre regras no modo regulador (`ServicoSimulacao.comparar` usa as mesmas sementes em todas as regras).

# 10. O que não seguimos, e por quê

| Ponto | Situação | Motivo |
|---|---|---|
| `ServidorWeb.rotear` é uma sequência de `if` | poderia ser uma tabela de rotas ou um framework | são sete rotas; um framework (Spring) traria muito mais código e configuração do que o problema pede |
| `double` para dinheiro, e não `BigDecimal` | erro de arredondamento possível | o simulador de referência (Python/numpy) usa ponto flutuante; com as mesmas contas os dois lados fecham com a mesma tolerância. Valores em reais só existem na tela |
| Contadores do mês como campos de `Grupo` (`sorteiosDoMes`...) | estado temporário dentro da entidade | simplifica a passagem de dados entre os passos privados da assembleia; são zerados no início de cada assembleia e nunca expostos |
| `Professor`, `Distribuicoes` e `Momentos` com métodos estáticos | não são objetos | são cálculos sem estado; um objeto só serviria para ser instanciado e descartado |
| Persistência em memória | as partidas somem se o servidor reiniciar | para um jogo de uma sessão basta; trocar por banco é escrever outro adaptador da porta `RepositorioPartida` |
