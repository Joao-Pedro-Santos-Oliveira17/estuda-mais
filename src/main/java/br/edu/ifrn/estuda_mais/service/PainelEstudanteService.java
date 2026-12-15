package br.edu.ifrn.estuda_mais.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifrn.estuda_mais.dto.ResumoEstudante;
import br.edu.ifrn.estuda_mais.model.Tarefa;
import br.edu.ifrn.estuda_mais.model.TipoTarefa;
import br.edu.ifrn.estuda_mais.repository.TarefaRepository;

@Service
public class PainelEstudanteService {

    private static final ZoneId FUSO = ZoneId.of("America/Fortaleza");

    private final TarefaRepository tarefaRepository;

    public PainelEstudanteService(TarefaRepository tarefaRepository) {
        this.tarefaRepository = tarefaRepository;
    }

    @Transactional(readOnly = true)
    public ResumoEstudante montarResumo(Long usuarioId, String nome) {
        LocalDate hoje = LocalDate.now(FUSO);
        Pageable limite = PageRequest.of(0, 5);

        long pendentes = tarefaRepository.countByUsuarioIdAndConcluida(usuarioId, false);
        long concluidas = tarefaRepository.countByUsuarioIdAndConcluida(usuarioId, true);
        long atrasadas = tarefaRepository.contarAtrasadas(usuarioId, hoje);
        long total = pendentes + concluidas;
        int percentual = total == 0 ? 0 : (int) Math.round(concluidas * 100.0 / total);

        List<Tarefa> provas =
                tarefaRepository.proximasPorTipo(usuarioId, TipoTarefa.PROVA, hoje, limite);
        List<Tarefa> atividades = tarefaRepository.proximas(usuarioId, hoje, limite);

        return new ResumoEstudante(saudacao(nome), pendentes, concluidas, atrasadas,
                                   total, percentual, provas, atividades);
    }

    private String saudacao(String nome) {
        int hora = LocalTime.now(FUSO).getHour();
        String periodo = hora < 12 ? "Bom dia" : (hora < 18 ? "Boa tarde" : "Boa noite");
        String primeiroNome = nome.trim().split("\\s+")[0];
        return periodo + ", " + primeiroNome;
    }
}