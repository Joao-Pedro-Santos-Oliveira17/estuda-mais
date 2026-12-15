package br.edu.ifrn.estuda_mais.config;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import br.edu.ifrn.estuda_mais.model.Perfil;
import br.edu.ifrn.estuda_mais.security.UsuarioLogado;
import br.edu.ifrn.estuda_mais.service.LembreteService;

@ControllerAdvice
public class UsuarioLogadoAdvice {

    private final LembreteService lembreteService;

    public UsuarioLogadoAdvice(LembreteService lembreteService) {
        this.lembreteService = lembreteService;
    }

    @ModelAttribute("usuarioLogado")
    public UsuarioLogado usuarioLogado(@AuthenticationPrincipal UsuarioLogado usuario) {
        return usuario; // null quando ninguém está logado
    }

    // Número exibido ao lado de "Lembretes" no menu (só para estudantes)
    @ModelAttribute("lembretesPendentes")
    public long lembretesPendentes(@AuthenticationPrincipal UsuarioLogado usuario) {
        if (usuario == null || usuario.getPerfil() != Perfil.ESTUDANTE) {
            return 0;
        }
        return lembreteService.contarUrgentes(usuario.getId());
    }
}