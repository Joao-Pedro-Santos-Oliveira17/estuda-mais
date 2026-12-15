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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

import br.edu.ifrn.estuda_mais.dto.FiltroSituacao;
import br.edu.ifrn.estuda_mais.dto.TarefaForm;
import br.edu.ifrn.estuda_mais.exception.RegraDeNegocioException;
import br.edu.ifrn.estuda_mais.model.Prioridade;
import br.edu.ifrn.estuda_mais.model.Tarefa;
import br.edu.ifrn.estuda_mais.model.TipoTarefa;
import br.edu.ifrn.estuda_mais.security.UsuarioLogado;
import br.edu.ifrn.estuda_mais.service.TarefaService;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/estudante/tarefas")
public class TarefaController {

    private static final String LISTA = "redirect:/estudante/tarefas";

    private final TarefaService tarefaService;

    public TarefaController(TarefaService tarefaService) {
        this.tarefaService = tarefaService;
    }

    @GetMapping
    public String listar(@AuthenticationPrincipal UsuarioLogado usuario,
                         @RequestParam(defaultValue = "TODAS") String situacao,
                         @RequestParam(required = false) Long materiaId,
                         Model model) {

        FiltroSituacao filtro = FiltroSituacao.de(situacao);

        model.addAttribute("titulo", "Tarefas");
        model.addAttribute("tarefas", tarefaService.listar(usuario.getId(), materiaId, filtro));
        model.addAttribute("materias", tarefaService.materiasDoUsuario(usuario.getId()));
        model.addAttribute("filtros", FiltroSituacao.values());
        model.addAttribute("filtroAtual", filtro);
        model.addAttribute("materiaAtual", materiaId);
        model.addAttribute("hoje", tarefaService.hoje());
        return "estudante/tarefas/lista";
    }

    @GetMapping("/nova")
    public String nova(@AuthenticationPrincipal UsuarioLogado usuario,
                       @RequestParam(required = false)
                       @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
                       Model model, RedirectAttributes redirect) {

        if (tarefaService.materiasDoUsuario(usuario.getId()).isEmpty()) {
            redirect.addFlashAttribute("erro", "Cadastre uma matéria antes de criar tarefas.");
            return "redirect:/estudante/materias";
        }

        TarefaForm form = new TarefaForm();
        form.setDataEntrega(data != null ? data : tarefaService.hoje());
        model.addAttribute("tarefaForm", form);
        return formulario(model, usuario.getId(), "Nova tarefa", "/estudante/tarefas/nova");
    }

    @PostMapping("/nova")
    public String criar(@AuthenticationPrincipal UsuarioLogado usuario,
                        @Valid @ModelAttribute("tarefaForm") TarefaForm form,
                        BindingResult result, Model model, RedirectAttributes redirect) {

        validarMateria(result, usuario.getId(), form);
        if (result.hasErrors()) {
            return formulario(model, usuario.getId(), "Nova tarefa", "/estudante/tarefas/nova");
        }

        tarefaService.criar(usuario.getId(), form);
        redirect.addFlashAttribute("sucesso", "Tarefa cadastrada com sucesso!");
        return LISTA;
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id,
                         @AuthenticationPrincipal UsuarioLogado usuario,
                         Model model, RedirectAttributes redirect) {

        Tarefa tarefa = tarefaService.buscar(id, usuario.getId());
        try {
            tarefaService.exigirEditavel(tarefa);
        } catch (RegraDeNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            return LISTA;
        }

        TarefaForm form = new TarefaForm();
        form.setTitulo(tarefa.getTitulo());
        form.setDescricao(tarefa.getDescricao());
        form.setTipo(tarefa.getTipo());
        form.setDataEntrega(tarefa.getDataEntrega());
        form.setPrioridade(tarefa.getPrioridade());
        form.setMateriaId(tarefa.getMateria().getId());
        model.addAttribute("tarefaForm", form);
        return formulario(model, usuario.getId(), "Editar tarefa", "/estudante/tarefas/" + id + "/editar");
    }

    @PostMapping("/{id}/editar")
    public String atualizar(@PathVariable Long id,
                            @AuthenticationPrincipal UsuarioLogado usuario,
                            @Valid @ModelAttribute("tarefaForm") TarefaForm form,
                            BindingResult result, Model model, RedirectAttributes redirect) {

        try {
            tarefaService.exigirEditavel(tarefaService.buscar(id, usuario.getId()));

            validarMateria(result, usuario.getId(), form);
            if (result.hasErrors()) {
                return formulario(model, usuario.getId(), "Editar tarefa",
                                  "/estudante/tarefas/" + id + "/editar");
            }

            tarefaService.atualizar(id, usuario.getId(), form);
            redirect.addFlashAttribute("sucesso", "Tarefa atualizada com sucesso!");
        } catch (RegraDeNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return LISTA;
    }

    @PostMapping("/{id}/alternar")
    public String alternar(@PathVariable Long id,
                           @AuthenticationPrincipal UsuarioLogado usuario,
                           @RequestParam(required = false) String origem,
                           RedirectAttributes redirect) {

        boolean concluida = tarefaService.alternarConclusao(id, usuario.getId());
        redirect.addFlashAttribute("sucesso",
                concluida ? "Tarefa concluída. Parabéns!" : "Tarefa reaberta.");

        // Só aceita destinos conhecidos (evita redirecionamento para sites externos)
        return "lembretes".equals(origem) ? "redirect:/estudante/lembretes" : LISTA;
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id,
                          @AuthenticationPrincipal UsuarioLogado usuario,
                          RedirectAttributes redirect) {
        try {
            tarefaService.excluir(id, usuario.getId());
            redirect.addFlashAttribute("sucesso", "Tarefa excluída.");
        } catch (RegraDeNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return LISTA;
    }

    // A matéria escolhida precisa ser do próprio estudante
    private void validarMateria(BindingResult result, Long usuarioId, TarefaForm form) {
        if (!result.hasFieldErrors("materiaId")
                && !tarefaService.materiaDoUsuario(usuarioId, form.getMateriaId())) {
            result.rejectValue("materiaId", "materia.invalida", "Escolha uma das suas matérias.");
        }
    }

    private String formulario(Model model, Long usuarioId, String titulo, String acao) {
        model.addAttribute("titulo", titulo);
        model.addAttribute("acao", acao);
        model.addAttribute("materias", tarefaService.materiasDoUsuario(usuarioId));
        model.addAttribute("tipos", TipoTarefa.values());
        model.addAttribute("prioridades", Prioridade.values());
        return "estudante/tarefas/form";
    }
}