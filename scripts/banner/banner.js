// Pôster A0 do TCC (PCS3860, 2026), v4: duas colunas, só os destaques.
// Gera poster.html; render.py produz o PDF. Figuras: results/figuras (as mesmas da monografia).
const fs = require("fs");
const katex = require("./node_modules/katex");
const K = (t, d = true) => katex.renderToString(t, { displayMode: d, throwOnError: true, output: "html" });
const KI = (t) => K(t, false);

const NAVY = "#14213D", BLUE = "#2557C7", ORANGE = "#C2551F", RULE = "#C9CED8", MUTE = "#555B66";

let nfig = 0, ntab = 0, nq = 0;
const fig = (src, cap, fonte = "elaborado pelos autores") =>
  `<figure><div class="cap">Figura ${++nfig} — ${cap}</div><img src="${src}"><div class="src">Fonte: ${fonte}.</div></figure>`;
const tab = (kind, cap, html, fonte = "elaborado pelos autores") =>
  `<figure><div class="cap">${kind === "q" ? "Quadro " + (++nq) : "Tabela " + (++ntab)} — ${cap}</div>${html}<div class="src">Fonte: ${fonte}.</div></figure>`;

// densidades dos tipos (mesma paleta das figuras da monografia)
function densidades() {
  const W = 440, H = 190, px = 40, py = 30;
  const ln = (x) => x <= 0 ? 0 : Math.exp(-Math.pow(Math.log(x) - Math.log(0.2), 2) / (2 * 0.25)) / (x * 0.5 * Math.sqrt(2 * Math.PI));
  const be = (u) => (u <= 0 || u >= 1) ? 0 : 30 * u * Math.pow(1 - u, 4);
  const plot = (f, xmax, ymax, ticks, lab, col) => {
    let p = ""; for (let i = 0; i <= 200; i++) { const x = xmax * i / 200; p += (i ? "L" : "M") + (px + (W - px - 10) * i / 200).toFixed(1) + " " + (H - py - (H - py - 26) * Math.min(f(x) / ymax, 1)).toFixed(1); }
    return `<svg viewBox="0 0 ${W} ${H}" width="100%"><path d="${p}" fill="none" stroke="${col}" stroke-width="3"/>
      <line x1="${px}" y1="${H - py}" x2="${W - 10}" y2="${H - py}" stroke="#000" stroke-width="1.2"/>
      ${ticks.map(t => `<line x1="${px + (W - px - 10) * t / xmax}" y1="${H - py}" x2="${px + (W - px - 10) * t / xmax}" y2="${H - py + 6}" stroke="#000"/><text x="${px + (W - px - 10) * t / xmax}" y="${H - 6}" font-size="17" text-anchor="middle" font-family="LMSans">${String(t).replace(".", ",")}</text>`).join("")}
      <text x="${px}" y="18" font-size="18" font-family="LMSans">${lab}</text></svg>`;
  };
  return `<div class="two">${plot(ln, 0.8, 4.2, [0, 0.2, 0.4, 0.6, 0.8], "densidade de θ (urgência)", BLUE)}${plot(u => be(u / 0.6) / 0.6, 0.6, 4.4, [0, 0.2, 0.4, 0.6], "densidade de λ (liquidez)", ORANGE)}</div>`;
}


const person = (x, y, c, sc = 1) => `<g transform="translate(${x} ${y}) scale(${sc})"><circle cx="0" cy="-30" r="11" fill="${c}"/><path d="M-17 4 Q-17 -15 0 -15 Q17 -15 17 4 Z" fill="${c}"/></g>`;

function fundo() {
  const W = 1480, F = "LMSans", G = "#8C93A1";
  let s = `<svg viewBox="0 0 ${W} 610" width="100%"><defs>
    <marker id="ah" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0 0 L10 5 L0 10 z" fill="${NAVY}"/></marker>
    <marker id="ab" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0 0 L10 5 L0 10 z" fill="${BLUE}"/></marker>
    <marker id="ag" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0 0 L10 5 L0 10 z" fill="${G}"/></marker></defs>`;
  const T = (x, y, t, o = {}) => `<text x="${x}" y="${y}" text-anchor="${o.a || "middle"}" font-family="${F}" font-size="${o.fs || 22}" ${o.b ? 'font-weight="bold"' : ""} fill="${o.c || "#222"}">${t}</text>`;
  // grupo de participantes
  s += `<rect x="10" y="10" width="380" height="440" fill="#F6F7FA" stroke="${NAVY}" stroke-width="2"/>` + T(200, 48, "Grupo de consórcio", { b: 1, fs: 25, c: NAVY });
  const cols = 6, rows = 5;
  for (let r = 0; r < rows; r++) for (let c = 0; c < cols; c++) {
    const k = r * cols + c, col = k < 7 ? BLUE : (k >= 26 ? G : NAVY);
    s += person(60 + c * 56, 120 + r * 66, col, 1);
  }
  s += `<rect x="30" y="470" width="18" height="18" fill="${NAVY}"/>` + T(56, 486, "ativas aguardando", { a: "start", fs: 20 }) +
       `<rect x="30" y="500" width="18" height="18" fill="${BLUE}"/>` + T(56, 516, "contempladas (seguem pagando)", { a: "start", fs: 20 }) +
       `<rect x="30" y="530" width="18" height="18" fill="${G}"/>` + T(56, 546, "excluídas (pararam de pagar)", { a: "start", fs: 20 });
  // fundo
  const fx = 560, fy = 110, fw = 300, fh = 250;
  s += `<rect x="${fx}" y="${fy}" width="${fw}" height="${fh}" fill="#fff" stroke="${NAVY}" stroke-width="3"/>
        <rect x="${fx}" y="${fy + 110}" width="${fw}" height="${fh - 110}" fill="#E3E8F3"/>` +
       T(fx + fw / 2, fy + 50, "Fundo comum", { b: 1, fs: 28, c: NAVY }) + T(fx + fw / 2, fy + 84, "saldo R da assembleia", { fs: 21 }) +
       T(fx + fw / 2, fy + 190, "R$", { b: 1, fs: 56, c: NAVY });
  // parcelas
  s += `<path d="M390 170 L${fx - 4} 170" stroke="${NAVY}" stroke-width="4" marker-end="url(#ah)"/>` + T(475, 156, "parcelas", { b: 1 }) + T(475, 202, "1/(prazo restante)", { fs: 19 });
  // saídas
  const outs = [["1", "Sorteio", "uma carta a uma cota ativa", NAVY, 62],
                ["2", "Excluídas", "restituição por sorteio, até o teto r̄", G, 182],
                ["3", "Lance", "cartas aos maiores lances, enquanto R cobre", BLUE, 302],
                ["4", "Sobra", "sorteio entre ativas ou próxima assembleia", NAVY, 422]];
  outs.forEach(([n, t, d, c, y]) => {
    const m = c === BLUE ? "ab" : c === G ? "ag" : "ah";
    s += `<path d="M${fx + fw} ${fy + fh / 2} C ${fx + fw + 90} ${fy + fh / 2}, ${fx + fw + 70} ${y}, 1020 ${y}" fill="none" stroke="${c}" stroke-width="3.5" marker-end="url(#${m})"/>
      <rect x="1024" y="${y - 52}" width="446" height="104" fill="#fff" stroke="${c}" stroke-width="2.5"/>
      <circle cx="1066" cy="${y}" r="24" fill="${c}"/>` + T(1066, y + 8, n, { b: 1, fs: 24, c: "#fff" }) +
      T(1104, y - 8, t, { a: "start", b: 1, fs: 25, c: NAVY }) + T(1104, y + 26, d, { a: "start", fs: 19.5 });
  });
  // lance volta ao fundo
  s += `<path d="M1024 337 C 960 420, 860 450, ${fx + fw / 2 + 60} ${fy + fh + 4}" fill="none" stroke="${BLUE}" stroke-width="3" stroke-dasharray="9 6" marker-end="url(#ab)"/>` +
       T(640, 410, "o lance antecipa parcelas: o dinheiro", { fs: 19.5, c: BLUE }) + T(640, 434, "volta ao fundo, menos a parte embutida", { fs: 19.5, c: BLUE });
  // carta de crédito
  s += `<path d="M1020 560 L410 560" stroke="${BLUE}" stroke-width="3" marker-end="url(#ab)"/>` +
       T(715, 548, "carta de crédito ao contemplado", { b: 1, c: BLUE }) + T(715, 594, "os números indicam a ordem fixa da assembleia", { fs: 19, c: MUTE });
  return s + `</svg>`;
}

function fluxo() {
  const W = 1480, F = "LMSans";
  const T = (x, y, t, o = {}) => `<text x="${x}" y="${y}" text-anchor="${o.a || "middle"}" font-family="${F}" font-size="${o.fs || 21}" ${o.b ? 'font-weight="bold"' : ""} fill="${o.c || "#222"}">${t}</text>`;
  const icons = {
    dados: (x, y) => `<ellipse cx="${x}" cy="${y - 22}" rx="28" ry="9" fill="none" stroke="${NAVY}" stroke-width="3"/><path d="M${x - 28} ${y - 22} v40 a28 9 0 0 0 56 0 v-40" fill="none" stroke="${NAVY}" stroke-width="3"/><path d="M${x - 28} ${y - 2} a28 9 0 0 0 56 0" fill="none" stroke="${NAVY}" stroke-width="3"/>`,
    modelo: (x, y) => `<text x="${x}" y="${y + 14}" text-anchor="middle" font-family="LMRoman" font-style="italic" font-size="46" fill="${NAVY}">f(θ)</text>`,
    sim: (x, y) => `<rect x="${x - 34}" y="${y - 32}" width="68" height="46" fill="none" stroke="${NAVY}" stroke-width="3"/><path d="M${x - 14} ${y + 14} v12 M${x + 14} ${y + 14} v12 M${x - 24} ${y + 26} h48" stroke="${NAVY}" stroke-width="3"/><text x="${x}" y="${y - 2}" text-anchor="middle" font-family="LMMono" font-size="20" fill="${NAVY}">&lt;/&gt;</text>`,
    lupa: (x, y) => `<circle cx="${x - 6}" cy="${y - 8}" r="21" fill="none" stroke="${NAVY}" stroke-width="4"/><path d="M${x + 9} ${y + 7} l18 18" stroke="${NAVY}" stroke-width="6" stroke-linecap="square"/>`,
    balanca: (x, y) => `<path d="M${x} ${y - 32} v54 M${x - 22} ${y + 22} h44 M${x - 34} ${y - 22} h68" stroke="${NAVY}" stroke-width="3"/><path d="M${x - 34} ${y - 22} l-14 26 h28 z M${x + 34} ${y - 22} l-14 26 h28 z" fill="none" stroke="${NAVY}" stroke-width="2.5"/>`,
    agente: (x, y) => `<path d="M${x - 26} ${y - 4} a26 26 0 1 1 8 19" fill="none" stroke="${NAVY}" stroke-width="3.5"/><path d="M${x - 30} ${y + 22} l12 -6 l-6 12 z" fill="${NAVY}"/><text x="${x + 1}" y="${y + 4}" text-anchor="middle" font-family="LMRoman" font-style="italic" font-size="28" fill="${NAVY}">Q</text>`,
  };
  const st = [["dados", "Dados do Bacen", ["painéis grupo × mês e", "administradora × trimestre"]],
              ["modelo", "Modelo", ["jogo dinâmico, tipos", "privados, política de lance"]],
              ["sim", "Simulador", ["assembleia a assembleia,", "verificado em casos exatos"]],
              ["lupa", "Calibrar e validar", ["momentos simulados;", "teste fora da amostra"]],
              ["balanca", "Comparar regras", ["M₀ a M₃ com o lance", "calibrado e mantido"]],
              ["agente", "Agentes", ["Q-learning reaprende", "o lance sob cada regra"]]];
  const bw = 222, gap = (W - 6 * bw) / 5, y0 = 40, bh = 230;
  let s = `<svg viewBox="0 0 ${W} 400" width="100%">`;
  st.forEach(([ic, t, d], i) => {
    const x = i * (bw + gap), hi = i >= 3;
    s += `<rect x="${x}" y="${y0}" width="${bw}" height="${bh}" fill="${hi ? "#EEF2FA" : "#fff"}" stroke="${hi ? BLUE : NAVY}" stroke-width="2.5"/>` +
      icons[ic](x + bw / 2, y0 + 62) + T(x + bw / 2, y0 + 136, t, { b: 1, fs: 23, c: NAVY }) +
      d.map((l, j) => T(x + bw / 2, y0 + 170 + j * 25, l, { fs: 18.5 })).join("");
    if (i < 5) s += `<path d="M${x + bw + 4} ${y0 + bh / 2} h${gap - 16}" stroke="${NAVY}" stroke-width="3"/><path d="M${x + bw + gap - 2} ${y0 + bh / 2} l-14 -8 v16 z" fill="${NAVY}"/>`;
  });
  const tag = (i, lab) => { const x = i * (bw + gap) + bw / 2; return `<path d="M${x} ${y0 + bh} v26" stroke="${BLUE}" stroke-width="2.5"/><rect x="${x - 74}" y="${y0 + bh + 26}" width="148" height="50" fill="${BLUE}"/>` + T(x, y0 + bh + 60, lab, { b: 1, fs: 25, c: "#fff" }); };
  s += tag(3, "H1") + tag(4, "H2") + tag(5, "H3 · H4");
  // chaves de fase
  const br = (i0, i1, lab) => { const xa = i0 * (bw + gap), xb = i1 * (bw + gap) + bw; return `<path d="M${xa} 352 v14 h${xb - xa} v-14" fill="none" stroke="${MUTE}" stroke-width="2"/>` + T((xa + xb) / 2, 392, lab, { fs: 20, c: MUTE }); };
  s += br(0, 2, "construir o laboratório") + br(3, 5, "responder às hipóteses");
  return s + `</svg>`;
}

function diagrama() {
  const W = 1480, F = "LMSans";
  const box = (x, y, w, h, t, d, col, fill = "#fff") => `<rect x="${x}" y="${y}" width="${w}" height="${h}" fill="${fill}" stroke="${col}" stroke-width="2.5"/>
    <text x="${x + w / 2}" y="${y + 40}" text-anchor="middle" font-family="${F}" font-weight="bold" font-size="25" fill="${NAVY}">${t}</text>
    ${d.map((l, j) => `<text x="${x + w / 2}" y="${y + 74 + j * 26}" text-anchor="middle" font-family="${F}" font-size="21" fill="#222">${l}</text>`).join("")}`;
  const arr = (x1, y, x2) => `<line x1="${x1}" y1="${y}" x2="${x2 - 10}" y2="${y}" stroke="${NAVY}" stroke-width="2.5"/><path d="M${x2} ${y} l-14 -8 v16 z" fill="${NAVY}"/>`;
  const steps = [["1. Arrecadação", ["parcelas das cotas", "entram no fundo R"], NAVY],
                 ["2. Sorteio", ["uma cota ativa,", "se R ≥ 1 crédito"], NAVY],
                 ["3. Excluídas", ["sorteio para", "restituição, teto r̄"], NAVY],
                 ["4. Lance", ["maiores ofertas,", "enquanto R cobre"], BLUE],
                 ["5. Sobra", ["sorteio ou", "assembleia seguinte"], NAVY]];
  const bw = 250, gap = (W - 5 * bw) / 4;
  let s = `<svg viewBox="0 0 ${W} 900" width="100%">`;
  steps.forEach(([t, d, c], i) => { const x = i * (bw + gap); s += box(x, 10, bw, 140, t, d, c, i === 3 ? "#EEF2FA" : "#fff"); if (i < 4) s += arr(x + bw, 80, x + bw + gap); });
  // detalhe do lance
  const bx = 3 * (bw + gap) + bw / 2;
  s += `<path d="M${bx} 150 L${bx} 190 L${W / 2} 190 L${W / 2} 222" fill="none" stroke="${BLUE}" stroke-width="2.5" stroke-dasharray="8 6"/>`;
  s += `<rect x="0" y="222" width="${W}" height="670" fill="none" stroke="${BLUE}" stroke-width="2"/>
        <text x="${W / 2}" y="266" text-anchor="middle" font-family="${F}" font-weight="bold" font-size="27" fill="${NAVY}">O leilão do lance: o saldo cobre três cartas; as ofertas são ordenadas</text>`;
  const bids = [0.45, 0.40, 0.33, 0.27, 0.20, 0.14, 0.08], k = 3, ymax = 0.5;
  const panel = (ox, title, sub, uniform) => {
    const pw = 660, ph = 400, top = 380, base = top + ph, cw = pw / bids.length;
    const Y = (v) => base - ph * v / ymax;
    let p = `<text x="${ox + pw / 2}" y="${top - 64}" text-anchor="middle" font-family="${F}" font-weight="bold" font-size="25" fill="${NAVY}">${title}</text>
             <text x="${ox + pw / 2}" y="${top - 32}" text-anchor="middle" font-family="${F}" font-size="22" fill="#222">${sub}</text>
             <line x1="${ox}" y1="${base}" x2="${ox + pw}" y2="${base}" stroke="#000" stroke-width="1.5"/>`;
    const pu = bids[k];
    bids.forEach((b, i) => {
      const x = ox + i * cw + 12, w = cw - 24, win = i < k;
      if (!win) p += `<rect x="${x}" y="${Y(b)}" width="${w}" height="${base - Y(b)}" fill="#C9CED8"/>`;
      else if (!uniform) p += `<rect x="${x}" y="${Y(b)}" width="${w}" height="${base - Y(b)}" fill="${BLUE}"/>`;
      else p += `<rect x="${x}" y="${Y(b)}" width="${w}" height="${base - Y(b)}" fill="none" stroke="${BLUE}" stroke-width="2.5" stroke-dasharray="6 5"/><rect x="${x}" y="${Y(pu)}" width="${w}" height="${base - Y(pu)}" fill="${BLUE}"/>`;
      p += `<text x="${x + w / 2}" y="${Y(b) - 10}" text-anchor="middle" font-family="${F}" font-size="20" fill="#222">${b.toFixed(2).replace(".", ",")}</text>`;
    });
    if (uniform) p += `<line x1="${ox}" y1="${Y(pu)}" x2="${ox + pw}" y2="${Y(pu)}" stroke="${ORANGE}" stroke-width="2.5" stroke-dasharray="10 6"/>
      <text x="${ox + pw}" y="${Y(pu) - 12}" text-anchor="end" font-family="${F}" font-size="21" fill="${ORANGE}">preço = maior oferta recusada</text>`;
    p += `<text x="${ox + 1.5 * cw}" y="${base + 34}" text-anchor="middle" font-family="${F}" font-size="21" fill="${BLUE}">vencedores</text>
          <text x="${ox + 5 * cw}" y="${base + 34}" text-anchor="middle" font-family="${F}" font-size="21" fill="${MUTE}">esperam o sorteio</text>`;
    return p;
  };
  s += panel(50, "M₀ vigente: primeiro preço", "cada vencedor paga a própria oferta", false);
  s += panel(770, "M₂ e M₃: preço uniforme", "todos pagam a mesma tarifa, mais baixa", true);
  s += `<text x="${W / 2}" y="872" text-anchor="middle" font-family="${F}" font-size="21" fill="${MUTE}">Em azul, o que cada vencedor paga em fração do crédito. Pagando menos, sobra saldo no fundo; M₃ obriga a sorteá-lo.</text>`;
  return s + `</svg>`;
}

const S = (n, t) => `<h2><span class="n">${n}</span>${t}</h2>`;

const body = `
<header>
  <img class="logo" src="logo-poli.png">
  <div class="inst">
    <div class="pf">Projeto de Formatura – 2026</div>
    <div>PCS – Departamento de Engenharia de Computação e Sistemas Digitais</div>
    <div>Escola Politécnica da Universidade de São Paulo · <b>Engenharia de Computação</b></div>
  </div>
  <div class="dados">
    <div class="k">Base de dados</div>
    <div class="v">Banco Central do Brasil</div>
    <div>Consórcios: dados públicos por grupo e por administradora</div>
  </div>
</header>
<div class="titleblock">
  <h1>Avaliação computacional do mecanismo de contemplação do Sistema de Consórcios brasileiro</h1>
  <div class="tema"><b>Tema:</b> simulação multiagente calibrada nos dados públicos do Banco Central para comparar o sorteio e o lance vigentes com desenhos alternativos admissíveis sob a Lei n. 11.795/2008 e a Resolução BCB n. 285/2023.</div>
  <div class="people">
    <div><span class="k">Integrantes</span> Antônio Freitas Fassini · Pedro Freitas Fassini · Pedro Paulo Teles Silveira</div>
    <div><span class="k">Professor orientador</span> Prof. Dr. Paulo Sergio Cugnasca</div>
  </div>
</div>

<main>
<section class="col">
  ${S(1, "Introdução")}
  <p>No consórcio, um grupo paga parcelas a um fundo comum, e a cada assembleia o fundo entrega cartas de crédito por <b>sorteio</b> ou por <b>lance</b>, a oferta de antecipar parcelas. Essas regras, fixadas pela lei e pelo Banco Central, nunca foram avaliadas contra desenhos alternativos.</p>
  <blockquote><b>Pergunta de pesquisa.</b> Em que medida o mecanismo de contemplação vigente é eficiente, sob critérios de bem-estar dos participantes e de estabilidade financeira do grupo, quando comparado a desenhos alternativos de alocação admissíveis sob a mesma regulação?</blockquote>
  ${tab("q", "Hipóteses e verificação", `<table>
   <tr><th></th><th>Hipótese</th><th>Verificação</th></tr>
   <tr><td><b>H1</b></td><td>O modelo, ajustado só com agregados públicos, reproduz estatísticas não usadas no ajuste</td><td>momentos reservados</td></tr>
   <tr><td><b>H2</b></td><td>Algum desenho admissível domina o vigente com o comportamento de lance mantido</td><td>comparação e robustez</td></tr>
   <tr><td><b>H3</b></td><td>A ordenação de H2 persiste quando o lance se adapta a cada regra</td><td>agentes treinados sob cada desenho</td></tr>
   <tr><td><b>H4</b></td><td><i>Exploratória:</i> existe desenho que domine o vigente também com o lance aprendido</td><td>busca guiada pelo diagnóstico de H3</td></tr>
  </table>`)}

  <figure><div class="cap">Figura ${++nfig} — Fluxo de trabalho e onde cada hipótese é testada</div>${fluxo()}<div class="src">Fonte: elaborado pelos autores.</div></figure>

  ${S(2, "O Sistema de Consórcios")}
  <p>Todo mês, as cotas pagam ao fundo, e o fundo entrega cartas de crédito numa ordem fixa.</p>
  <figure><div class="cap">Figura ${++nfig} — Como o dinheiro circula numa assembleia</div>${fundo()}<div class="src">Fonte: elaborado pelos autores.</div></figure>

  ${S(3, "Modelo")}
  <div class="box"><div class="bt">Política de lance</div>
  <div class="eq">${K(String.raw`b^*_{i,t}=\max\!\Big(0,\ \phi_0+\phi_1\,\theta_i+\phi_2\,\tfrac{T-t}{T}\Big),\qquad b_{i,t}=\min\!\big(b^*_{i,t},\ \lambda_i+\bar b^{e}\big)`)}</div>
  <p>O lance desejado cresce com a urgência ${KI(String.raw`\theta_i`)} do participante e com a proximidade do fim do grupo; o lance efetivo é limitado pela liquidez própria ${KI(String.raw`\lambda_i`)} mais o teto do embutido ${KI(String.raw`\bar b^{e}=0{,}3`)}. ${KI(String.raw`\phi_0`)} e ${KI(String.raw`\phi_1`)} são calibrados nos dados; ${KI(String.raw`\phi_2=-0{,}1`)} é fixo.</p></div>
  <div class="box"><div class="bt">Bem-estar: a utilidade de cada cota</div>
  <div class="eq big">${K(String.raw`U_i=\underbrace{e^{-\theta_i w_i/12}\,(1-e_i)}_{\text{valor presente do crédito}}\;-\;\underbrace{\ell_i\big(1-e^{-\theta_i r_i/12}\big)}_{\text{custo do lance livre}}`)}</div>
  <p>${KI("w_i")}: espera até a contemplação; ${KI("e_i")} e ${KI(String.raw`\ell_i`)}: partes embutida e livre do lance; ${KI("r_i")}: prazo restante.</p></div>
  ${tab("q", "Critérios de comparação. Um desenho <b>domina</b> o vigente se melhora um critério sem piorar nenhum (IC de 95%)", `<table>
   <tr><th>Critério</th><th>Definição</th><th>Melhor</th></tr>
   <tr><td>${KI(String.raw`\mathcal W`)} bem-estar</td><td>média de ${KI("U_i")} entre as cotas</td><td>maior</td></tr>
   <tr><td>${KI(String.raw`\mathcal E`)} dispersão</td><td>desvio-padrão da espera até a contemplação</td><td>menor</td></tr>
   <tr><td>${KI(String.raw`\mathcal S`)} instabilidade</td><td>fração das assembleias em que o sorteio falha por falta de saldo</td><td>menor</td></tr>
   <tr><td>${KI(String.raw`\mathcal R`)} restituição</td><td>espera do excluído até receber o que pagou</td><td>menor</td></tr>
  </table>`)}

</section>

<section class="col">
  ${S(4, "Dados, grupos simulados e calibração")}
  <p>Dos dados públicos do Banco Central saem <b>543 grupos reais</b>, com prazo, tamanho e idade, simulados em três réplicas. Os participantes recebem tipos aleatórios, e ${KI(String.raw`\phi_0`)}, ${KI(String.raw`\phi_1`)} e ${KI(String.raw`\bar r`)} são calibrados por momentos simulados.</p>
  <div class="row">
   <div class="tipos">
    <div class="tt">Tipos privados de cada participante</div>
    <div class="tr"><div class="tl">Urgência</div><div>${KI(String.raw`\theta_i\sim\mathrm{LogNormal}(\log 0{,}2;\ 0{,}5)`)}</div></div>
    <div class="tr"><div class="tl">Liquidez</div><div>${KI(String.raw`\lambda_i=0{,}6\,u_i,\ \ u_i\sim\mathrm{Beta}(2,5)`)}</div></div>
   </div>
   <div>${tab("t", "Validação fora da amostra (H1)", `<table>
    <tr><th>Momento reservado</th><th class="r">Dado</th><th class="r">Modelo</th></tr>
    <tr><td>Spearman lance × tamanho</td><td class="r">0,316</td><td class="r">0,521</td></tr>
    <tr><td>Meses sem contemplação</td><td class="r">0,066</td><td class="r">0,047</td></tr>
    <tr><td>Wald ${KI("J")} (limiar 5,99)</td><td></td><td class="r"><b>3,12</b></td></tr>
   </table>`)}</div>
  </div>
  <p class="hv"><b>H1 não é rejeitada:</b> o modelo reproduz a relação entre tamanho do grupo e lance, que a calibração não usou.</p>


  ${S(5, "Resultados com o lance mantido (H2)")}
  ${tab("q", "Regras comparadas com o lance mantido", `<table class="res">
   <tr><th>Desenho</th><th>Sorteio entre ativas</th><th>Lance: preço pago</th><th>Sobra do fundo</th><th>Domina ${KI("M_0")}?</th></tr>
   <tr><td>${KI("M_0")} vigente</td><td>uniforme</td><td>a própria oferta</td><td>conforme o contrato</td><td>—</td></tr>
   <tr><td>${KI("M_1")}</td><td>peso pela espera</td><td>a própria oferta</td><td>conforme o contrato</td><td>não</td></tr>
   <tr><td>${KI("M_2")}</td><td>uniforme</td><td>maior oferta recusada</td><td>conforme o contrato</td><td>não</td></tr>
   <tr class="hl"><td>${KI(String.raw`M_3^{rs}(0{,}05)`)}</td><td>uniforme</td><td>uniforme, mínimo de 5%</td><td>sorteio obrigatório</td><td><b>sim</b></td></tr>
  </table>`, "elaborado pelos autores. Todas mudam só o que a norma deixa ao contrato")}
  ${fig("fig_h2_banner.png", "Desenhos contra o vigente, em % do nível de M₀ (IC de 95%). Azul: favorável; laranja: desfavorável; cinza: intervalo cruza o zero", "elaborado pelos autores. M₁ no conjunto completo de grupos; M₂ e M₃ em grupos não usados na escolha de M₃")}
  <p class="hv"><b>H2 é aceita.</b> ${KI(String.raw`M_3^{rs}(0{,}05)`)} domina o vigente, robusto em oito de dez sorteios dos parâmetros. O ganho vem do preço uniforme; o lance mínimo e o sorteio da sobra, que o mercado já pratica, contêm a dispersão.</p>

  ${S(6, "Agentes que aprendem o lance (H3 e H4)")}
  <p>Comportamento estimado sob uma regra não prevê o efeito de outra. Agentes de <b>Q-learning</b> tabular (240 estados, 11 lances) reaprendem a ofertar sob cada desenho, com recompensa ${KI("U_i")}:</p>
  <div class="eq">${K(String.raw`\mathcal Q(s,a)\leftarrow \mathcal Q(s,a)+\frac{U_i-\mathcal Q(s,a)}{n(s,a)},\qquad a^*(s)=\arg\max_a \mathcal Q(s,a)`)}</div>
  ${fig("fig_tabela_q.png", "Política aprendida: lance guloso por quintil de urgência e fase do grupo, sob cada desenho")}
  ${tab("t", "Com o lance aprendido sob cada desenho, em % do nível de M₀ (IC de 95%)", `<table class="res">
   <tr><th>Desenho</th><th class="r">${KI(String.raw`\mathcal W`)} ↑</th><th class="r">${KI(String.raw`\mathcal E`)} ↓</th><th class="r">${KI(String.raw`\mathcal S`)} ↓</th><th class="r">${KI(String.raw`\mathcal R`)} ↓</th><th>Domina?</th></tr>
   <tr><td>${KI(String.raw`M_3^{rs}(0{,}05)`)}</td><td class="r fav">+2,49 <span class="ci">(2,28; 2,69)</span></td><td class="r unf">+1,51 <span class="ci">(1,39; 1,67)</span></td><td class="r">−0,60 <span class="ci">(−2,20; 0,49)</span></td><td class="r">−0,06 <span class="ci">(−0,14; 0,00)</span></td><td>não</td></tr>
   <tr class="hl"><td>${KI("M_4")}</td><td class="r fav">+0,81 <span class="ci">(0,34; 1,38)</span></td><td class="r fav">−0,93 <span class="ci">(−1,40; −0,35)</span></td><td class="r fav">−1,33 <span class="ci">(−3,35; −0,52)</span></td><td class="r">−0,10 <span class="ci">(−0,20; 0,02)</span></td><td>sim*</td></tr>
  </table>`, "elaborado pelos autores. *Na semente de treino registrada; uma segunda semente desfaz a dominância")}
  <p class="hv"><b>H3 é rejeitada:</b> com o lance aprendido, o ganho de bem-estar cresce, mas a dispersão da espera piora. <b>H4</b>, exploratória: ${KI("M_4")} pondera o sorteio pela espera já cumprida e recupera a dominância numa semente de treino, não na segunda.</p>

  <div class="concl">
   <div class="ch">Conclusão</div>
   <div class="cg">
    <div><div class="cn">1</div><b>O modelo se sustenta.</b> Calibrado só com agregados públicos, reproduz o que não viu.</div>
    <div><div class="cn">2</div><b>Existe regra melhor.</b> Com o comportamento atual, preço uniforme, lance mínimo e sorteio da sobra dominam o vigente, sem mudar lei nem resolução.</div>
    <div><div class="cn">3</div><b>O comportamento muda a resposta.</b> Quando o lance se adapta, sobra uma escolha entre bem-estar e igualdade na espera, e o peso pela espera é o instrumento que a desloca.</div>
   </div>
  </div>
</section>
</main>
<footer>
  <span>Projeto de Formatura · PCS3860 · Escola Politécnica da USP</span>
  <span>Dados: Banco Central do Brasil</span>
</footer>`;

const css = `
@font-face { font-family: LMRoman; src: url(lmroman12-regular.ttf) }
@font-face { font-family: LMRoman; src: url(lmroman12-bold.ttf); font-weight: bold }
@font-face { font-family: LMRoman; src: url(lmroman12-italic.ttf); font-style: italic }
@font-face { font-family: LMSans; src: url(lmsans10-regular.ttf) }
@font-face { font-family: LMMono; src: url(lmmono10-regular.ttf) }
@font-face { font-family: LMSans; src: url(lmsans10-bold.ttf); font-weight: bold }
@page { size: 841mm 1189mm; margin: 0 }
* { box-sizing: border-box; margin: 0; padding: 0 }
html, body { width: 3179px; height: 4494px; background: #fff }
body { font-family: LMRoman; color: #111; font-size: 33px; line-height: 1.4; position: relative; overflow: hidden; text-align: justify; hyphens: auto }
b { font-weight: bold }
header { display: flex; align-items: center; gap: 40px; padding: 60px 110px 34px; border-bottom: 2px solid ${NAVY} }
header .logo { width: 170px }
.inst { font-family: LMSans; font-size: 31px; line-height: 1.3; color: ${NAVY} }
.inst .pf { font-weight: bold; font-size: 40px }
.dados { margin-left: auto; text-align: right; font-family: LMSans; font-size: 24px; color: ${MUTE}; border-left: 2px solid ${NAVY}; padding-left: 34px }
.dados .k { text-transform: uppercase; letter-spacing: .12em; font-size: 21px }
.dados .v { font-weight: bold; font-size: 38px; color: ${NAVY} }
.titleblock { padding: 40px 110px 36px; border-bottom: 8px solid ${NAVY} }
h1 { font-family: LMRoman; font-weight: bold; font-size: 92px; line-height: 1.08; color: ${NAVY}; text-align: left; max-width: 2900px }
.tema { margin-top: 22px; font-size: 33px; text-align: left; max-width: 2850px }
.people { display: flex; gap: 90px; margin-top: 22px; font-family: LMSans; font-size: 30px }
.people .k { font-weight: bold; color: ${NAVY}; margin-right: 12px }
main { display: grid; grid-template-columns: 1fr 1fr; gap: 0 110px; padding: 34px 110px 0 }
.col { display: flex; flex-direction: column } .col:first-child h2 { margin-top: 64px } .col:first-child figure { margin: 26px 0 34px } .col:first-child .box { margin: 22px 0 30px } .col:first-child blockquote { margin: 18px 0 26px }
figure, table, .eq, .keep, blockquote, .two, ol.facts li, h2 { break-inside: avoid } h2 { break-after: avoid }
.col { display: flex; flex-direction: column } .col:first-child h2 { margin-top: 64px } .col:first-child figure { margin: 26px 0 34px } .col:first-child .box { margin: 22px 0 30px } .col:first-child blockquote { margin: 18px 0 26px }
h2 { font-family: LMSans; font-weight: bold; font-size: 46px; color: ${NAVY}; border-bottom: 2px solid ${NAVY}; padding-bottom: 6px; margin: 30px 0 14px; text-align: left }
.col > h2:first-child { margin-top: 4px }
h2 .n { display: inline-block; min-width: 56px }
p { margin: 0 0 12px }
.small { font-size: 23px; color: ${MUTE} }
blockquote { border-left: 6px solid ${BLUE}; padding: 10px 0 10px 22px; margin: 6px 0 14px; font-style: italic; background: #F4F6FA }
blockquote b { font-style: normal }
figure { margin: 10px 0 16px }
figure img { width: 100%; display: block; border: 1px solid ${RULE} }
.cap { font-family: LMSans; font-size: 24px; text-align: center; margin-bottom: 6px; color: #111 }
.src { font-family: LMSans; font-size: 19px; text-align: center; color: ${MUTE}; margin-top: 4px }
table { width: 100%; border-collapse: collapse; font-family: LMRoman; font-size: 25px; line-height: 1.25; border-top: 2px solid #000; border-bottom: 2px solid #000; text-align: left }
th { font-weight: bold; padding: 6px 8px; border-bottom: 1px solid #000; text-align: left }
td { padding: 5px 8px; vertical-align: top; border-bottom: 1px solid #E2E4E8 }
tr:last-child td { border-bottom: 0 }
.r { text-align: right; white-space: nowrap }
.ci { color: ${MUTE}; font-size: 19px }
.neg { color: ${ORANGE} }
.eq { margin: 4px 0 10px; font-size: 29px }
.eq .katex-display { margin: .3em 0 }
.two { display: grid; grid-template-columns: 1fr 1fr; gap: 26px; margin: 0 0 10px }
ol.facts { margin: 0 0 10px 34px } ol.facts li { margin-bottom: 6px; text-align: left }
.refs { margin-top: 18px; font-size: 20px; line-height: 1.3; color: #222; text-align: left; border-top: 1px solid ${RULE}; padding-top: 10px }
.refs .rh { font-family: LMSans; font-weight: bold; font-size: 22px; color: ${NAVY}; margin-bottom: 4px }
footer { position: absolute; left: 0; right: 0; bottom: 0; height: 90px; border-top: 8px solid ${NAVY}; display: flex; justify-content: space-between; align-items: center; padding: 0 110px; font-family: LMSans; font-size: 23px; color: ${MUTE} }
`;
const extra = `
p.hv { border-left: 7px solid ${BLUE}; padding: 2px 0 2px 22px; background: #F4F6FA; margin: 4px 0 10px }
.tipos { border-top: 2px solid #000; border-bottom: 2px solid #000; margin-top: 10px }
.tipos .tt { font-family: LMSans; font-size: 23px; text-align: center; padding: 6px 0; border-bottom: 1px solid #000 }
.tipos .tr { display: grid; grid-template-columns: 150px 1fr; align-items: center; padding: 10px 8px; font-size: 31px }
.tipos .tr + .tr { border-top: 1px solid #E2E4E8 }
.tipos .tl { font-family: LMSans; font-weight: bold; font-size: 25px; color: ${NAVY} }
.lab { font-family: LMSans; font-size: 22px; color: ${MUTE}; text-align: center; margin: -12px 0 10px }
.des { margin: 6px 0 10px; border-top: 2px solid #000; border-bottom: 2px solid #000; padding: 12px 0 10px }
.des .dt { font-family: LMSans; font-size: 24px; text-align: center; margin-bottom: 10px }
.dg { display: grid; grid-template-columns: 1fr 1fr 1fr }
.dg > div { padding: 0 22px; text-align: center; border-left: 1px solid ${RULE} } .dg > div:first-child { border-left: 0 }
.dm { font-size: 46px; color: ${NAVY}; line-height: 1.1 } .dn { font-family: LMSans; font-weight: bold; font-size: 25px; color: ${NAVY}; margin-bottom: 6px }
.dg p { font-size: 27px; line-height: 1.3; text-align: center; margin: 0 }
.dfoot { font-family: LMSans; font-size: 20px; color: ${MUTE}; text-align: center; margin-top: 12px }
.narrow { width: 72%; margin: 0 auto }
.box { border: 1.5px solid ${NAVY}; padding: 14px 24px 8px; margin: 8px 0 18px; background: #F6F7FA }
.box .bt { font-family: LMSans; font-weight: bold; font-size: 30px; color: ${NAVY}; margin-bottom: 2px }
.eq.big { font-size: 34px }
.row > div > p { text-align: left }
.row { display: grid; grid-template-columns: 1fr 1fr; gap: 40px; align-items: start }
table.res { font-size: 27px }
.fav { color: ${BLUE}; font-weight: bold } .unf { color: ${ORANGE}; font-weight: bold }
tr.hl td { background: #EEF2FA }
.concl { margin-top: 10px; border-top: 8px solid ${NAVY}; border-bottom: 2px solid ${NAVY}; padding: 18px 0 22px }
.concl .ch { font-family: LMSans; font-weight: bold; font-size: 46px; color: ${NAVY}; margin-bottom: 14px }
.cg { display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 36px; font-size: 31px; line-height: 1.35; text-align: left }
.cg b { display: block; font-size: 34px; color: ${NAVY}; margin-bottom: 6px }
.cn { font-family: LMRoman; font-weight: bold; font-size: 62px; line-height: 1; color: ${BLUE} }
`;
fs.writeFileSync("poster.html", `<!doctype html><html lang="pt-BR"><head><meta charset="utf-8"><link rel="stylesheet" href="node_modules/katex/dist/katex.min.css"><style>${css}${extra}</style></head><body>${body}</body></html>`);
console.log("ok", nfig, ntab, nq);
