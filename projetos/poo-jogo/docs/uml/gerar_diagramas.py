"""Gera os diagramas UML do projeto (classes e casos de uso) com o Graphviz.

As classes, atributos e métodos listados aqui foram tirados de src/main/java; se o código
mudar, atualize este arquivo e rode de novo:

    python docs/uml/gerar_diagramas.py      (precisa do Graphviz: comando "dot" no PATH)

Saída: classes-dominio.svg/.png, classes-camadas.svg/.png, casos-de-uso.svg/.png
"""
import html
import os
import subprocess

AQUI = os.path.dirname(os.path.abspath(__file__))
FONTE = "DejaVu Sans"


# ------------------------------------------------------------------ classes

def classe(nome, estereotipo="", atributos=(), metodos=(), abstrata=False, interface=False, cor="#FFFFFF"):
    """Nó no formato UML: nome, atributos e métodos em três compartimentos."""
    linhas = []
    titulo = html.escape(nome)
    if abstrata:
        titulo = "<I>" + titulo + "</I>"
    cab = ""
    if interface:
        cab += "«interface»<BR/>"
    if estereotipo:
        cab += "«" + html.escape(estereotipo) + "»<BR/>"
    cab = f'<FONT POINT-SIZE="9">{cab}</FONT>' if cab else ""
    linhas.append(f'<TR><TD BGCOLOR="{cor}">{cab}<B>{titulo}</B></TD></TR>')
    if atributos or not interface:
        corpo = "<BR ALIGN=\"LEFT\"/>".join(html.escape(a) for a in atributos)
        linhas.append(f'<TR><TD ALIGN="LEFT" BALIGN="LEFT">{corpo}{"<BR ALIGN=\"LEFT\"/>" if atributos else " "}</TD></TR>')
    if metodos:
        corpo = "<BR ALIGN=\"LEFT\"/>".join(html.escape(m) for m in metodos)
        linhas.append(f'<TR><TD ALIGN="LEFT" BALIGN="LEFT">{corpo}<BR ALIGN="LEFT"/></TD></TR>')
    tabela = '<<TABLE BORDER="0" CELLBORDER="1" CELLSPACING="0" CELLPADDING="4">' + "".join(linhas) + "</TABLE>>"
    return f'"{nome}" [shape=plain label={tabela}];'


HERANCA = 'arrowhead=empty'
REALIZA = 'arrowhead=empty style=dashed'
COMPOSICAO = 'dir=back arrowtail=diamond'
AGREGACAO = 'dir=back arrowtail=odiamond'
ASSOCIACAO = 'arrowhead=vee'
DEPENDE = 'arrowhead=vee style=dashed'


def aresta(origem, destino, tipo, rotulo=""):
    r = f' label="{rotulo}"' if rotulo else ""
    return f'"{origem}" -> "{destino}" [{tipo}{r} fontsize=9];'


def pacote(nome, rotulo, nos, cor="#F7F7F2"):
    return (f'subgraph "cluster_{nome}" {{ label="{rotulo}"; style="rounded,filled"; fillcolor="{cor}"; '
            f'color="#999999"; fontsize=11; fontname="{FONTE}";\n' + "\n".join(nos) + "\n}")


def grafo(nome, corpo, direcao="TB", extra=""):
    return (f'digraph "{nome}" {{\n rankdir={direcao}; newrank=true; compound=true; nodesep=0.35; ranksep=0.55;\n'
            f' node [fontname="{FONTE}" fontsize=10]; edge [fontname="{FONTE}" color="#444444"];\n'
            f' {extra}\n' + "\n".join(corpo) + "\n}\n")


AMARELO = "#FFF4D6"
VERDE = "#E3F1EA"
AZUL = "#E4ECF7"
CINZA = "#EEEEEE"


def diagrama_dominio():
    grupo = pacote("grupo", "dominio.grupo", [
        classe("Grupo", "raiz do agregado", [
            "- codigo : String", "- assembleiasRealizadas : int", "- encerrado : boolean"], [
            "+ constituir(codigo, cfg, regra, exclusao, rng) : Grupo  {static}",
            "+ realizarAssembleia(politica : PoliticaLance, rng) : ResultadoAssembleia",
            "+ encerrar() : List<EventoDominio>",
            "+ trocarRegra(nova : RegraContemplacao)",
            "+ vagasComVinculo() : int", "+ conservacaoFecha() : boolean",
            "- arrecadar()  - sortear()  - apurarLances()",
            "- sortearSobra()  - cobrarEExcluir()  - recolocar()"], cor=AMARELO),
        classe("Cota", "entidade", [
            "- numero : NumeroCota", "- perfil : Perfil", "- situacao : SituacaoCota",
            "- devedor : Valor", "- pago : Valor", "- parcela : Valor",
            "- assembleiaDeEntrada : int", "- assembleiaDeContemplacao : int"], [
            "~ pagarParcela() : Valor", "~ contemplarPorSorteio(a : int)",
            "~ contemplarPorLance(a : int, usado : Lance)", "~ restituirPorSorteio(a : int)",
            "~ deixarDePagar(a : int)", "~ excluir(a : int)", "~ restituirNoEncerramento(a : int)",
            "+ foiContemplada() : boolean", "+ espera() : int"], cor=AMARELO),
        classe("Fundo", "entidade interna", [
            "- saldo : Valor", "- entradas : Valor", "- saidas : Valor"], [
            "~ creditar(v : Valor)", "~ debitar(v : Valor)",
            "+ cobre(v : Valor) : boolean", "+ conservacaoFecha() : boolean"], cor=AMARELO),
        classe("SituacaoCota", "State", [], [
            "+ nome() : String  {abstract}", "+ pagaParcela() : boolean",
            "+ concorreComoAtiva() : boolean", "+ concorreComoExcluida() : boolean",
            "+ podeDarLance() : boolean", "+ podeSerExcluida() : boolean",
            "+ emAtraso() : boolean", "+ ocupaVaga() : boolean",
            "+ custoDeContemplacao(c : Cota) : Valor"], abstrata=True),
        classe("NaoContemplada"), classe("Inadimplente"), classe("Contemplada"),
        classe("Excluida"), classe("Restituida"),
        classe("ConfiguracaoGrupo", "objeto de valor", [
            "- cotas : int", "- prazo : int", "- vagasSorteio : double",
            "- recolocacao : double", "- atrasoParaExclusao : int",
            "- tetoEmbutido : double", "- sorteioDaSobra : boolean", "- (mais 15 parâmetros)"], [
            "+ criarPoliticaDeExclusao() : PoliticaExclusao",
            "+ criarPoliticaDeLanceDosBots() : PoliticaLance"]),
        classe("ConstrutorDeConfiguracao", "Builder", [], [
            "+ cotas(n) / prazo(t) / riscoPorIdade(...) / ...", "+ construir() : ConfiguracaoGrupo"]),
        classe("ResultadoAssembleia", "objeto de valor", [
            "- assembleia : int", "- contemplacoesPorSorteio : int", "- contemplacoesPorLance : int",
            "- restituicoes : int", "- saldo : Valor", "- menorLanceVencedor : Valor",
            "- saldoAntesDoLance : Valor", "- eventos : List<EventoDominio>", "- ofertas : List<OfertaApurada>"],
            ["+ getMaiorLancePerdedor() : Valor"]),
        classe("OfertaApurada", "objeto de valor", ["- cota : NumeroCota", "- ofertado : Lance", "- venceu : boolean"],
               ["+ total() : double"]),
    ])
    valor = pacote("valor", "dominio.valor", [
        classe("Valor", "objeto de valor", ["- fracao : double", "+ EPS, ZERO, CREDITO  {static}"],
               ["+ mais(v) / menos(v) / vezes(f) : Valor", "+ positivo() : boolean", "+ emReais(carta) : double"]),
        classe("NumeroCota", "objeto de valor", ["- numero : int"]),
        classe("Perfil", "objeto de valor", ["- urgencia : double", "- liquidez : double"]),
        classe("Lance", "objeto de valor", ["- livre : Valor", "- embutido : Valor"], ["+ total() : double"]),
    ], cor="#FAFAFA")
    assembleia = pacote("assembleia", "dominio.assembleia", [
        classe("RegraContemplacao", "", ["- nome : String", "- sorteioDaSobraObrigatorio : boolean"],
               ["+ descricaoTecnica() : String"], cor=VERDE),
        classe("RegraSorteio", "Strategy", [], ["+ sortear(elegiveis, a, rng) : Cota"], interface=True, cor=VERDE),
        classe("RegraLance", "Strategy", [], ["+ apurar(saldo : Valor, ofertas) : List<Vencedor>"],
               interface=True, cor=VERDE),
        classe("SorteioUniforme"),
        classe("SorteioPonderado", "", ["- pesoDaExcluida : double", "- beta : double"],
               ["+ peso(c : Cota, a : int) : double"]),
        classe("LancePayAsBid", "", ["- lanceMinimo : double"]),
        classe("LancePrecoUniforme", "", ["- lanceMinimo : double"]),
        classe("OfertaDeLance", "objeto de valor", ["- cota : Cota", "- lance : Lance"]),
        classe("Vencedor", "objeto de valor", ["- cota : Cota", "- ofertado : Lance", "- usado : Lance"]),
        classe("CatalogoDeRegras", "Factory", [], ["+ m0() ... m4() : RegraContemplacao  {static}",
                                                   "+ porNome(n) : RegraContemplacao  {static}"]),
    ], cor="#F2F8F4")
    comportamento = pacote("comportamento", "dominio.comportamento e dominio.cobranca", [
        classe("PoliticaLance", "Strategy", [], ["+ ofertar(c : Cota, a, prazo) : Lance"], interface=True, cor=AZUL),
        classe("PoliticaParametrica", "", ["- phi0, phi1, phi2 : double", "- tetoEmbutido : double"]),
        classe("DecisaoJogador", "", ["- cotaDoJogador : NumeroCota", "- lanceDaVez : Lance"],
               ["+ definirLance(l : Lance)"]),
        classe("PoliticaExclusao", "Strategy", [], ["+ deixaDePagar(c, a, prazo, rng) : boolean"],
               interface=True, cor=AZUL),
        classe("RiscoConstante", "", ["- h : double"]),
        classe("RiscoPorIdade", "", ["- cortes : double[]", "- taxas : double[]"], ["+ risco(a, prazo) : double"]),
        classe("ExclusaoProtegendoCota", "", ["- protegida : NumeroCota"]),
    ], cor="#F3F6FB")
    evento = pacote("evento", "dominio.evento", [
        classe("EventoDominio", "", [], ["+ getAssembleia() : int", "+ descricao() : String"], interface=True),
        classe("CotaContemplada", "", ["- canal : Canal", "- finalidade : Finalidade", "- lance : Lance"]),
        classe("CotaInadimplente"), classe("CotaExcluida"), classe("CotaRestituida"),
        classe("VagaRecolocada"), classe("AssembleiaRealizada"), classe("GrupoEncerrado"),
        classe("Canal", "enumeração", ["SORTEIO", "LANCE"]),
        classe("Finalidade", "enumeração", ["CREDITO", "RESTITUICAO"]),
    ], cor="#FAF6F0")
    aleatorio = pacote("aleatorio", "dominio.aleatorio", [
        classe("GeradorAleatorio", "porta de saída", [], [
            "+ proximoDouble() : double", "+ proximoInteiro(n) : int", "+ normalPadrao() : double"], interface=True),
        classe("FabricaDeGeradores", "", [], ["+ criar(semente : long) : GeradorAleatorio"], interface=True),
        classe("Distribuicoes", "", [], ["+ lognormal(rng, mu, sigma)  {static}", "+ beta(rng, a, b)  {static}"]),
    ], cor=CINZA)

    arestas = [
        aresta("Grupo", "Fundo", COMPOSICAO, "1"),
        aresta("Grupo", "Cota", COMPOSICAO, "N..*"),
        aresta("Grupo", "ConfiguracaoGrupo", ASSOCIACAO),
        aresta("Grupo", "RegraContemplacao", ASSOCIACAO, "regra"),
        aresta("Grupo", "PoliticaExclusao", ASSOCIACAO),
        aresta("Grupo", "PoliticaLance", DEPENDE, "usa"),
        aresta("Grupo", "ResultadoAssembleia", DEPENDE, "cria"),
        aresta("Grupo", "EventoDominio", DEPENDE, "cria"),
        aresta("Grupo", "GeradorAleatorio", DEPENDE, "usa"),
        aresta("ConstrutorDeConfiguracao", "ConfiguracaoGrupo", DEPENDE, "constrói"),
        aresta("Cota", "SituacaoCota", ASSOCIACAO, "situacao"),
        aresta("Cota", "NumeroCota", ASSOCIACAO), aresta("Cota", "Perfil", ASSOCIACAO),
        aresta("Cota", "Valor", ASSOCIACAO), aresta("Cota", "Lance", ASSOCIACAO, "lanceVencedor"),
        aresta("Fundo", "Valor", ASSOCIACAO),
        aresta("ResultadoAssembleia", "OfertaApurada", COMPOSICAO, "0..*"),
        aresta("OfertaApurada", "Lance", ASSOCIACAO),
    ]
    for estado in ["NaoContemplada", "Inadimplente", "Contemplada", "Excluida", "Restituida"]:
        arestas.append(aresta(estado, "SituacaoCota", HERANCA))
    arestas += [
        aresta("RegraContemplacao", "RegraSorteio", AGREGACAO, "1"),
        aresta("RegraContemplacao", "RegraLance", AGREGACAO, "1"),
        aresta("SorteioUniforme", "RegraSorteio", REALIZA), aresta("SorteioPonderado", "RegraSorteio", REALIZA),
        aresta("LancePayAsBid", "RegraLance", REALIZA), aresta("LancePrecoUniforme", "RegraLance", REALIZA),
        aresta("RegraLance", "OfertaDeLance", DEPENDE), aresta("RegraLance", "Vencedor", DEPENDE),
        aresta("CatalogoDeRegras", "RegraContemplacao", DEPENDE, "cria"),
        aresta("PoliticaParametrica", "PoliticaLance", REALIZA), aresta("DecisaoJogador", "PoliticaLance", REALIZA),
        aresta("DecisaoJogador", "PoliticaLance", AGREGACAO, "demaisCotas"),
        aresta("RiscoConstante", "PoliticaExclusao", REALIZA), aresta("RiscoPorIdade", "PoliticaExclusao", REALIZA),
        aresta("ExclusaoProtegendoCota", "PoliticaExclusao", REALIZA),
        aresta("ExclusaoProtegendoCota", "PoliticaExclusao", AGREGACAO, "demais"),
        aresta("CotaContemplada", "Canal", ASSOCIACAO), aresta("CotaContemplada", "Finalidade", ASSOCIACAO),
        aresta("FabricaDeGeradores", "GeradorAleatorio", DEPENDE, "cria"),
        aresta("Distribuicoes", "GeradorAleatorio", DEPENDE, "usa"),
    ]
    for ev in ["CotaContemplada", "CotaInadimplente", "CotaExcluida", "CotaRestituida",
               "VagaRecolocada", "AssembleiaRealizada", "GrupoEncerrado"]:
        arestas.append(aresta(ev, "EventoDominio", REALIZA))

    # Uma página só ficaria larga demais: divide em (1) agregado e objetos de valor e
    # (2) estratégias, eventos e aleatoriedade. Cada parte mostra, em cinza, as classes da
    # outra parte com que se liga.
    def stub(nome, interface=False):
        return classe(nome, "ver o outro diagrama", [], [], interface=interface, cor=CINZA)

    def filtra(nomes):
        return [a for a in arestas if a.split('"')[1] in nomes and a.split('"')[3] in nomes]

    parte1 = ["Grupo", "Cota", "Fundo", "SituacaoCota", "NaoContemplada", "Inadimplente", "Contemplada",
              "Excluida", "Restituida", "ConfiguracaoGrupo", "ConstrutorDeConfiguracao", "ResultadoAssembleia", "OfertaApurada",
              "Valor", "NumeroCota", "Perfil", "Lance",
              "RegraContemplacao", "PoliticaExclusao", "PoliticaLance", "EventoDominio", "GeradorAleatorio"]
    fronteira1 = pacote("fronteira1", "de outros pacotes do domínio", [
        stub("RegraContemplacao"), stub("PoliticaExclusao", True), stub("PoliticaLance", True),
        stub("EventoDominio", True), stub("GeradorAleatorio", True)], cor="#FFFFFF")
    d1 = grafo("classes-dominio-1", [grupo, valor, fronteira1] + filtra(parte1),
               extra='label="Diagrama de classes do núcleo (1/2) — agregado Grupo, estados da cota e objetos de valor"; '
                     'labelloc=t; fontsize=14;')

    parte2 = ["RegraContemplacao", "RegraSorteio", "RegraLance", "SorteioUniforme", "SorteioPonderado",
              "LancePayAsBid", "LancePrecoUniforme", "OfertaDeLance", "Vencedor", "CatalogoDeRegras",
              "PoliticaLance", "PoliticaParametrica", "DecisaoJogador", "PoliticaExclusao", "RiscoConstante",
              "RiscoPorIdade", "ExclusaoProtegendoCota", "EventoDominio", "CotaContemplada", "CotaInadimplente",
              "CotaExcluida", "CotaRestituida", "VagaRecolocada", "AssembleiaRealizada", "GrupoEncerrado",
              "Canal", "Finalidade", "GeradorAleatorio", "FabricaDeGeradores", "Distribuicoes"]
    d2 = grafo("classes-dominio-2", [assembleia, comportamento, evento, aleatorio] + filtra(parte2), direcao="LR",
               extra='label="Diagrama de classes do núcleo (2/2) — estratégias (Strategy), eventos e aleatoriedade. '
                     'Todas são usadas pelo Grupo (diagrama 1/2)"; labelloc=t; fontsize=14;')
    return d1, d2


def diagrama_camadas():
    adaptador = pacote("adaptador", "adaptador (entrada e saída)", [
        classe("ServidorWeb", "adaptador de entrada", [], ["+ iniciar(porta : int)", "- rotear(...) : Object"]),
        classe("VisaoDaPartida", "", [], ["~ de(p : Partida) : Map  {static}"]),
        classe("JogoNoTerminal", "adaptador de entrada", [], ["+ jogar()"]),
        classe("CliDocking", "adaptador de entrada", [], ["+ executar(args)", "+ rodar(entrada : Map, series) : Map"]),
        classe("RepositorioPartidaEmMemoria", "adaptador de saída", ["- partidas : Map<String, Partida>"]),
        classe("PublicadorNoLog", "adaptador de saída", ["- detalhado : boolean"]),
        classe("GeradorSplittable", "adaptador de saída", ["- random : SplittableRandom"],
               ["+ fabrica() : FabricaDeGeradores  {static}"]),
    ], cor="#F5F5F5")
    aplicacao = pacote("aplicacao", "aplicacao (casos de uso e portas)", [
        classe("IniciarPartida", "porta de entrada", [], ["+ iniciar(cenario, regra, semente) : Partida"], interface=True, cor=AZUL),
        classe("JogarAssembleia", "porta de entrada", [], ["+ jogar(id, livrePct, embutidoPct) : RodadaJogada"], interface=True, cor=AZUL),
        classe("TrocarRegra", "porta de entrada", [], ["+ trocarRegra(id, regra)"], interface=True, cor=AZUL),
        classe("ConsultarPartida", "porta de entrada", [], ["+ buscar(id) : Partida"], interface=True, cor=AZUL),
        classe("CompararRegras", "porta de entrada", [], ["+ comparar(cenario, replicas) : List<ComparacaoDeRegra>"], interface=True, cor=AZUL),
        classe("SimularGrupo", "porta de entrada", [], ["+ simular(entrada : Map, series) : Map"], interface=True, cor=AZUL),
        classe("RepositorioPartida", "porta de saída", [], ["+ salvar(p : Partida)", "+ buscar(id) : Partida"], interface=True, cor=AZUL),
        classe("PublicadorEventos", "porta de saída", [], ["+ publicar(e : EventoDominio)"], interface=True, cor=AZUL),
        classe("ServicoPartida", "", ["- repositorio", "- publicador", "- geradores"]),
        classe("ServicoSimulacao", "", ["- geradores : FabricaDeGeradores"]),
    ], cor="#F3F6FB")
    partida = pacote("partida", "partida (contexto do jogo)", [
        classe("Partida", "raiz do agregado", [
            "- caixa : double", "- aluguelMensal : double", "- aluguelPago : double",
            "- lancesPagos : double", "- creditoRecebido : double", "- estado : EstadoPartida"], [
            "+ comecar(id, cenario, cfg, regra, rng, rngImprevistos, baralho, semente)  {static}",
            "+ jogar(livre, embutido) : RodadaJogada", "+ esperar() : RodadaJogada",
            "+ trocarRegra(r)", "+ placar() : Placar", "+ reguaDeLances() : ReguaDeLances",
            "+ lanceLivreMaximo() : double", "- aplicar(i : Imprevisto)"], cor=AMARELO),
        classe("BaralhoDeImprevistos", "", ["+ CHANCE_POR_ASSEMBLEIA = 0,18  {static}"],
               ["+ padrao() : BaralhoDeImprevistos  {static}", "+ talvezSortear(rng) : Imprevisto"]),
        classe("Imprevisto", "objeto de valor", ["- titulo : String", "- licao : String", "- tipo : TipoDeImprevisto",
                                                  "- mesesDeSobra : double", "- reajusteDoAluguel : double"],
               ["+ efeitoNoCaixa(sobraMensal) : double"]),
        classe("TipoDeImprevisto", "enumeração", ["BOM", "RUIM", "ALERTA"]),
        classe("ReguaDeLances", "objeto de valor", ["- mediana : double", "- maximo : double", "- amostras : int"],
               ["+ avaliar(lanceTotal) : ChanceDeVencer"]),
        classe("ChanceDeVencer", "enumeração", ["SEM_DADOS", "BAIXA", "MEDIA", "ALTA"]),
        classe("Medalha", "enumeração", ["PACIENTE, CIRURGICO, NO_PRAZO,", "CARTA_CHEIA, RESILIENTE, POUPADOR"]),
        classe("Cenario", "objeto de valor", ["- personagem : String", "- valorDaCarta : double",
                                               "- caixaInicial : double", "- sobraMensal : double",
                                               "- aluguelMensal : double", "- prazoDeUrgencia : int"],
               ["+ catalogo() : List<Cenario>  {static}"]),
        classe("RodadaJogada", "objeto de valor", ["- lanceOfertado : Lance", "- contemplado : boolean",
                                                    "- dicas : List<String>", "- imprevisto : Imprevisto"]),
        classe("Placar", "objeto de valor", ["- pontos : int", "- veredito : String", "- medalhas : List<Medalha>"]),
        classe("Professor", "", [], ["~ comentar(...) : List<String>  {static}"]),
        classe("EstadoPartida", "enumeração", ["EM_ANDAMENTO", "CONTEMPLADO", "GRUPO_ENCERRADO"]),
    ], cor="#FFFBEF")
    pesquisa = pacote("pesquisa", "pesquisa (contexto do TCC)", [
        classe("Simulacao", "", [], ["+ rodar(cfg, regra, rng, semente, horizonte)  {static}"]),
        classe("ResultadoSimulacao", "", ["- séries mensais : int[], double[]"]),
        classe("Momentos", "", [], ["+ calcular(r, series) : Map  {static}", "+ agregar(linhas) : Map  {static}"]),
        classe("EsquemaDocking", "linguagem publicada", [], ["+ configuracaoDe(p : Map)  {static}",
                                                             "+ parametrosDe(cfg) : Map  {static}"]),
        classe("ComparacaoDeRegra", "", ["- esperaMedia : double", "- fracaoPorLance : double"]),
        classe("ParametrosDoTcc", "", [], ["+ configuracao(n, t) : ConfiguracaoGrupo  {static}"]),
    ], cor="#F2F8F4")
    nucleo = pacote("nucleo", "dominio (núcleo; detalhe no diagrama do domínio)", [
        classe("Grupo", "raiz do agregado"),
        classe("DecisaoJogador"),
        classe("GeradorAleatorio", "", [], [], interface=True),
        classe("FabricaDeGeradores", "", [], [], interface=True),
        classe("EventoDominio", "", [], [], interface=True),
    ], cor=CINZA)
    raiz = classe("Aplicacao", "raiz de composição", [], ["+ main(args : String[])  {static}"])

    arestas = [
        aresta("ServicoPartida", "IniciarPartida", REALIZA), aresta("ServicoPartida", "JogarAssembleia", REALIZA),
        aresta("ServicoPartida", "TrocarRegra", REALIZA), aresta("ServicoPartida", "ConsultarPartida", REALIZA),
        aresta("ServicoSimulacao", "CompararRegras", REALIZA), aresta("ServicoSimulacao", "SimularGrupo", REALIZA),
        aresta("ServicoPartida", "RepositorioPartida", ASSOCIACAO),
        aresta("ServicoPartida", "PublicadorEventos", ASSOCIACAO),
        aresta("ServicoPartida", "FabricaDeGeradores", ASSOCIACAO),
        aresta("ServicoSimulacao", "FabricaDeGeradores", ASSOCIACAO),
        aresta("RepositorioPartidaEmMemoria", "RepositorioPartida", REALIZA),
        aresta("PublicadorNoLog", "PublicadorEventos", REALIZA),
        aresta("GeradorSplittable", "GeradorAleatorio", REALIZA),
        aresta("ServidorWeb", "IniciarPartida", ASSOCIACAO), aresta("ServidorWeb", "JogarAssembleia", ASSOCIACAO),
        aresta("ServidorWeb", "TrocarRegra", ASSOCIACAO), aresta("ServidorWeb", "ConsultarPartida", ASSOCIACAO),
        aresta("ServidorWeb", "CompararRegras", ASSOCIACAO), aresta("ServidorWeb", "VisaoDaPartida", DEPENDE),
        aresta("JogoNoTerminal", "IniciarPartida", ASSOCIACAO), aresta("JogoNoTerminal", "JogarAssembleia", ASSOCIACAO),
        aresta("CliDocking", "SimularGrupo", ASSOCIACAO),
        aresta("Aplicacao", "ServidorWeb", DEPENDE, "monta"), aresta("Aplicacao", "JogoNoTerminal", DEPENDE, "monta"),
        aresta("Aplicacao", "CliDocking", DEPENDE, "monta"),
        aresta("Partida", "Grupo", COMPOSICAO, "1"), aresta("Partida", "DecisaoJogador", COMPOSICAO, "1"),
        aresta("Partida", "Cenario", ASSOCIACAO), aresta("Partida", "RodadaJogada", COMPOSICAO, "0..*"),
        aresta("Partida", "EstadoPartida", ASSOCIACAO), aresta("Partida", "Placar", DEPENDE, "calcula"),
        aresta("Partida", "Professor", DEPENDE, "dicas"),
        aresta("Partida", "BaralhoDeImprevistos", ASSOCIACAO),
        aresta("BaralhoDeImprevistos", "Imprevisto", AGREGACAO, "11"),
        aresta("Imprevisto", "TipoDeImprevisto", ASSOCIACAO),
        aresta("RodadaJogada", "Imprevisto", ASSOCIACAO, "0..1"),
        aresta("Partida", "ReguaDeLances", DEPENDE, "calcula"),
        aresta("ReguaDeLances", "ChanceDeVencer", DEPENDE),
        aresta("Placar", "Medalha", ASSOCIACAO, "0..*"),
        aresta("PublicadorEventos", "EventoDominio", DEPENDE),
        aresta("Simulacao", "Grupo", DEPENDE, "roda"), aresta("Simulacao", "ResultadoSimulacao", DEPENDE, "cria"),
        aresta("ServicoSimulacao", "Simulacao", DEPENDE), aresta("ServicoSimulacao", "Momentos", DEPENDE),
        aresta("ServicoSimulacao", "EsquemaDocking", DEPENDE), aresta("ServicoSimulacao", "ComparacaoDeRegra", DEPENDE),
        aresta("ServicoSimulacao", "ParametrosDoTcc", DEPENDE), aresta("ServicoPartida", "ParametrosDoTcc", DEPENDE),
        aresta("ServicoPartida", "Partida", DEPENDE),
    ]
    return grafo("classes-camadas", [raiz, adaptador, aplicacao, partida, pesquisa, nucleo] + arestas, direcao="LR",
                 extra='label="Diagrama de classes — camadas: adaptadores, aplicação, contextos Partida e Pesquisa"; '
                       'labelloc=t; fontsize=14;')


def diagrama_casos_de_uso():
    def ator(id_, nome):
        return (f'"{id_}" [shape=plain label=<<TABLE BORDER="0"><TR><TD><FONT POINT-SIZE="26">&#9786;</FONT></TD></TR>'
                f'<TR><TD>{html.escape(nome)}</TD></TR></TABLE>>];')

    def caso(id_, nome):
        return f'"{id_}" [shape=ellipse style=filled fillcolor="#E3F1EA" label="{nome}"];'

    casos = [
        caso("UC1", "Iniciar partida\\n(escolher personagem e regra)"),
        caso("UC2", "Jogar assembleia"),
        caso("UC2a", "Dar lance\\n(livre e/ou embutido)"),
        caso("UC2b", "Esperar o sorteio"),
        caso("UC3", "Receber dicas da rodada"),
        caso("UC3b", "Ver o ranking dos lances"),
        caso("UC3c", "Receber carta de imprevisto"),
        caso("UC2c", "Consultar o termômetro do lance"),
        caso("UC4", "Ver placar final"),
        caso("UC5", "Consultar a partida"),
        caso("UC6", "Trocar a regra do grupo"),
        caso("UC7", "Comparar regras M0 a M4\\n(modo regulador)"),
        caso("UC8", "Simular grupo para docking\\n(JSON docking-1)"),
    ]
    sistema = ('subgraph cluster_sistema { label="Consórcio: espera ou lance?"; style=rounded; color="#555555"; '
               f'fontname="{FONTE}"; fontsize=13;\n' + "\n".join(casos) + "\n}")
    atores = [
        ator("Jogador", "Jogador (estuda ou vai entrar\nnum consórcio)".replace("\n", " ")),
        ator("Regulador", "Educador / regulador"),
        ator("Pesquisador", "Pesquisador (motor do TCC)"),
    ]
    linhas = [
        '"Jogador" -> "UC1" [arrowhead=none];', '"Jogador" -> "UC2" [arrowhead=none];',
        '"Jogador" -> "UC5" [arrowhead=none];', '"Jogador" -> "UC6" [arrowhead=none];',
        '"Regulador" -> "UC7" [arrowhead=none];', '"Regulador" -> "UC6" [arrowhead=none];',
        '"Pesquisador" -> "UC8" [arrowhead=none];',
        '"UC2a" -> "UC2" [arrowhead=empty];', '"UC2b" -> "UC2" [arrowhead=empty];',
        '"UC2" -> "UC3" [style=dashed arrowhead=vee label="«include»" fontsize=9];',
        '"UC2" -> "UC3b" [style=dashed arrowhead=vee label="«include»" fontsize=9];',
        '"UC3c" -> "UC2" [style=dashed arrowhead=vee label="«extend»\\n(sorteio de 18%)" fontsize=9];',
        '"UC2c" -> "UC2a" [style=dashed arrowhead=vee label="«extend»" fontsize=9];',
        '"UC4" -> "UC2" [style=dashed arrowhead=vee label="«extend»\\n(quando contemplado)" fontsize=9];',
    ]
    return grafo("casos-de-uso", atores + [sistema] + linhas, direcao="LR",
                 extra='label="Diagrama de casos de uso"; labelloc=t; fontsize=14;')


def gerar(nome, fonte_dot):
    caminho_dot = os.path.join(AQUI, nome + ".dot")
    with open(caminho_dot, "w", encoding="utf-8") as f:
        f.write(fonte_dot)
    for formato in ("svg", "png"):
        extra = ["-Gdpi=130"] if formato == "png" else []
        subprocess.run(["dot", "-T" + formato] + extra + ["-o", os.path.join(AQUI, nome + "." + formato), caminho_dot],
                       check=True)
    print("gerado:", nome)


if __name__ == "__main__":
    parte1, parte2 = diagrama_dominio()
    gerar("classes-dominio-1", parte1)
    gerar("classes-dominio-2", parte2)
    gerar("classes-camadas", diagrama_camadas())
    gerar("casos-de-uso", diagrama_casos_de_uso())
