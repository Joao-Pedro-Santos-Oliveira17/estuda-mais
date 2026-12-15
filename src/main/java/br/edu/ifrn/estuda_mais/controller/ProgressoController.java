package br.edu.ifrn.estuda_mais.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import br.edu.ifrn.estuda_mais.dto.ResumoProgresso;
import br.edu.ifrn.estuda_mais.security.UsuarioLogado;
import br.edu.ifrn.estuda_mais.service.ProgressoService;

@Controller
@RequestMapping("/estudante/progresso")
public class ProgressoController {

    private final ProgressoService progressoService;

    public ProgressoController(ProgressoService progressoService) {
        this.progressoService = progressoService;
    }

    @GetMapping
    public String pagina(@AuthenticationPrincipal UsuarioLogado usuario, Model model) {
        model.addAttribute("titulo", "Progresso");
        model.addAttribute("resumo", progressoService.montar(usuario.getId()));
        return "estudante/progresso";
    }

    // Os mesmos dados em JSON, usados pelos gráficos (sempre do usuário da sessão)
    @GetMapping("/dados")
    @ResponseBody
    public ResumoProgresso dados(@AuthenticationPrincipal UsuarioLogado usuario) {
        return progressoService.montar(usuario.getId());
    }
}