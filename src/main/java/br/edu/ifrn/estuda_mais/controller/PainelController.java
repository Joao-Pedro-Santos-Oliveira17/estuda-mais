package br.edu.ifrn.estuda_mais.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import br.edu.ifrn.estuda_mais.dto.TurmaResumo;
import br.edu.ifrn.estuda_mais.security.UsuarioLogado;
import br.edu.ifrn.estuda_mais.service.PainelEstudanteService;
import br.edu.ifrn.estuda_mais.service.TurmaService;

import java.util.List;

@Controller
public class PainelController {

    private final PainelEstudanteService painelEstudanteService;
    private final TurmaService turmaService;

    public PainelController(PainelEstudanteService painelEstudanteService,
                            TurmaService turmaService) {
        this.painelEstudanteService = painelEstudanteService;
        this.turmaService = turmaService;
    }

    @GetMapping("/estudante/painel")
    public String estudante(@AuthenticationPrincipal UsuarioLogado usuario, Model model) {
        model.addAttribute("titulo", "Painel");
        // O id vem da sessão, nunca de um parâmetro da URL
        model.addAttribute("resumo",
                painelEstudanteService.montarResumo(usuario.getId(), usuario.getNome()));
        return "estudante/painel";
    }

    @GetMapping("/professor/painel")
    public String professor(@AuthenticationPrincipal UsuarioLogado usuario, Model model) {
        List<TurmaResumo> turmas = turmaService.listar(usuario.getId());
        model.addAttribute("titulo", "Painel");
        model.addAttribute("turmas", turmas);
        model.addAttribute("totalTurmas", turmas.size());
        model.addAttribute("totalEstudantes", turmaService.contarEstudantesDistintos(usuario.getId()));
        return "professor/painel";
    }

    @GetMapping("/admin/painel")
    public String admin(Model model) {
        model.addAttribute("titulo", "Painel");
        return "admin/painel";
    }
}