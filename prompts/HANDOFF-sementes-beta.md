# Prompt de abertura — testes finais: sementes dos agentes e intensidade β do peso da espera

*Colar inteiro como primeira mensagem do chat novo, dentro do Projeto "TCC - Consórcio".*

---

Vamos fazer os testes finais do TCC sobre a robustez de H5 e, se o resultado pedir, rever a 7.6, o cap. 8, a conclusão e a apresentação. Antes de qualquer coisa, leia `ESTADO.md` (§1, §4 das entradas [TCC] mais recentes, §5 itens 42–45, §6), `CONTEXT.md` (§3 hipóteses e §5 notação: $M_3$, $M_4$, $\beta$), `text/07-6-lance-adaptado.md`, `text/08-1-implicacoes.md`, `text/08-3-ameacas.md` e `text/09-conclusao.md`. Diga em duas linhas onde estamos e siga. Valem todas as regras do `CLAUDE.md`: nenhum número no texto sem célula em `results/`, nenhuma decisão fora do log de `ESTADO.md` §4 registrada **antes** de rodar, nada inventado, testes que falham corrigem o código, `make docx` para o .docx, sem datas no texto da monografia.

## Onde estamos (resumo; a fonte é o ESTADO)

- **H4 rejeitada.** Com agentes de Q-learning retreinados sob cada desenho, $M_3^{rs}(0{,}05)$ (preço uniforme + lance mínimo de 5% + sorteio obrigatório da sobra) mantém o ganho de bem-estar $\mathcal{W}$, mas piora a dispersão da espera $\mathcal{E}$ com o IC inteiro do lado ruim.
- **H5 (exploratória, formulada depois de H4).** Família de 8 variantes registrada antes do treino; escolha no conjunto A, teste no conjunto B. Escolhido $M_4$ = `M3x_p0.05_b0.25_s1` = $M_3^{rs}(0{,}05)$ com o sorteio das ativas ponderado por $(1+a_{i,t})^{\beta}$, $\beta=0{,}25$.
- **Conjunto B, semente de treino 0:** $M_4$ domina $M_0$ ($\mathcal{W}$ +0,81; $\mathcal{E}$ −0,93; $\mathcal{S}$ −1,33; $\mathcal{R}$ IC cruza zero). Também domina com a política calibrada (9 de 10 sorteios de $\Theta$) e sob $F_\theta$ Gamma.
- **Semente de treino 1:** $M_4$ **não** domina ($\mathcal{W}$ +2,46; $\mathcal{E}$ +2,17 desfavorável; $\mathcal{S}$ +0,96 desfavorável). $\beta = 1$ (`M3x_p0.05_b1_s1`) não piora nada nas duas sementes, mas o ganho de $\mathcal{W}$ some (semente 0: −0,16 em A; semente 1 em B: +0,06, IC cruza zero) e só $\mathcal{R}$ melhora.
- Arquivos: `results/agentes/h5_relativas_B.csv`, `h5_relativas_B_s1.csv`, `h5_diferencas_B*.csv`, `h5_metricas_B_s1_b025.csv`, tabelas `Q_<mec>_s<k>_t2.npy`, logs `treino_<mec>_s<k>_t2.csv`; resumo de robustez em `results/h5_politica/h5_robustez_resumo.csv`.
- Leitura atual no texto (7.6, 8.x, 9): preço uniforme é firme (bem-estar e estabilidade); peso da espera é **direção**, não prescrição; existe uma fronteira bem-estar × igualdade, e $\beta=1$ é um ponto onde nada piora mas nada se ganha em $\mathcal{W}$.

## As duas perguntas

1. **Mais sementes.** Com 2 sementes, a dominância de $M_4$ é 1 de 2. Quanto ela vale com mais sementes de treino? E a rejeição de H4 ($M_2$ e $M_3^{rs}(0{,}05)$ sob agentes) se mantém com mais sementes? (Hoje $M_2$ e $M_3$ têm uma semente só sob agentes, e isso está declarado como limitação.)
2. **β intermediário.** Entre $\beta = 0{,}25$ (ganha $\mathcal{W}$, instável em $\mathcal{E}$) e $\beta = 1$ (estável, sem ganho de $\mathcal{W}$), existe intensidade que domine $M_0$ de forma estável entre sementes?

## Protocolo — registrar em `ESTADO.md` §4 ANTES de rodar

Escreva a entrada [TCC] com o protocolo abaixo (ajustado ao que você verificar no código), **declarando que é posterior ao resultado da semente 1** e que a pergunta sobre β nasce de ter visto as duas pontas. Não rode nada antes de a entrada estar gravada no disco.

**Grade e sementes (fixar antes):**
- Variantes: $\beta \in \{0{,}25;\ 0{,}5;\ 0{,}75;\ 1\}$ → `M3x_p0.05_b0.25_s1`, `M3x_p0.05_b0.5_s1`, `M3x_p0.05_b0.75_s1`, `M3x_p0.05_b1_s1`. Conferir que `resolve()` em `src/sim/regras.py` aceita b0.5 e b0.75 pelo nome (o parser de `M3x` é genérico); acrescentar teste em `tests/` se precisar.
- Sementes de treino: 0 a 4 (cinco). As 0 e 1 já existem para algumas variantes; reaproveitar o que existe, treinar o resto. $M_0$ precisa de tabela por semente (`Q_M0_s<k>_t2.npy`) antes de aquecer as variantes.
- Comparadores de H4 nas mesmas sementes: $M_2$ e $M_3^{rs}(0{,}05)$ (`M3rs_p0.05`), se o orçamento de tempo permitir (ver abaixo).

**Escolha e teste (evitar escolher β no mesmo dado em que se testa):**
- Escolha no **conjunto A**: para cada β, contar em quantas das 5 sementes a variante domina $M_0$ pela regra do IC (nenhum critério com IC inteiro desfavorável, ao menos um com IC inteiro favorável). Escolhido: o β com mais sementes dominando; empate → maior média de $\mathcal{W}$ entre as sementes.
- Teste no **conjunto B** com as mesmas políticas treinadas: o escolhido "sustenta" se dominar $M_0$ em **pelo menos 4 de 5 sementes** (limiar análogo aos 8 de 10 da robustez de $\Theta$). Relatar as 4 variantes nas 5 sementes no B, todas, como tabela — não só a escolhida.
- Agregado complementar (descritivo, não decisório): diferença média entre sementes e o intervalo entre a pior e a melhor semente por critério.
- Regra para o texto, fixada antes:
  - se o escolhido sustenta no B → a conclusão passa de "direção" para "desenho robusto ao treino nesta grade", ainda exploratório (H5 posterior a H4);
  - se nenhum sustenta → a fronteira vira o resultado: descrever como $\mathcal{W}$ e $\mathcal{E}$ variam com β através das sementes; o peso da espera fica como direção;
  - $\beta=0{,}25$ ($M_4$) continua sendo o desenho escolhido pelo protocolo original; um β novo, se sustentar, entra como **$M_4(\beta)$ ou nome novo registrado em `CONTEXT.md` §5 antes de aparecer no texto**, nunca substituindo retroativamente o resultado de $M_4$.

**Orçamento de tempo (fixar antes):** medir o tempo de um treino (`treino_*.csv` ou cronometrar uma rodada). Se 5 sementes × 4 β + $M_0$ + comparadores de H4 não couberem, cortar **na ordem**: (1) comparadores de H4 para 3 sementes, (2) β = 0,75, (3) sementes para 0–2. O corte é decidido pelo tempo medido e registrado antes de ver resultado.

## Comandos (conferir no código antes; os scripts `run_h5c.sh` e `run_h5d.sh` são o modelo)

```
# M0 por semente (só as que faltam)
python3 -m src.analysis.agentes_rl treino --mecanismo M0 --semente K --tentativa 2
# variante aquecida pela tabela de M0 da mesma semente
python3 -m src.analysis.agentes_rl treino --mecanismo M3x_p0.05_b0.5_s1 --semente K --tentativa 2 --aquece results/agentes/Q_M0_sK_t2.npy
# avaliação (conjunto A para escolher, B para testar)
python3 -m src.analysis.agentes_rl h5 --conjunto A --semente K --mecs M3x_p0.05_b0.25_s1,M3x_p0.05_b0.5_s1,M3x_p0.05_b0.75_s1,M3x_p0.05_b1_s1
python3 -m src.analysis.agentes_rl h5 --conjunto B --semente K --mecs <mesma lista>
```

Cuidados:
- O `h5` grava `h5_metricas_{A|B}_s<K>.csv` e `h5_diferencas_...`; com mais de uma rodada na mesma semente ele **sobrescreve** (foi preciso renomear para `_b025` antes). Ajustar o código para incluir as variantes no nome do arquivo, ou gravar por variante, em vez de renomear à mão.
- Verificar se o `h4` aceita `--semente`; se não, generalizar como foi feito no `h5`.
- Paralelizar sementes em processos separados (`&` + `wait`), como nos scripts; acompanhar `treino_*.csv` para convergência (critério: ação gulosa estável em ≥ 0,95 da massa, só depois de ε no piso). Semente que não convergir é relatada e excluída da contagem, sem retreinar com outro critério.
- Rodar `pytest` antes e depois de mexer em `regras.py` ou `agentes_rl.py`.

**Onde rodar:** precisa do repositório com `data/raw/bacen/` (commitado) e do painel processado (`make` ou o pipeline). Se houver `device_bash` no computador do Pedro, rodar lá em `C:\Users\anton\Documents\tcc-consorcio`; senão, clonar `antonioffassini/projetos-consorcio` no container, gerar `data/processed/` e rodar aqui, devolvendo `results/agentes/` ao disco ao fim. Os PDFs de `refs/pdfs/` não estão no git (só no disco).

## Depois de rodar

1. Registrar no `ESTADO.md`: §5 achado com os números e arquivos; §2/§3 status; §1, §6, §7 no fim.
2. Texto — só o que o resultado mudar, voz impessoal, sem datas, sem antecipar resultado na Introdução:
   - `07-6`: nova subseção depois de "Verificações depois do teste" com a tabela das 4 variantes × 5 sementes no B (e A, se couber), e a figura nova se ajudar (estender `src/analysis/figuras.py`: β no eixo x, $\mathcal{W}$ e $\mathcal{E}$ com a faixa entre sementes). Se os comparadores de H4 rodaram, atualizar a parte de H4 e a limitação "uma semente".
   - `08-1`, `08-2` (fronteira bem-estar × igualdade), `08-3` (busca depois do resultado; número de sementes), `09-conclusao` (o parágrafo de H5 e a mensagem final).
   - `10-apendice-b-decisoes.md`: uma linha na fase 6 para esse protocolo, marcada **depois** (posterior à semente 1).
   - `CONTEXT.md` §5 se surgir notação nova.
3. `python scripts/audit.py`, `make docx`, conferir o .docx.
4. Apresentação (Slides, https://claude.ai/artifact/Cnvx8t1qmNKywDEDFwRL4P): atualizar os slides `semente`, `h4h5img`, `origens` e `sintese` com o resultado; gerador local era `gen2.py` (não existe no chat novo — editar os arquivos do artefato via `list_files`/`read_file`/`publish_files`, patch). Regerar o PDF em `apresentacoes\`.
5. Commit: listar os arquivos para o Pedro, ou commitar se houver shell, prefixo `[TCC]`, nunca `data/processed/`.

## Postura

Discordar se o desenho de teste estiver fraco. Não procurar a semente ou o β que "dá certo": a pergunta é se há estabilidade, e "não há" é resposta válida e publicável. Qualquer reabertura de critério depois de ver o número vai para o log como tal.
