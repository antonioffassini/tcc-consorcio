# TCC: avaliação computacional do mecanismo de contemplação do consórcio

**Disciplina:** TCC, Engenharia de Computação, EPUSP · **Grupo:** Pedro F. Fassini, Antônio F. Fassini, Pedro Paulo T. Silveira · **Orientador:** Prof. Dr. Paulo Sergio Cugnasca
**Entrega:** semana de 30/11 a 04/12 (data exata a confirmar no calendário da EPUSP) · **Repositório:** `antonioffassini/tcc-consorcio`

## O que vamos fazer

Avaliar se a regra que decide quem recebe o crédito no consórcio (sorteio e depois lance, fixada pela Lei 11.795/2008 e pela Res. BCB 285/2023) é melhor ou pior que alternativas que a lei também permitiria. O problema é que o Bacen só publica totais: quantos foram contemplados, quantos por lance e quantos por sorteio. Quem deu lance, e de quanto, não aparece. Por isso o comportamento é inferido por um modelo:

1. **Medir:** painéis grupo × mês e administradora × trimestre a partir dos 236 arquivos do Bacen. *Feito.*
2. **Fatos:** os padrões que o modelo tem de reproduzir. A fração de lance é de 0,73 em média, mas vai de 0,13 a 0,97, e 94% dessa variação é entre administradoras. *Feito.*
3. **Modelar:** cada cota tem uma urgência e uma liquidez, e segue uma política de lance com poucos parâmetros. A regra de contemplação é uma peça trocável. *Especificado e no código; texto do cap. 4 a escrever.*
4. **Simular:** motor mês a mês (arrecadação → sorteio → lance → exclusão). *Protótipo da regra atual (M0) com 7 testes.*
5. **Verificar e calibrar:** casos de resposta conhecida; método de momentos simulados (SMM) sobre os momentos de calibração; teste da H2 nos momentos guardados. *Verificação feita; calibração a fazer.*
6. **Comparar:** M0 (vigente) × M1 (sorteio ponderado) × M2 (lance de preço uniforme), em bem-estar, dispersão do tempo de espera e estabilidade do fundo (H3). *A fazer.*
7. **Aprender (H1):** aprendizado por reforço. *Proposto reduzir a versão mínima ou trabalho futuro.*

## Como vamos fazer

- **Stack:** Python, pandas, NumPy e SciPy (SMM); pytest; texto em Markdown → pandoc → ABNT.
- **Regras do repositório (`CLAUDE.md`):** número no texto só com arquivo em `results/`; citação só com PDF em `refs/pdfs/`; decisão registrada no `ESTADO.md` na hora.
- **Partição de momentos**, decidida antes de qualquer ajuste:
  - calibração: fração média de lance, dispersão entre administradoras e taxa mensal de contemplação;
  - teste da H2: correlação com o tamanho do grupo e fração de meses sem contemplação.
  - Aceita por Pedro em 09/11; falta a confirmação dos coautores.
- **Sequência:** heterogeneidade por administradora → M1 e M2 → calibração → H2 → H3 → texto dos caps. 4 a 7 → caps. 3, 8 e 9 → revisão.
- **Bloqueios externos:**
  - os ~16 PDFs de artigos exigem o login USP, e sem eles o cap. 3 não fecha;
  - a data final e o cronograma ainda precisam ser confirmados pelos autores e pelo orientador.

## O que este projeto recebe dos outros

- **Do projeto de POO:** uma segunda implementação do motor, em Java, para *docking*, ou validação cruzada por replicação independente (seção 6.5). Se as duas implementações, rodadas com as mesmas sementes e parâmetros, derem as mesmas distribuições de momentos, o resultado não depende de bug de uma delas.
- **Do projeto de IA:** a classificação de reclamações reais sobre consórcio dá evidência qualitativa de onde o mecanismo machuca o consorciado (restituição, contemplação, lance). Isso alimenta a motivação (cap. 1) e as implicações (cap. 8). É sinergia temática, não de método.
- **Do seminário:** nada direto; a arquitetura hexagonal organiza o motor Java, não o código Python do TCC.
