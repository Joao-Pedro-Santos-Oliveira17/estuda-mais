(function () {
  var raiz = document.getElementById('calendario');
  if (!raiz) { return; }

  var URL_EVENTOS = raiz.dataset.urlEventos;
  var URL_NOVA = raiz.dataset.urlNova;

  var MESES = ['Janeiro', 'Fevereiro', 'Março', 'Abril', 'Maio', 'Junho',
               'Julho', 'Agosto', 'Setembro', 'Outubro', 'Novembro', 'Dezembro'];

  var elTitulo = document.getElementById('cal-titulo');
  var elGrade = document.getElementById('cal-grade');
  var elErro = document.getElementById('cal-erro');
  var elDetalheTitulo = document.getElementById('cal-detalhe-titulo');
  var elDetalheLista = document.getElementById('cal-detalhe-lista');

  var agora = new Date();
  var ano = agora.getFullYear();
  var mes = agora.getMonth();          // 0 a 11
  var eventosPorDia = {};
  var diaSelecionado = null;
  var numeroRequisicao = 0;

  // ---------- utilidades ----------
  function dois(n) { return n < 10 ? '0' + n : String(n); }

  function chave(a, m, d) { return a + '-' + dois(m + 1) + '-' + dois(d); }

  // Cria elementos sempre com textContent (nunca innerHTML): evita injeção de código
  function criar(tag, classe, texto) {
    var el = document.createElement(tag);
    if (classe) { el.className = classe; }
    if (texto !== undefined) { el.textContent = texto; }
    return el;
  }

  function chaveHoje() {
    return chave(agora.getFullYear(), agora.getMonth(), agora.getDate());
  }

  // Seleciona o dia de hoje se estivermos no mês atual; senão, nenhum
  function diaPadrao() {
    return (ano === agora.getFullYear() && mes === agora.getMonth()) ? chaveHoje() : null;
  }

  // ---------- dados ----------
  function carregar() {
    elTitulo.textContent = MESES[mes] + ' ' + ano;
    var minhaRequisicao = ++numeroRequisicao;

    fetch(URL_EVENTOS + '?ano=' + ano + '&mes=' + (mes + 1), {
      headers: { 'Accept': 'application/json' },
      credentials: 'same-origin'
    })
      .then(function (resposta) {
        if (!resposta.ok) { throw new Error('http'); }
        return resposta.json();
      })
      .then(function (lista) {
        if (minhaRequisicao !== numeroRequisicao) { return; } // resposta antiga
        elErro.hidden = true;
        eventosPorDia = {};
        lista.forEach(function (e) {
          (eventosPorDia[e.data] = eventosPorDia[e.data] || []).push(e);
        });
        desenhar();
        mostrarDia();
      })
      .catch(function () {
        if (minhaRequisicao !== numeroRequisicao) { return; }
        elErro.hidden = false;
        eventosPorDia = {};
        desenhar();
        mostrarDia();
      });
  }

  // ---------- grade do mês ----------
  function chip(e) {
    var c = criar('span', 'chip', e.titulo);
    c.title = e.titulo + ' (' + e.materia + ')';
    c.style.borderLeftColor = e.cor;
    if (e.concluida) { c.classList.add('concluida'); }
    else if (e.atrasada) { c.classList.add('atrasada'); }
    if (e.tipo === 'PROVA') { c.classList.add('prova'); }
    return c;
  }

  function celula(dia) {
    var k = chave(ano, mes, dia);
    var eventos = eventosPorDia[k] || [];

    var botao = criar('button', 'dia');
    botao.type = 'button';
    botao.setAttribute('aria-label',
      dia + ' de ' + MESES[mes] + ': ' + eventos.length + ' item(ns)');
    if (k === chaveHoje()) { botao.classList.add('hoje'); }
    if (k === diaSelecionado) { botao.classList.add('selecionado'); }

    botao.appendChild(criar('span', 'numero', String(dia)));

    var chips = criar('div', 'chips');
    eventos.slice(0, 2).forEach(function (e) { chips.appendChild(chip(e)); });
    if (eventos.length > 2) {
      chips.appendChild(criar('span', 'mais', '+' + (eventos.length - 2) + ' mais'));
    }
    botao.appendChild(chips);

    var pontos = criar('div', 'pontos');
    eventos.slice(0, 4).forEach(function (e) {
      var ponto = criar('span', 'ponto');
      ponto.style.background = e.cor;
      pontos.appendChild(ponto);
    });
    botao.appendChild(pontos);

    botao.addEventListener('click', function () {
      diaSelecionado = k;
      desenhar();
      mostrarDia();
    });
    return botao;
  }

  function desenhar() {
    elGrade.textContent = '';
    var vazios = new Date(ano, mes, 1).getDay();
    var diasNoMes = new Date(ano, mes + 1, 0).getDate();

    for (var i = 0; i < vazios; i++) { elGrade.appendChild(criar('div', 'dia vazio')); }
    for (var d = 1; d <= diasNoMes; d++) { elGrade.appendChild(celula(d)); }
  }

  // ---------- detalhe do dia ----------
  function situacao(e) {
    if (e.concluida) { return criar('span', 'badge badge-ok', 'Concluída'); }
    if (e.atrasada) { return criar('span', 'badge badge-atraso', 'Atrasada'); }
    return criar('span', 'badge badge-pendente', 'Pendente');
  }

  function mostrarDia() {
    elDetalheLista.textContent = '';

    if (!diaSelecionado) {
      elDetalheTitulo.textContent = 'Selecione um dia';
      elDetalheLista.appendChild(
        criar('p', 'vazio', 'Clique em um dia do calendário para ver as tarefas dele.'));
      return;
    }

    var partes = diaSelecionado.split('-');
    var data = new Date(Number(partes[0]), Number(partes[1]) - 1, Number(partes[2]));
    var texto = data.toLocaleDateString('pt-BR',
      { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' });
    elDetalheTitulo.textContent = texto.charAt(0).toUpperCase() + texto.slice(1);

    var eventos = eventosPorDia[diaSelecionado] || [];
    if (eventos.length === 0) {
      elDetalheLista.appendChild(criar('p', 'vazio', 'Nada agendado para este dia.'));
    } else {
      var lista = criar('ul', 'lista-tarefas');
      eventos.forEach(function (e) {
        var item = criar('li');
        var ponto = criar('span', 'pontinho');
        ponto.style.background = e.cor;
        var info = criar('div', 'info');
        info.appendChild(criar('strong', null, e.titulo));
        info.appendChild(criar('small', null, e.materia + ' · ' + e.tipoRotulo));
        item.appendChild(ponto);
        item.appendChild(info);
        item.appendChild(situacao(e));
        lista.appendChild(item);
      });
      elDetalheLista.appendChild(lista);
    }

    var nova = criar('a', 'botao btn-pequeno', '+ Nova tarefa neste dia');
    nova.href = URL_NOVA + '?data=' + diaSelecionado;
    var acoes = criar('div', 'acoes-card');
    acoes.appendChild(nova);
    elDetalheLista.appendChild(acoes);
  }

  // ---------- navegação ----------
  function mudarMes(delta) {
    var novoMes = mes + delta;
    var novoAno = ano;
    if (novoMes < 0) { novoMes = 11; novoAno--; }
    if (novoMes > 11) { novoMes = 0; novoAno++; }
    if (novoAno < 2000 || novoAno > 2100) { return; }

    mes = novoMes;
    ano = novoAno;
    diaSelecionado = diaPadrao();
    carregar();
  }

  document.getElementById('cal-anterior').addEventListener('click', function () { mudarMes(-1); });
  document.getElementById('cal-proximo').addEventListener('click', function () { mudarMes(1); });
  document.getElementById('cal-hoje').addEventListener('click', function () {
    ano = agora.getFullYear();
    mes = agora.getMonth();
    diaSelecionado = chaveHoje();
    carregar();
  });

  // ---------- início ----------
  diaSelecionado = diaPadrao();
  carregar();
})();