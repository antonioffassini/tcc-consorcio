---
secao: 5.2
titulo: Pipeline de extração e consolidação
status: rascunho
responsavel:
insumos:
  - src/pipeline
  - src/pipeline/README.md
  - tests/test_paineis.py, tests/test_unidades.py
  - ESTADO.md §5 itens 6, 14 a 17
fontes:
  - results/qualidade_dados.csv
excecoes:
  - 285
  - 381
  - 525
  - 3.679
paginas_alvo: 4
---

# Pipeline de extração e consolidação

Os arquivos do Bacen chegam como zips mensais e trimestrais, em CSV com separador ponto e vírgula, decimal com vírgula e codificação Latin-1. O pipeline (`src/pipeline/`) lê esses arquivos sem nunca alterá-los, aplica regras de validade explícitas, gera os dois painéis do trabalho e um relatório de qualidade em formato longo (`results/qualidade_dados.csv`). Esta seção descreve as decisões de tratamento, porque cada uma delas muda algum número dos capítulos seguintes.

## Leitura e validação

O leiaute dos arquivos mudou em março de 2017, com a adoção do dicionário de campos ainda vigente; as séries anteriores, que seguem a codificação da Carta Circular n. 3.679/2014, não são lidas. A partir daí, o pipeline confere o cabeçalho de cada arquivo contra o dicionário. Nenhum arquivo teve cabeçalho divergente, nem antes nem depois da mudança da remessa promovida pela Instrução Normativa BCB n. 525/2024 (`results/qualidade_dados.csv`, escopo `leiaute`). Também não falta nenhum arquivo mensal nem trimestral no período.

As regras de validade descartam linhas com contagem nula ou negativa, chave nula, segmento diferente de imóveis ou data-base diferente da do arquivo. Nenhuma linha caiu nessas regras em todo o período; o relatório registra, por arquivo, linhas lidas, células nulas, duplicatas por chave e linhas aproveitadas, e não há duplicata em nenhum dos dois painéis.

Como teste de quebra de série que a validação de cabeçalho não pegaria, o pipeline mede a continuidade dos grupos: a fração dos grupos presentes num mês que também estavam presentes no mês anterior. A medida cai quando entram muitos grupos novos ou quando grupos voltam depois de um mês ausente. No regime posterior à Resolução BCB n. 285/2023, ela fica entre 0,97 e 0,99 na maior parte dos meses, sem degrau no fim de 2024, quando a remessa mudou. Há três quedas isoladas: para 0,8521 em maio de 2025 e para cerca de 0,936 em novembro de 2025 e em maio de 2026. A última coincide com a volta, em maio de 2026, de uma administradora que quase desaparecera da remessa de abril; o padrão aponta para remessas incompletas, e não para mudança de leiaute (`results/qualidade_dados.csv`).

## Os dois painéis

**Painel A — grupo e mês.** Chave (administradora, grupo, data-base), segmento de imóveis, a partir de julho de 2024. As cotas ativas são a soma das ativas em dia com as inadimplentes, contempladas ou não, que é a mesma soma que o Bacen usa para ponderar. A taxa de contemplação do grupo no mês é o número de cotas contempladas dividido pelas ativas. O fluxo de exclusões sai da diferença do estoque de excluídas entre meses consecutivos do mesmo grupo. Essa diferença é negativa em parte dos grupos e meses, o que ocorre quando uma cota excluída é recolocada; o painel guarda a diferença bruta e uma versão truncada em zero, e sinaliza os 2.488 casos de diferença negativa. A diferença fica vazia em 1.401 observações cujo mês anterior falta.

**Painel B — administradora e trimestre.** Chave (administradora, data-base), com as UFs somadas. Traz as cotas ativas contempladas no trimestre por lance e por sorteio, a fração de lance e os excluídos contemplados. O regime posterior à Resolução começa em setembro de 2024, primeiro trimestre inteiro sob a nova norma.
