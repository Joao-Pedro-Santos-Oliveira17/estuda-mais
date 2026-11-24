package br.edu.ifrn.estuda_mais.controller;

import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import br.edu.ifrn.estuda_mais.repository.UsuarioRepository;

@Controller
public class HomeController {

    private final UsuarioRepository usuarioRepository;

    public HomeController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("titulo", "Estuda+");
        return "index";
    }

    // Rota de teste: confirma que o servidor e o banco estão funcionando
    @GetMapping("/saude")
    @ResponseBody
    public Map<String, Object> saude() {
        return Map.of(
            "status", "ok",
            "banco", "conectado",
            "usuarios", usuarioRepository.count()
        );
    }
}
