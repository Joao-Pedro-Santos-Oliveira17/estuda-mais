package br.edu.ifrn.estuda_mais.service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifrn.estuda_mais.dto.EventoCalendario;
import br.edu.ifrn.estuda_mais.repository.TarefaRepository;

@Service
public class CalendarioService {

    private static final ZoneId FUSO = ZoneId.of("America/Fortaleza");

    private final TarefaRepository tarefaRepository;

    public CalendarioService(TarefaRepository tarefaRepository) {
        this.tarefaRepository = tarefaRepository;
    }

    @Transactional(readOnly = true)
    public List<EventoCalendario> eventosDoMes(Long usuarioId, int ano, int mes) {
        YearMonth periodo = YearMonth.of(ano, mes);
        LocalDate hoje = LocalDate.now(FUSO);

        return tarefaRepository
                .listarPorPeriodo(usuarioId, periodo.atDay(1), periodo.atEndOfMonth())
                .stream()
                .map(t -> new EventoCalendario(
                        t.getId(),
                        t.getTitulo(),
                        t.getDataEntrega().toString(),
                        t.getTipo().name(),
                        t.getTipo().getRotulo(),
                        t.getMateria().getNome(),
                        t.getMateria().getCor(),
                        t.isConcluida(),
                        !t.isConcluida() && t.getDataEntrega().isBefore(hoje)))
                .toList();
    }
}