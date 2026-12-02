// Interface do jogo. Só conversa com a API (adaptador web); nenhuma regra de negócio mora aqui.

const estado = { cenario: null, regra: 'M0', partida: null, regras: [] };

const $ = (id) => document.getElementById(id);
const reais = (v) => 'R$ ' + Number(v).toLocaleString('pt-BR', { maximumFractionDigits: 0 });
const pct = (v) => Number(v).toLocaleString('pt-BR', { maximumFractionDigits: 1 }) + '%';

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

// ---------------------------------------------------------------- navegação

function mostrarTela(id) {
  document.querySelectorAll('.tela').forEach((t) => t.classList.add('escondida'));
  $(id).classList.remove('escondida');
  document.querySelectorAll('.aba').forEach((a) => {
    const alvo = a.dataset.tela === 'inicio' && id === 'jogo' ? true : a.dataset.tela === id;
    a.classList.toggle('ativa', alvo);
  });
}

document.querySelectorAll('.aba').forEach((aba) => {
  aba.addEventListener('click', () => {
    const tela = aba.dataset.tela;
    mostrarTela(tela === 'inicio' && estado.partida && estado.partida.estado === 'EM_ANDAMENTO' ? 'jogo' : tela);
  });
});

// ---------------------------------------------------------------- início

async function carregarInicio() {
  const [cenarios, regras] = await Promise.all([api('GET', '/api/cenarios'), api('GET', '/api/regras')]);
  estado.regras = regras;

  $('cenarios').innerHTML = '';
  cenarios.forEach((c) => {
    const div = document.createElement('div');
    div.className = 'cartao';
    div.innerHTML = `<h3>${c.personagem}</h3><p>${c.historia}</p>
      <p class="numeros">Caixa ${reais(c.caixaInicial)} · carta ${reais(c.valorDaCarta)} ·
      precisa até a assembleia ${c.prazoDeUrgencia}</p>`;
    div.addEventListener('click', () => {
      document.querySelectorAll('.cartao').forEach((x) => x.classList.remove('escolhido'));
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
      <span><strong>${r.nome}${r.nome === 'M0' ? ' (vigente)' : ''}</strong> — ${r.explicacao}
      <small>${r.tecnica}</small></span>`;
    label.querySelector('input').addEventListener('change', () => aoEscolher(r.nome));
    alvo.appendChild(label);
  });
}

$('comecar').addEventListener('click', async () => {
  estado.partida = await api('POST', '/api/partidas', { cenario: estado.cenario, regra: estado.regra });
  $('placar').classList.add('escondida');
  $('relato').classList.remove('escondida', 'contemplado');
  $('r-resumo').textContent = 'Ainda não houve assembleia. Que tal só esperar a primeira para ver como funciona?';
  $('r-dicas').innerHTML = '';
  $('r-contemplacoes').innerHTML = '';
  $('lance-livre').value = 0;
  $('lance-embutido').value = 0;
  mostrarTela('jogo');
  desenharPartida();
});

// ---------------------------------------------------------------- jogo

function desenharPartida() {
  const p = estado.partida;
  $('j-personagem').textContent = p.personagem;
  $('j-assembleia').textContent = Math.min(p.assembleiasRealizadas + 1, p.prazo);
  $('j-prazo').textContent = p.prazo;
  $('j-urgencia').textContent = p.prazoDeUrgencia;
  $('j-caixa').textContent = reais(p.caixa);
  $('j-max').textContent = 'até ' + pct(p.lanceLivreMaximo);
  $('j-devedor').textContent = pct(p.devedor) + ' da carta';
  $('j-parcela').textContent = reais(p.parcela);
  $('j-aluguel').textContent = reais(p.aluguelPago);
  $('j-corte').textContent = p.ultimoLanceVencedor > 0 ? pct(p.ultimoLanceVencedor) : '—';
  $('j-regra').textContent = p.regra;
  $('j-explicacao').textContent = p.explicacaoDaRegra;
  $('lance-livre').max = p.lanceLivreMaximo;
  $('lance-embutido').max = p.tetoEmbutido;
  desenharGrafico(p.historicoMenorLance);
  atualizarEquivalencia();

  if (p.ultimaRodada) desenharRodada(p.ultimaRodada);

  const acabou = p.estado !== 'EM_ANDAMENTO';
  ['dar-lance', 'esperar', 'esperar-6', 'trocar-regra'].forEach((id) => { $(id).disabled = acabou; });
  if (acabou) desenharPlacar(p.placar);
}

function desenharRodada(r) {
  let texto = `Assembleia ${r.assembleia}: ${r.sorteios} por sorteio, ${r.lances} por lance`;
  if (r.restituicoes) texto += `, ${r.restituicoes} restituição(ões) a excluídos`;
  texto += '.';
  if (r.lanceOfertado > 0) texto += ` Você ofereceu ${pct(r.lanceOfertado)}.`;
  if (r.contemplado) texto = '🎉 Você foi contemplado! ' + texto;
  $('r-resumo').textContent = texto;
  $('relato').classList.toggle('contemplado', r.contemplado);
  $('r-dicas').innerHTML = r.dicas.map((d) => `<li>${d}</li>`).join('');
  $('r-contemplacoes').innerHTML = r.contemplacoes.map((c) => `<li>${c}</li>`).join('') || '<li>Nenhuma.</li>';
}

function desenharGrafico(valores) {
  const svg = $('grafico');
  if (!valores.length) { svg.innerHTML = ''; return; }
  const maximo = Math.max(10, ...valores);
  const passo = valores.length > 1 ? 300 / (valores.length - 1) : 300;
  const pontos = valores.map((v, i) => `${(i * passo).toFixed(1)},${(78 - (v / maximo) * 72).toFixed(1)}`).join(' ');
  svg.innerHTML = `<polyline points="${pontos}" fill="none" stroke="#1d6b4f" stroke-width="2"/>
    <text x="4" y="12" font-size="10" fill="#5d6b70">${pct(maximo)}</text>`;
}

function atualizarEquivalencia() {
  const p = estado.partida;
  if (!p) return;
  const livre = Number($('lance-livre').value) || 0;
  const embutido = Number($('lance-embutido').value) || 0;
  const parcelas = Math.round(((livre + embutido) / 100) * p.valorDaCarta / p.parcela);
  $('equivale').textContent = livre + embutido > 0
    ? `${reais((livre / 100) * p.valorDaCarta)} do seu caixa + ${reais((embutido / 100) * p.valorDaCarta)} da carta: equivale a antecipar ${parcelas} parcelas.`
    : '';
}
$('lance-livre').addEventListener('input', atualizarEquivalencia);
$('lance-embutido').addEventListener('input', atualizarEquivalencia);

async function jogar(livre, embutido) {
  $('erro').textContent = '';
  try {
    estado.partida = await api('POST', `/api/partidas/${estado.partida.id}/assembleia`,
      { lanceLivre: livre, lanceEmbutido: embutido });
    desenharPartida();
    return true;
  } catch (e) {
    $('erro').textContent = e.message;
    return false;
  }
}

$('dar-lance').addEventListener('click', () => jogar(Number($('lance-livre').value) || 0, Number($('lance-embutido').value) || 0));
$('esperar').addEventListener('click', () => jogar(0, 0));
$('esperar-6').addEventListener('click', async () => {
  for (let i = 0; i < 6; i++) {
    const ok = await jogar(0, 0);
    if (!ok || estado.partida.estado !== 'EM_ANDAMENTO') break;
  }
});

function desenharPlacar(placar) {
  $('placar').classList.remove('escondida');
  $('p-pontos').textContent = placar.pontos;
  $('p-veredito').textContent = placar.veredito;
  $('p-assembleia').textContent = placar.assembleiaDoBem;
  $('p-aluguel').textContent = reais(placar.aluguelPago);
  $('p-lances').textContent = reais(placar.lancesPagos);
  $('p-credito').textContent = reais(placar.creditoRecebido);
  $('p-caixa').textContent = reais(placar.caixaFinal);
}

$('de-novo').addEventListener('click', () => {
  estado.partida = null;
  mostrarTela('inicio');
});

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
    $('reg-status').textContent = `${tabela[0].replicas} réplicas por regra. Verde: menor espera da coluna; vermelho: maior.`;
  } catch (e) {
    $('reg-status').textContent = e.message;
  } finally {
    $('reg-simular').disabled = false;
  }
});

carregarInicio();
