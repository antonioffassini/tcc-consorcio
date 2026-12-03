// Interface do jogo. Só conversa com a API (adaptador web); nenhuma regra de negócio mora aqui.

const estado = { cenario: null, regra: 'M0', partida: null, regras: [], animando: false };

const $ = (id) => document.getElementById(id);
const reais = (v) => 'R$ ' + Number(v).toLocaleString('pt-BR', { maximumFractionDigits: 0 });
const pct = (v) => Number(v).toLocaleString('pt-BR', { maximumFractionDigits: 1 }) + '%';
const espera = (ms) => new Promise((ok) => setTimeout(ok, ms));

async function api(metodo, caminho, corpo) {
  const resposta = await fetch(caminho, {
    method: metodo,
    headers: { 'Content-Type': 'application/json' },
    body: corpo ? JSON.stringify(corpo) : undefined,
  });
  const dados = await resposta.json();
  if (!resposta.ok) throw new Error(dados.erro || 'Erro');
  return dados;
}

// ---------------------------------------------------------------- desenhos (SVG)

// Rosto simples de cada personagem (desenho original do jogo).
const VISUAL = {
  ana: { pele: '#f2c9a5', cabelo: '#5a3825', roupa: '#2f6690', fundo: '#e3eef7', cabeloLongo: true },
  bruno: { pele: '#c98e62', cabelo: '#1f1a17', roupa: '#1f8a5b', fundo: '#e2f4ea', cabeloLongo: false },
  carla: { pele: '#8d5a3b', cabelo: '#2b1b12', roupa: '#e5634b', fundo: '#fde6e1', cabeloLongo: true },
};

function avatar(id) {
  const v = VISUAL[id] || VISUAL.ana;
  const cabeloAtras = v.cabeloLongo ? `<path d="M22 40 Q20 18 40 16 Q60 18 58 40 L60 60 L20 60 Z" fill="${v.cabelo}"/>` : '';
  const cabeloFrente = v.cabeloLongo
    ? `<path d="M24 34 Q28 18 40 18 Q54 18 56 34 Q46 26 40 27 Q32 26 24 34 Z" fill="${v.cabelo}"/>`
    : `<path d="M25 33 Q26 17 40 17 Q55 17 55 33 Q50 24 40 25 Q30 24 25 33 Z" fill="${v.cabelo}"/>`;
  return `<svg viewBox="0 0 80 80" xmlns="http://www.w3.org/2000/svg">
    <circle cx="40" cy="40" r="38" fill="${v.fundo}"/>
    ${cabeloAtras}
    <path d="M14 78 Q16 58 40 56 Q64 58 66 78 Z" fill="${v.roupa}"/>
    <circle cx="40" cy="36" r="15" fill="${v.pele}"/>
    ${cabeloFrente}
    <circle cx="34.5" cy="37" r="1.8" fill="#243238"/><circle cx="45.5" cy="37" r="1.8" fill="#243238"/>
    <path d="M35 43 Q40 47 45 43" stroke="#243238" stroke-width="1.8" fill="none" stroke-linecap="round"/>
  </svg>`;
}

// Cofrinho que enche conforme o caixa (cheio = 40% da carta, mais que qualquer lance vencedor comum).
function desenharCofrinho(caixa, carta) {
  const nivel = Math.max(0, Math.min(1, caixa / (0.4 * carta)));
  const altura = 46 * nivel;
  $('cofrinho').innerHTML = `
    <defs><clipPath id="corpo"><ellipse cx="58" cy="50" rx="42" ry="28"/></clipPath></defs>
    <ellipse cx="58" cy="50" rx="42" ry="28" fill="#fff" stroke="#e48aa0" stroke-width="4"/>
    <rect x="14" y="${78 - altura}" width="90" height="${altura}" fill="#f4b740" clip-path="url(#corpo)"/>
    <ellipse cx="58" cy="50" rx="42" ry="28" fill="none" stroke="#e48aa0" stroke-width="4"/>
    <rect x="48" y="20" width="22" height="5" rx="2.5" fill="#c0607a"/>
    <circle cx="96" cy="46" r="7" fill="#f6b8c6" stroke="#e48aa0" stroke-width="3"/>
    <circle cx="80" cy="40" r="2.5" fill="#243238"/>
    <path d="M24 30 L18 18 L32 26 Z" fill="#f6b8c6" stroke="#e48aa0" stroke-width="3" stroke-linejoin="round"/>
    <rect x="32" y="74" width="9" height="11" rx="3" fill="#e48aa0"/><rect x="72" y="74" width="9" height="11" rx="3" fill="#e48aa0"/>`;
}

function desenharGrafico(valores) {
  const svg = $('grafico');
  if (!valores.length) { svg.innerHTML = ''; return; }
  const maximo = Math.max(10, ...valores);
  const passo = valores.length > 1 ? 300 / (valores.length - 1) : 300;
  const pontos = valores.map((v, i) => `${(i * passo).toFixed(1)},${(66 - (v / maximo) * 58).toFixed(1)}`).join(' ');
  svg.innerHTML = `<polyline points="${pontos}" fill="none" stroke="#1f8a5b" stroke-width="2.5"/>
    <text x="4" y="12" font-size="10" fill="#66757a">${pct(maximo)}</text>`;
}

// ---------------------------------------------------------------- navegação

function mostrarTela(id) {
  document.querySelectorAll('.tela').forEach((t) => t.classList.add('escondida'));
  $(id).classList.remove('escondida');
  document.querySelectorAll('.aba').forEach((a) => {
    a.classList.toggle('ativa', a.dataset.tela === id || (a.dataset.tela === 'inicio' && id === 'jogo'));
  });
}

document.querySelectorAll('.aba').forEach((aba) => {
  aba.addEventListener('click', () => {
    const tela = aba.dataset.tela;
    const emJogo = estado.partida && tela === 'inicio';
    mostrarTela(emJogo ? 'jogo' : tela);
  });
});

// ---------------------------------------------------------------- início

async function carregarInicio() {
  const [cenarios, regras] = await Promise.all([api('GET', '/api/cenarios'), api('GET', '/api/regras')]);
  estado.regras = regras;

  $('cenarios').innerHTML = '';
  cenarios.forEach((c) => {
    const div = document.createElement('div');
    div.className = 'personagem';
    div.innerHTML = `<div class="avatar">${avatar(c.id)}</div>
      <div><h4>${c.personagem}</h4><p>${c.historia}</p>
      <div class="chips"><span class="chip">💰 ${reais(c.caixaInicial)}</span>
      <span class="chip">🏠 carta ${reais(c.valorDaCarta)}</span>
      <span class="chip">🚩 precisa até a ${c.prazoDeUrgencia}ª</span></div></div>`;
    div.addEventListener('click', () => {
      document.querySelectorAll('.personagem').forEach((x) => x.classList.remove('escolhido'));
      div.classList.add('escolhido');
      estado.cenario = c.id;
      $('comecar').disabled = false;
    });
    $('cenarios').appendChild(div);

    const opcao = document.createElement('option');
    opcao.value = c.id;
    opcao.textContent = c.personagem;
    $('reg-cenario').appendChild(opcao);
  });

  desenharRegras($('regras'), 'regra-inicial', 'M0', (nome) => { estado.regra = nome; });
}

function desenharRegras(alvo, grupo, marcada, aoEscolher) {
  alvo.innerHTML = '';
  estado.regras.forEach((r) => {
    const label = document.createElement('label');
    label.innerHTML = `<input type="radio" name="${grupo}" value="${r.nome}" ${r.nome === marcada ? 'checked' : ''}>
      <span><strong>${r.nome}${r.nome === 'M0' ? ' — a regra de hoje' : ''}</strong><br>${r.explicacao}
      <small>${r.tecnica}</small></span>`;
    label.querySelector('input').addEventListener('change', () => aoEscolher(r.nome));
    alvo.appendChild(label);
  });
}

$('comecar').addEventListener('click', async () => {
  estado.partida = await api('POST', '/api/partidas', { cenario: estado.cenario, regra: estado.regra });
  $('placar').classList.add('escondida');
  $('assembleia').classList.add('escondida');
  $('lance-livre').value = 0;
  $('lance-embutido').value = 0;
  $('erro').textContent = '';
  mostrarTela('jogo');
  desenharPartida();
});

// ---------------------------------------------------------------- jogo: painel

function desenharPartida() {
  const p = estado.partida;
  const proxima = Math.min(p.assembleiasRealizadas + 1, p.prazo);

  $('j-avatar').innerHTML = avatar(p.cenario);
  $('j-personagem').textContent = p.personagem;
  $('j-regra').textContent = p.regra;
  $('j-assembleia').textContent = proxima;
  $('j-prazo').textContent = p.prazo;
  const faltam = p.prazoDeUrgencia - p.assembleiasRealizadas;
  $('j-urgencia-texto').textContent = faltam > 0
    ? `🚩 faltam ${faltam} assembleias para o seu prazo`
    : '🚩 seu prazo de urgência já passou';

  $('trilha-feito').style.width = (100 * p.assembleiasRealizadas / p.prazo) + '%';
  $('trilha-voce').style.left = (100 * p.assembleiasRealizadas / p.prazo) + '%';
  $('trilha-urgencia').style.left = (100 * p.prazoDeUrgencia / p.prazo) + '%';

  $('j-caixa').textContent = reais(p.caixa);
  $('j-max').textContent = pct(p.lanceLivreMaximo);
  $('j-devedor').textContent = pct(p.devedor) + ' da carta';
  $('j-parcela').textContent = reais(p.parcela);
  $('j-aluguel-mes').textContent = reais(p.aluguelAtual);
  $('j-aluguel').textContent = reais(p.aluguelPago);
  $('j-corte').textContent = p.ultimoLanceVencedor > 0 ? pct(p.ultimoLanceVencedor) : '—';
  desenharCofrinho(p.caixa, p.valorDaCarta);
  desenharGrafico(p.historicoMenorLance);

  const livre = $('lance-livre');
  livre.max = Math.floor(p.lanceLivreMaximo * 2) / 2; // passos de 0,5%
  if (Number(livre.value) > Number(livre.max)) livre.value = livre.max;
  $('lance-embutido').max = p.tetoEmbutido;
  atualizarDecisao();

  const acabou = p.estado !== 'EM_ANDAMENTO';
  ['dar-lance', 'esperar', 'esperar-6', 'trocar-regra'].forEach((id) => { $(id).disabled = acabou || estado.animando; });
  if (acabou) desenharPlacar(p);
}

// Termômetro: a classificação usa os limites calculados pelo jogo (ReguaDeLances).
function atualizarDecisao() {
  const p = estado.partida;
  if (!p) return;
  const livre = Number($('lance-livre').value) || 0;
  const embutido = Number($('lance-embutido').value) || 0;
  const total = livre + embutido;
  $('v-livre').textContent = pct(livre);
  $('v-embutido').textContent = pct(embutido);

  const t = p.termometro;
  let texto = 'Chance de vencer: ainda sem histórico';
  let nivel = 0;
  if (t.amostras > 0 && total > 0) {
    if (total >= t.maximo) { texto = 'Chance de vencer: alta'; nivel = 100; }
    else if (total >= t.mediana) { texto = 'Chance de vencer: média'; nivel = 62; }
    else { texto = 'Chance de vencer: baixa'; nivel = 22; }
  } else if (total === 0) {
    texto = 'Sem lance: só o sorteio';
  }
  $('termometro-texto').textContent = texto;
  $('termometro-nivel').style.width = nivel + '%';

  const parcelas = Math.round((total / 100) * p.valorDaCarta / p.parcela);
  $('equivale').textContent = total > 0
    ? `${reais((livre / 100) * p.valorDaCarta)} do caixa + ${reais((embutido / 100) * p.valorDaCarta)} da carta = antecipar ${parcelas} parcelas. Só é cobrado se vencer.`
    : '';
}
$('lance-livre').addEventListener('input', atualizarDecisao);
$('lance-embutido').addEventListener('input', atualizarDecisao);

// ---------------------------------------------------------------- jogo: rodada

async function jogar(livre, embutido, animar) {
  $('erro').textContent = '';
  try {
    estado.animando = true;
    desenharPartida();
    const nova = await api('POST', `/api/partidas/${estado.partida.id}/assembleia`,
      { lanceLivre: livre, lanceEmbutido: embutido });
    estado.partida = nova;
    if (animar) await animarAssembleia(nova.ultimaRodada);
    else mostrarAssembleia(nova.ultimaRodada);
    return true;
  } catch (e) {
    $('erro').textContent = e.message;
    return false;
  } finally {
    estado.animando = false;
    desenharPartida();
  }
}

$('dar-lance').addEventListener('click', () => jogar(Number($('lance-livre').value) || 0, Number($('lance-embutido').value) || 0, true));
$('esperar').addEventListener('click', () => jogar(0, 0, true));
$('esperar-6').addEventListener('click', async () => {
  for (let i = 0; i < 6; i++) {
    const ok = await jogar(0, 0, false);
    const p = estado.partida;
    const r = p.ultimaRodada;
    if (!ok || p.estado !== 'EM_ANDAMENTO' || (r && r.imprevisto)) break; // para numa carta, para o jogador ler
  }
  if (estado.partida.estado !== 'EM_ANDAMENTO') comemorar(estado.partida);
});

async function animarAssembleia(r) {
  $('assembleia').classList.remove('escondida', 'contemplado');
  $('a-titulo').textContent = `Assembleia ${r.assembleia}`;
  $('ranking').innerHTML = '';
  $('a-fundo').textContent = '';
  $('a-sorteio').textContent = 'Girando o globo…';
  $('carta').classList.add('escondida');
  $('dicas').innerHTML = '';

  const quantas = Math.max(1, r.sorteadas.length);
  $('globo').innerHTML = Array.from({ length: quantas }, () => '<div class="bola girando">?</div>').join('');
  for (let i = 0; i < 8; i++) {
    document.querySelectorAll('.bola.girando').forEach((b) => { b.textContent = 1 + Math.floor(Math.random() * estado.partida.cotas); });
    await espera(110);
  }
  mostrarAssembleia(r);
  if (r.contemplado) comemorar(estado.partida);
}

function mostrarAssembleia(r) {
  $('assembleia').classList.remove('escondida');
  $('assembleia').classList.toggle('contemplado', r.contemplado);
  $('a-titulo').textContent = r.contemplado ? `Assembleia ${r.assembleia}: você foi contemplado! 🎉` : `Assembleia ${r.assembleia}`;

  // sorteio
  if (r.sorteadas.length) {
    $('globo').innerHTML = r.sorteadas.map((n) => `<div class="bola ${n === 1 ? 'voce' : ''}">${n}</div>`).join('');
    const voce = r.sorteadas.includes(1);
    $('a-sorteio').textContent = voce ? 'Saiu a cota 1: é você!' : `${r.sorteadas.length > 1 ? 'Cotas sorteadas (inclui o sorteio da sobra, depois dos lances)' : 'Cota sorteada'}. A sua é a cota 1.${r.restituicoes ? ` Também houve ${r.restituicoes} sorteio(s) de restituição a cotas excluídas.` : ''}`;
  } else {
    $('globo').innerHTML = '<div class="bola">–</div>';
    $('a-sorteio').textContent = 'Não houve sorteio de crédito: o fundo não tinha uma carta inteira.';
  }

  // lances
  $('a-fundo').textContent = `Depois do sorteio, o fundo tinha ${pct(r.saldoAntesDoLance)} de uma carta e ${r.totalDeOfertas} cotas ofertaram lance. `
    + 'Cada vencedor custa ao fundo uma carta menos o próprio lance; vencem os maiores lances enquanto o dinheiro fechar a conta.';
  const maior = r.ranking.length ? Math.max(...r.ranking.map((x) => x.lance)) : 1;
  let html = '';
  let corteMostrado = false;
  r.ranking.forEach((o) => {
    if (!o.venceu && !corteMostrado && r.lances > 0) {
      html += `<div class="corte">✂ corte: até aqui o fundo pagou (${r.lances} por lance)</div>`;
      corteMostrado = true;
    }
    if (o.posicao > 6) {
      html += '<div class="miudo">⋮</div>'; // o lance do jogador ficou bem abaixo dos 5 maiores
    }
    const classes = ['lance-linha', o.venceu ? 'venceu' : 'perdeu', o.jogador ? 'voce' : ''].join(' ');
    html += `<div class="${classes}"><span class="pos">${o.posicao}º</span>
      <span>${o.jogador ? '⭐ Você' : 'Cota ' + o.cota}</span>
      <span class="barra"><div style="width:${(100 * o.lance / maior).toFixed(1)}%"></div></span>
      <span class="num">${pct(o.lance)}</span></div>`;
  });
  if (!r.lances) html = '<div class="corte">Ninguém venceu por lance: o dinheiro do fundo não fechava uma carta.</div>' + html;
  $('ranking').innerHTML = html || '<p class="miudo">Ninguém ofertou lance.</p>';
  requestAnimationFrame(() => {
    document.querySelectorAll('.lance-linha .barra div').forEach((d) => {
      const largura = d.style.width; d.style.width = '0'; requestAnimationFrame(() => { d.style.width = largura; });
    });
  });

  // carta de imprevisto
  const carta = $('carta');
  if (r.imprevisto) {
    const c = r.imprevisto;
    const icone = c.tipo === 'BOM' ? '🍀' : c.tipo === 'RUIM' ? '⚡' : '⚠️';
    let efeito = '';
    if (c.mesesDeSobra) efeito = `${c.mesesDeSobra > 0 ? '+' : '−'}${Math.abs(c.mesesDeSobra)} meses de sobra no caixa. `;
    if (c.reajusteDoAluguel) efeito += `Aluguel +${pct(c.reajusteDoAluguel)}. `;
    carta.className = 'carta ' + c.tipo;
    carta.innerHTML = `<div class="icone">${icone}</div><div><h4>Imprevisto: ${c.titulo}</h4>
      <p><strong>${efeito}</strong>${c.licao}</p></div>`;
  } else {
    carta.className = 'carta escondida';
  }

  $('dicas').innerHTML = r.dicas.map((d) => `<li>💡 ${d}</li>`).join('');
}

// ---------------------------------------------------------------- fim de jogo

const ICONES = { PACIENTE: '🐢', CIRURGICO: '🎯', NO_PRAZO: '⏰', CARTA_CHEIA: '💯', RESILIENTE: '🛡️', POUPADOR: '🐷' };

function desenharPlacar(p) {
  const placar = p.placar;
  $('placar').classList.remove('escondida');
  $('p-titulo').textContent = p.estado === 'CONTEMPLADO' ? '🏠 Chaves na mão!' : 'Fim de jogo';
  $('p-pontos').textContent = placar.pontos;
  $('p-veredito').textContent = placar.veredito;
  $('p-assembleia').textContent = placar.assembleiaDoBem;
  $('p-aluguel').textContent = reais(placar.aluguelPago);
  $('p-lances').textContent = reais(placar.lancesPagos);
  $('p-credito').textContent = reais(placar.creditoRecebido);
  $('p-caixa').textContent = reais(placar.caixaFinal);
  $('p-medalhas').innerHTML = placar.medalhas.length
    ? placar.medalhas.map((m, i) => `<div class="medalha" style="animation-delay:${i * 0.15}s">
        <div class="icone">${ICONES[m.id] || '🏅'}</div><strong>${m.titulo}</strong><small>${m.descricao}</small></div>`).join('')
    : '<p class="miudo">Nenhuma medalha desta vez. Tente outra estratégia!</p>';
}

$('de-novo').addEventListener('click', () => {
  estado.partida = null;
  mostrarTela('inicio');
});

// Confete simples em canvas, sem biblioteca.
function comemorar(p) {
  if (p.estado !== 'CONTEMPLADO') return;
  const canvas = $('confete');
  const ctx = canvas.getContext('2d');
  canvas.width = innerWidth;
  canvas.height = innerHeight;
  const cores = ['#1f8a5b', '#f4b740', '#e5634b', '#2f6690', '#e48aa0'];
  const pecas = Array.from({ length: 160 }, () => ({
    x: Math.random() * canvas.width, y: -20 - Math.random() * canvas.height * 0.5,
    vx: (Math.random() - 0.5) * 3, vy: 2 + Math.random() * 3, giro: Math.random() * 6,
    cor: cores[Math.floor(Math.random() * cores.length)], tam: 6 + Math.random() * 6,
  }));
  let quadros = 0;
  function passo() {
    ctx.clearRect(0, 0, canvas.width, canvas.height);
    pecas.forEach((c) => {
      c.x += c.vx; c.y += c.vy; c.giro += 0.15;
      ctx.save(); ctx.translate(c.x, c.y); ctx.rotate(c.giro);
      ctx.fillStyle = c.cor; ctx.fillRect(-c.tam / 2, -c.tam / 4, c.tam, c.tam / 2); ctx.restore();
    });
    if (quadros++ < 220) requestAnimationFrame(passo);
    else ctx.clearRect(0, 0, canvas.width, canvas.height);
  }
  passo();
}

// ---------------------------------------------------------------- trocar regra no meio do jogo

let regraEscolhida = null;
$('trocar-regra').addEventListener('click', () => {
  regraEscolhida = estado.partida.regra;
  desenharRegras($('dialogo-regras'), 'regra-dialogo', regraEscolhida, (nome) => { regraEscolhida = nome; });
  $('dialogo-regra').classList.remove('escondida');
});
$('dialogo-cancelar').addEventListener('click', () => $('dialogo-regra').classList.add('escondida'));
$('dialogo-ok').addEventListener('click', async () => {
  estado.partida = await api('POST', `/api/partidas/${estado.partida.id}/regra`, { regra: regraEscolhida });
  $('dialogo-regra').classList.add('escondida');
  desenharPartida();
});

// ---------------------------------------------------------------- modo regulador

$('reg-simular').addEventListener('click', async () => {
  $('reg-status').textContent = 'Simulando…';
  $('reg-simular').disabled = true;
  try {
    const tabela = await api('POST', '/api/comparar',
      { cenario: $('reg-cenario').value, replicas: Number($('reg-replicas').value) || 20 });
    const corpo = $('reg-tabela').querySelector('tbody');
    const colunas = ['esperaMedia', 'esperaMaisUrgentes', 'esperaMenosUrgentes', 'esperaMaisLiquidos', 'esperaMenosLiquidos'];
    const menor = {};
    const maior = {};
    colunas.forEach((c) => {
      menor[c] = Math.min(...tabela.map((l) => l[c]));
      maior[c] = Math.max(...tabela.map((l) => l[c]));
    });
    const celula = (l, c) => {
      const classe = l[c] === menor[c] ? 'melhor' : l[c] === maior[c] ? 'pior' : '';
      return `<td class="${classe}">${l[c].toLocaleString('pt-BR', { minimumFractionDigits: 1, maximumFractionDigits: 1 })}</td>`;
    };
    corpo.innerHTML = tabela.map((l) => `<tr class="${l.regra === 'M0' ? 'vigente' : ''}">
      <td><strong>${l.regra}</strong>${l.regra === 'M0' ? '<br><small>vigente</small>' : ''}</td>
      <td>${l.explicacao}</td>
      ${colunas.map((c) => celula(l, c)).join('')}
      <td>${pct(l.fracaoPorLance)}</td><td>${pct(l.lanceMedioVencedor)}</td></tr>`).join('');
    $('reg-tabela').classList.remove('escondida');
    $('reg-status').textContent = `${tabela[0].replicas} réplicas por regra.`;
  } catch (e) {
    $('reg-status').textContent = e.message;
  } finally {
    $('reg-simular').disabled = false;
  }
});

carregarInicio();
