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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.ifrn.estuda_mais.dto.MateriaForm;
import br.edu.ifrn.estuda_mais.model.Materia;
import br.edu.ifrn.estuda_mais.security.UsuarioLogado;
import br.edu.ifrn.estuda_mais.service.MateriaService;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/estudante/materias")
public class MateriaController {

    private static final ZoneId FUSO = ZoneId.of("America/Fortaleza");
    private static final String LISTA = "redirect:/estudante/materias";

    private final MateriaService materiaService;

    public MateriaController(MateriaService materiaService) {
        this.materiaService = materiaService;
    }

    @GetMapping
    public String listar(@AuthenticationPrincipal UsuarioLogado usuario, Model model) {
        model.addAttribute("titulo", "Matérias");
        model.addAttribute("materias", materiaService.listar(usuario.getId()));
        return "estudante/materias/lista";
    }

    @GetMapping("/nova")
    public String nova(Model model) {
        model.addAttribute("materiaForm", new MateriaForm());
        return formulario(model, "Nova matéria", "/estudante/materias/nova");
    }

    @PostMapping("/nova")
    public String criar(@AuthenticationPrincipal UsuarioLogado usuario,
                        @Valid @ModelAttribute("materiaForm") MateriaForm form,
                        BindingResult result, Model model, RedirectAttributes redirect) {

        if (!result.hasFieldErrors("nome")
                && materiaService.nomeEmUso(usuario.getId(), form.getNome(), null)) {
            result.rejectValue("nome", "nome.duplicado", "Você já tem uma matéria com esse nome.");
        }
        if (result.hasErrors()) {
            return formulario(model, "Nova matéria", "/estudante/materias/nova");
        }

        materiaService.criar(usuario.getId(), form);
        redirect.addFlashAttribute("sucesso", "Matéria cadastrada com sucesso!");
        return LISTA;
    }

    @GetMapping("/{id}")
    public String detalhe(@PathVariable Long id,
                          @AuthenticationPrincipal UsuarioLogado usuario, Model model) {
        Materia materia = materiaService.buscar(id, usuario.getId());
        model.addAttribute("titulo", materia.getNome());
        model.addAttribute("materia", materia);
        model.addAttribute("tarefas", materiaService.tarefasDaMateria(id, usuario.getId()));
        model.addAttribute("hoje", LocalDate.now(FUSO));
        return "estudante/materias/detalhe";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id,
                         @AuthenticationPrincipal UsuarioLogado usuario, Model model) {
        Materia materia = materiaService.buscar(id, usuario.getId());

        MateriaForm form = new MateriaForm();
        form.setNome(materia.getNome());
        form.setCor(materia.getCor());
        model.addAttribute("materiaForm", form);
        return formulario(model, "Editar matéria", "/estudante/materias/" + id + "/editar");
    }

    @PostMapping("/{id}/editar")
    public String atualizar(@PathVariable Long id,
                            @AuthenticationPrincipal UsuarioLogado usuario,
                            @Valid @ModelAttribute("materiaForm") MateriaForm form,
                            BindingResult result, Model model, RedirectAttributes redirect) {

        materiaService.buscar(id, usuario.getId()); // 404 se não for do usuário

        if (!result.hasFieldErrors("nome")
                && materiaService.nomeEmUso(usuario.getId(), form.getNome(), id)) {
            result.rejectValue("nome", "nome.duplicado", "Você já tem uma matéria com esse nome.");
        }
        if (result.hasErrors()) {
            return formulario(model, "Editar matéria", "/estudante/materias/" + id + "/editar");
        }

        materiaService.atualizar(id, usuario.getId(), form);
        redirect.addFlashAttribute("sucesso", "Matéria atualizada com sucesso!");
        return LISTA;
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id,
                          @AuthenticationPrincipal UsuarioLogado usuario,
                          RedirectAttributes redirect) {
        materiaService.excluir(id, usuario.getId());
        redirect.addFlashAttribute("sucesso", "Matéria excluída.");
        return LISTA;
    }

    private String formulario(Model model, String titulo, String acao) {
        model.addAttribute("titulo", titulo);
        model.addAttribute("acao", acao);
        return "estudante/materias/form";
    }
}