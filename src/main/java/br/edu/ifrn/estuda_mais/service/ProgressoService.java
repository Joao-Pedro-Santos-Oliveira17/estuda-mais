package br.edu.ifrn.estuda_mais.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifrn.estuda_mais.dto.ConclusaoDia;
import br.edu.ifrn.estuda_mais.dto.ProgressoMateria;
import br.edu.ifrn.estuda_mais.dto.ResumoProgresso;
import br.edu.ifrn.estuda_mais.model.Tarefa;
import br.edu.ifrn.estuda_mais.repository.MateriaRepository;
import br.edu.ifrn.estuda_mais.repository.TarefaRepository;

@Service
public class ProgressoService {

    private static final ZoneId FUSO = ZoneId.of("America/Fortaleza");
    private static final DateTimeFormatter ROTULO = DateTimeFormatter.ofPattern("dd/MM");
    private static final int DIAS_GRAFICO = 14;

    private final TarefaRepository tarefaRepository;
    private final MateriaRepository materiaRepository;

    public ProgressoService(TarefaRepository tarefaRepository, MateriaRepository materiaRepository) {
        this.tarefaRepository = tarefaRepository;
        this.materiaRepository = materiaRepository;
    }

    @Transactional(readOnly = true)
    public ResumoProgresso montar(Long usuarioId) {
        LocalDate hoje = LocalDate.now(FUSO);
        List<Tarefa> tarefas = tarefaRepository.listarDoUsuario(usuarioId);

        long total = tarefas.size();
        long concluidas = tarefas.stream().filter(Tarefa::isConcluida).count();
        long pendentes = total - concluidas;
        long atrasadas = tarefas.stream()
                .filter(t -> !t.isConcluida() && t.getDataEntrega().isBefore(hoje))
                .count();

        // Quantas tarefas foram concluídas em cada dia
        Map<LocalDate, Long> porDia = tarefas.stream()
                .filter(t -> t.isConcluida() && t.getConcluidaEm() != null)
                .collect(Collectors.groupingBy(t -> t.getConcluidaEm().toLocalDate(),
                                               Collectors.counting()));

        List<ConclusaoDia> ultimosDias = new ArrayList<>();
        for (int i = DIAS_GRAFICO - 1; i >= 0; i--) {
            LocalDate dia = hoje.minusDays(i);
            ultimosDias.add(new ConclusaoDia(dia.toString(), dia.format(ROTULO),
                                             porDia.getOrDefault(dia, 0L)));
        }

        // Entregues no prazo: concluídas até a data de entrega
        List<Tarefa> comDataDeConclusao = tarefas.stream()
                .filter(t -> t.isConcluida() && t.getConcluidaEm() != null)
                .toList();
        Integer noPrazoPercentual = null;
        if (!comDataDeConclusao.isEmpty()) {
            long noPrazo = comDataDeConclusao.stream()
                    .filter(t -> !t.getConcluidaEm().toLocalDate().isAfter(t.getDataEntrega()))
                    .count();
            noPrazoPercentual = percentual(noPrazo, comDataDeConclusao.size());
        }

        // Progresso por matéria (inclui matérias ainda sem tarefas)
        Map<Long, List<Tarefa>> porMateria = tarefas.stream()
                .collect(Collectors.groupingBy(t -> t.getMateria().getId()));

        List<ProgressoMateria> materias = materiaRepository
                .findByUsuarioIdOrderByNomeAsc(usuarioId).stream()
                .map(m -> {
                    List<Tarefa> lista = porMateria.getOrDefault(m.getId(), List.of());
                    long feitas = lista.stream().filter(Tarefa::isConcluida).count();
                    return new ProgressoMateria(m.getNome(), m.getCor(), lista.size(),
                                                feitas, percentual(feitas, lista.size()));
                })
                .toList();

        return new ResumoProgresso(
                total, concluidas, pendentes, atrasadas,
                percentual(concluidas, total),
                somar(porDia, hoje.minusDays(6), hoje),
                somar(porDia, hoje.minusDays(29), hoje),
                noPrazoPercentual, ultimosDias, materias);
    }

    private long somar(Map<LocalDate, Long> porDia, LocalDate inicio, LocalDate fim) {
        return porDia.entrySet().stream()
                .filter(e -> !e.getKey().isBefore(inicio) && !e.getKey().isAfter(fim))
                .mapToLong(Map.Entry::getValue)
                .sum();
    }

    private int percentual(long parte, long total) {
        return total == 0 ? 0 : (int) Math.round(parte * 100.0 / total);
    }
}