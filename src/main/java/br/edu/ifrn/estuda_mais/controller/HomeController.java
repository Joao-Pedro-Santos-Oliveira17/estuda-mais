package br.edu.ifrn.estuda_mais.controller;

import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import br.edu.ifrn.estuda_mais.repository.UsuarioRepository;
import br.edu.ifrn.estuda_mais.security.UsuarioLogado;

@Controller
public class HomeController {

    private final UsuarioRepository usuarioRepository;

    public HomeController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/")
    public String index(@AuthenticationPrincipal UsuarioLogado usuario, Model model) {
        if (usuario != null) {
            return "redirect:" + usuario.getPainel();
        }
        model.addAttribute("titulo", "Estuda+");
        return "index";
    }

    // Rota de teste pública: não expõe dados, só confirma a conexão com o banco
    @GetMapping("/saude")
    @ResponseBody
    public Map<String, String> saude() {
        usuarioRepository.count(); // lança erro se o banco estiver fora do ar
        return Map.of("status", "ok", "banco", "conectado");
    }
}