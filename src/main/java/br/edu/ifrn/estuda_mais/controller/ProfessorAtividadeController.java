package br.edu.ifrn.estuda_mais.controller;

import java.time.LocalDate;
import java.time.ZoneId;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.ifrn.estuda_mais.dto.AtividadeForm;
import br.edu.ifrn.estuda_mais.model.Atividade;
import br.edu.ifrn.estuda_mais.model.TipoAtividade;
import br.edu.ifrn.estuda_mais.security.UsuarioLogado;
import br.edu.ifrn.estuda_mais.service.AtividadeService;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/professor/atividades")
public class ProfessorAtividadeController {

    private static final ZoneId FUSO = ZoneId.of("America/Fortaleza");
    private static final String LISTA = "redirect:/professor/atividades";

    private final AtividadeService atividadeService;

    public ProfessorAtividadeController(AtividadeService atividadeService) {
        this.atividadeService = atividadeService;
    }

    @GetMapping
    public String listar(@AuthenticationPrincipal UsuarioLogado usuario,
                         @RequestParam(required = false) Long turmaId, Model model) {
        model.addAttribute("titulo", "Atividades");
        model.addAttribute("atividades", atividadeService.listar(usuario.getId(), turmaId));
        model.addAttribute("turmas", atividadeService.turmasDoProfessor(usuario.getId()));
        model.addAttribute("turmaAtual", turmaId);
        return "professor/atividades/lista";
    }

    @GetMapping("/nova")
    public String nova(@AuthenticationPrincipal UsuarioLogado usuario,
                       @RequestParam(required = false) Long turmaId,
                       Model model, RedirectAttributes redirect) {

        if (atividadeService.turmasDoProfessor(usuario.getId()).isEmpty()) {
            redirect.addFlashAttribute("erro", "Crie uma turma antes de cadastrar atividades.");
            return "redirect:/professor/turmas";
        }

        AtividadeForm form = new AtividadeForm();
        form.setDataEntrega(hoje());
        form.setTurmaId(turmaId); // só pré-seleciona; é validado ao salvar
        model.addAttribute("atividadeForm", form);
        return formulario(model, usuario.getId(), "Nova atividade",
                          "/professor/atividades/nova", false, null);
    }

    @PostMapping("/nova")
    public String criar(@AuthenticationPrincipal UsuarioLogado usuario,
                        @Valid @ModelAttribute("atividadeForm") AtividadeForm form,
                        BindingResult result, Model model, RedirectAttributes redirect) {

        // A turma escolhida precisa ser do próprio professor
        if (form.getTurmaId() == null) {
            result.rejectValue("turmaId", "turma.obrigatoria", "Escolha uma turma.");
        } else if (!atividadeService.turmaDoProfessor(usuario.getId(), form.getTurmaId())) {
            result.rejectValue("turmaId", "turma.invalida", "Escolha uma das suas turmas.");
        }
        if (!result.hasFieldErrors("dataEntrega") && form.getDataEntrega().isBefore(hoje())) {
            result.rejectValue("dataEntrega", "data.passada",
                               "A data de entrega não pode estar no passado.");
        }
        if (result.hasErrors()) {
            return formulario(model, usuario.getId(), "Nova atividade",
                              "/professor/atividades/nova", false, null);
        }

        Atividade atividade = atividadeService.criar(usuario.getId(), form);
        long enviadas = atividadeService.contarTarefas(atividade.getId());
        redirect.addFlashAttribute("sucesso", enviadas == 0
                ? "Atividade cadastrada! Ainda não há estudantes na turma: quem entrar receberá a atividade."
                : "Atividade cadastrada e enviada para " + enviadas + " estudante(s)!");
        return LISTA;
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id,
                         @AuthenticationPrincipal UsuarioLogado usuario, Model model) {
        Atividade atividade = atividadeService.buscar(id, usuario.getId());

        AtividadeForm form = new AtividadeForm();
        form.setTitulo(atividade.getTitulo());
        form.setDescricao(atividade.getDescricao());
        form.setTipo(atividade.getTipo());
        form.setDisciplina(atividade.getDisciplina());
        form.setDataEntrega(atividade.getDataEntrega());
        model.addAttribute("atividadeForm", form);
        return formulario(model, usuario.getId(), "Editar atividade",
                          "/professor/atividades/" + id + "/editar", true,
                          atividade.getTurma().getNome());
    }

    @PostMapping("/{id}/editar")
    public String atualizar(@PathVariable Long id,
                            @AuthenticationPrincipal UsuarioLogado usuario,
                            @Valid @ModelAttribute("atividadeForm") AtividadeForm form,
                            BindingResult result, Model model, RedirectAttributes redirect) {

        Atividade atividade = atividadeService.buscar(id, usuario.getId()); // 404 se não for do professor

        if (result.hasErrors()) {
            return formulario(model, usuario.getId(), "Editar atividade",
                              "/professor/atividades/" + id + "/editar", true,
                              atividade.getTurma().getNome());
        }

        atividadeService.atualizar(id, usuario.getId(), form);
        redirect.addFlashAttribute("sucesso",
                "Atividade atualizada! As tarefas dos estudantes também foram atualizadas.");
        return LISTA;
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id,
                          @AuthenticationPrincipal UsuarioLogado usuario,
                          RedirectAttributes redirect) {
        atividadeService.excluir(id, usuario.getId());
        redirect.addFlashAttribute("sucesso", "Atividade excluída.");
        return LISTA;
    }

    private LocalDate hoje() {
        return LocalDate.now(FUSO);
    }

    private String formulario(Model model, Long professorId, String titulo, String acao,
                              boolean editando, String turmaNome) {
        model.addAttribute("titulo", titulo);
        model.addAttribute("acao", acao);
        model.addAttribute("turmas", atividadeService.turmasDoProfessor(professorId));
        model.addAttribute("tipos", TipoAtividade.values());
        model.addAttribute("editando", editando);
        model.addAttribute("turmaNome", turmaNome);
        return "professor/atividades/form";
    }
}