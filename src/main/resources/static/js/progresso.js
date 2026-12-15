(function () {
  var raiz = document.getElementById('progresso');
  if (!raiz) { return; }   // página sem tarefas: não há gráficos

  var elErro = document.getElementById('graficos-erro');

  function falhar() { elErro.hidden = false; }

  // A biblioteca vem de uma CDN: se não carregou (sem internet), avisa
  if (typeof Chart === 'undefined') { falhar(); return; }

  function rosca(d) {
    new Chart(document.getElementById('grafico-situacao'), {
      type: 'doughnut',
      data: {
        labels: ['Concluídas', 'Pendentes no prazo', 'Atrasadas'],
        datasets: [{
          data: [d.concluidas, d.noPrazo, d.atrasadas],
          backgroundColor: ['#16a34a', '#2563eb', '#dc2626'],
          borderWidth: 0
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        cutout: '62%',
        plugins: { legend: { position: 'bottom' } }
      }
    });
  }

  function barras(d) {
    new Chart(document.getElementById('grafico-dias'), {
      type: 'bar',
      data: {
        labels: d.ultimosDias.map(function (dia) { return dia.rotulo; }),
        datasets: [{
          label: 'Tarefas concluídas',
          data: d.ultimosDias.map(function (dia) { return dia.quantidade; }),
          backgroundColor: '#2563eb',
          borderRadius: 6
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: { legend: { display: false } },
        scales: { y: { beginAtZero: true, ticks: { precision: 0 } } }
      }
    });
  }

  fetch(raiz.dataset.urlDados, {
    headers: { 'Accept': 'application/json' },
    credentials: 'same-origin'
  })
    .then(function (resposta) {
      if (!resposta.ok) { throw new Error('http'); }
      return resposta.json();
    })
    .then(function (dados) {
      rosca(dados);
      barras(dados);
    })
    .catch(falhar);
})();