package br.edu.ifrn.estuda_mais.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import br.edu.ifrn.estuda_mais.dto.CadastroForm;
import br.edu.ifrn.estuda_mais.model.Perfil;
import br.edu.ifrn.estuda_mais.security.UsuarioLogado;
import br.edu.ifrn.estuda_mais.service.UsuarioService;
import jakarta.validation.Valid;

@Controller
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/login")
    public String login(@AuthenticationPrincipal UsuarioLogado usuario) {
        if (usuario != null) {
            return "redirect:" + usuario.getPainel();
        }
        return "auth/login";
    }

    @GetMapping("/cadastro")
    public String cadastro(@AuthenticationPrincipal UsuarioLogado usuario, Model model) {
        if (usuario != null) {
            return "redirect:" + usuario.getPainel();
        }
        model.addAttribute("cadastroForm", new CadastroForm());
        return "auth/cadastro";
    }

    @PostMapping("/cadastro")
    public String cadastrar(@Valid @ModelAttribute("cadastroForm") CadastroForm form,
                            BindingResult result) {

        if (form.getPerfil() == Perfil.ADMIN) {
            result.rejectValue("perfil", "perfil.invalido", "Perfil inválido.");
        }
        if (form.getSenha() != null && form.getConfirmarSenha() != null
                && !form.getSenha().equals(form.getConfirmarSenha())) {
            result.rejectValue("confirmarSenha", "senha.diferente", "As senhas não conferem.");
        }
        if (!result.hasFieldErrors("email") && usuarioService.emailExiste(form.getEmail())) {
            result.rejectValue("email", "email.existente", "Este e-mail já está cadastrado.");
        }

        if (result.hasErrors()) {
            return "auth/cadastro";
        }

        usuarioService.cadastrar(form);
        return "redirect:/login?cadastrado";
    }

    @GetMapping("/acesso-negado")
    public String acessoNegado() {
        return "auth/acesso-negado";
    }
}