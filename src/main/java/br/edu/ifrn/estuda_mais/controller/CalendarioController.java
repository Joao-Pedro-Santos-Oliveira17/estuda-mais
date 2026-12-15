package br.edu.ifrn.estuda_mais.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;

import br.edu.ifrn.estuda_mais.dto.EventoCalendario;
import br.edu.ifrn.estuda_mais.security.UsuarioLogado;
import br.edu.ifrn.estuda_mais.service.CalendarioService;

@Controller
@RequestMapping("/estudante/calendario")
public class CalendarioController {

    private final CalendarioService calendarioService;

    public CalendarioController(CalendarioService calendarioService) {
        this.calendarioService = calendarioService;
    }

    @GetMapping
    public String pagina(Model model) {
        model.addAttribute("titulo", "Calendário");
        return "estudante/calendario";
    }

    // Dados do mês em JSON; o id do usuário vem da sessão
    @GetMapping("/eventos")
    @ResponseBody
    public List<EventoCalendario> eventos(@AuthenticationPrincipal UsuarioLogado usuario,
                                          @RequestParam int ano,
                                          @RequestParam int mes) {
        if (ano < 2000 || ano > 2100 || mes < 1 || mes > 12) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Período inválido");
        }
        return calendarioService.eventosDoMes(usuario.getId(), ano, mes);
    }
}