package br.edu.ifrn.estuda_mais.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.ifrn.estuda_mais.exception.RegraDeNegocioException;
import br.edu.ifrn.estuda_mais.model.Turma;
import br.edu.ifrn.estuda_mais.security.UsuarioLogado;
import br.edu.ifrn.estuda_mais.service.TurmaService;

@Controller
@RequestMapping("/estudante/turmas")
public class EstudanteTurmaController {

    private final TurmaService turmaService;

    public EstudanteTurmaController(TurmaService turmaService) {
        this.turmaService = turmaService;
    }

    @GetMapping
    public String listar(@AuthenticationPrincipal UsuarioLogado usuario, Model model) {
        model.addAttribute("titulo", "Turmas");
        model.addAttribute("turmas", turmaService.turmasDoEstudante(usuario.getId()));
        return "estudante/turmas";
    }

    @PostMapping("/entrar")
    public String entrar(@AuthenticationPrincipal UsuarioLogado usuario,
                         @RequestParam(required = false) String codigo,
                         RedirectAttributes redirect) {
        try {
            Turma turma = turmaService.entrar(usuario.getId(), codigo);
            redirect.addFlashAttribute("sucesso",
                    "Você entrou na turma " + turma.getNome()
                    + "! As atividades do professor aparecerão em Tarefas.");
        } catch (RegraDeNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/estudante/turmas";
    }
}