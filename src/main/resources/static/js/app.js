document.addEventListener('DOMContentLoaded', function () {

  // Menu lateral no celular: abre e fecha
  function alternarMenu() {
    document.body.classList.toggle('menu-aberto');
  }
  var botaoMenu = document.getElementById('btn-menu');
  var fundoMenu = document.getElementById('menu-fundo');
  if (botaoMenu) botaoMenu.addEventListener('click', alternarMenu);
  if (fundoMenu) fundoMenu.addEventListener('click', alternarMenu);

  // Confirmação antes de excluir: use <form data-confirmar="Mensagem...">
  document.querySelectorAll('form[data-confirmar]').forEach(function (form) {
    form.addEventListener('submit', function (evento) {
      if (!window.confirm(form.dataset.confirmar)) {
        evento.preventDefault();
      }
    });
  });
});