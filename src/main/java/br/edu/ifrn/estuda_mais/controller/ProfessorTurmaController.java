package br.edu.ifrn.estuda_mais.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.ifrn.estuda_mais.dto.TurmaForm;
import br.edu.ifrn.estuda_mais.model.Turma;
import br.edu.ifrn.estuda_mais.security.UsuarioLogado;
import br.edu.ifrn.estuda_mais.service.TurmaService;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/professor/turmas")
public class ProfessorTurmaController {

    private static final String LISTA = "redirect:/professor/turmas";

    private final TurmaService turmaService;

    public ProfessorTurmaController(TurmaService turmaService) {
        this.turmaService = turmaService;
    }

    @GetMapping
    public String listar(@AuthenticationPrincipal UsuarioLogado usuario, Model model) {
        model.addAttribute("titulo", "Turmas");
        model.addAttribute("turmas", turmaService.listar(usuario.getId()));
        return "professor/turmas/lista";
    }

    @GetMapping("/nova")
    public String nova(Model model) {
        model.addAttribute("turmaForm", new TurmaForm());
        return formulario(model, "Nova turma", "/professor/turmas/nova");
    }

    @PostMapping("/nova")
    public String criar(@AuthenticationPrincipal UsuarioLogado usuario,
                        @Valid @ModelAttribute("turmaForm") TurmaForm form,
                        BindingResult result, Model model, RedirectAttributes redirect) {

        if (result.hasErrors()) {
            return formulario(model, "Nova turma", "/professor/turmas/nova");
        }

        Turma turma = turmaService.criar(usuario.getId(), form);
        redirect.addFlashAttribute("sucesso",
                "Turma criada! Compartilhe o código " + turma.getCodigoAcesso() + " com os estudantes.");
        return LISTA;
    }

    @GetMapping("/{id}")
    public String detalhe(@PathVariable Long id,
                          @AuthenticationPrincipal UsuarioLogado usuario, Model model) {
        Turma turma = turmaService.buscar(id, usuario.getId());
        model.addAttribute("titulo", turma.getNome());
        model.addAttribute("turma", turma);
        model.addAttribute("estudantes", turmaService.linhasDosEstudantes(id, usuario.getId()));
        model.addAttribute("atividades", turmaService.atividadesDaTurma(id, usuario.getId()));
        return "professor/turmas/detalhe";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id,
                         @AuthenticationPrincipal UsuarioLogado usuario, Model model) {
        Turma turma = turmaService.buscar(id, usuario.getId());

        TurmaForm form = new TurmaForm();
        form.setNome(turma.getNome());
        form.setDescricao(turma.getDescricao());
        model.addAttribute("turmaForm", form);
        return formulario(model, "Editar turma", "/professor/turmas/" + id + "/editar");
    }

    @PostMapping("/{id}/editar")
    public String atualizar(@PathVariable Long id,
                            @AuthenticationPrincipal UsuarioLogado usuario,
                            @Valid @ModelAttribute("turmaForm") TurmaForm form,
                            BindingResult result, Model model, RedirectAttributes redirect) {

        turmaService.buscar(id, usuario.getId()); // 404 se não for do professor

        if (result.hasErrors()) {
            return formulario(model, "Editar turma", "/professor/turmas/" + id + "/editar");
        }

        turmaService.atualizar(id, usuario.getId(), form);
        redirect.addFlashAttribute("sucesso", "Turma atualizada com sucesso!");
        return LISTA;
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id,
                          @AuthenticationPrincipal UsuarioLogado usuario,
                          RedirectAttributes redirect) {
        turmaService.excluir(id, usuario.getId());
        redirect.addFlashAttribute("sucesso", "Turma excluída.");
        return LISTA;
    }

    private String formulario(Model model, String titulo, String acao) {
        model.addAttribute("titulo", titulo);
        model.addAttribute("acao", acao);
        return "professor/turmas/form";
    }
}