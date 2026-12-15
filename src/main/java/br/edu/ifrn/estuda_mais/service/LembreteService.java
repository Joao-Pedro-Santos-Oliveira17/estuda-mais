package br.edu.ifrn.estuda_mais.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifrn.estuda_mais.dto.ItemLembrete;
import br.edu.ifrn.estuda_mais.dto.ResumoLembretes;
import br.edu.ifrn.estuda_mais.model.Tarefa;
import br.edu.ifrn.estuda_mais.model.TipoTarefa;
import br.edu.ifrn.estuda_mais.repository.TarefaRepository;

@Service
public class LembreteService {

    private static final ZoneId FUSO = ZoneId.of("America/Fortaleza");
    private static final int DIAS_PROXIMOS = 7;     // "próximos dias"
    private static final int DIAS_AVALIACOES = 30;  // provas e trabalhos futuros

    private final TarefaRepository tarefaRepository;

    public LembreteService(TarefaRepository tarefaRepository) {
        this.tarefaRepository = tarefaRepository;
    }

    @Transactional(readOnly = true)
    public ResumoLembretes montar(Long usuarioId) {
        LocalDate hoje = LocalDate.now(FUSO);

        List<ItemLembrete> atrasadas = new ArrayList<>();
        List<ItemLembrete> deHoje = new ArrayList<>();
        List<ItemLembrete> proximos = new ArrayList<>();
        List<ItemLembrete> avaliacoes = new ArrayList<>();

        for (Tarefa t : tarefaRepository.listarPendentes(usuarioId)) {
            long dias = ChronoUnit.DAYS.between(hoje, t.getDataEntrega());
            ItemLembrete item = new ItemLembrete(t, dias, texto(dias));

            if (dias < 0) {
                atrasadas.add(item);
            } else if (dias == 0) {
                deHoje.add(item);
            } else if (dias <= DIAS_PROXIMOS) {
                proximos.add(item);
            } else if (dias <= DIAS_AVALIACOES
                    && (t.getTipo() == TipoTarefa.PROVA || t.getTipo() == TipoTarefa.TRABALHO)) {
                avaliacoes.add(item);
            }
        }
        return new ResumoLembretes(atrasadas, deHoje, proximos, avaliacoes);
    }

    /** Quantidade de tarefas atrasadas, de hoje ou de amanhã (contador do menu). */
    @Transactional(readOnly = true)
    public long contarUrgentes(Long usuarioId) {
        LocalDate limite = LocalDate.now(FUSO).plusDays(1);
        return tarefaRepository
                .countByUsuarioIdAndConcluidaFalseAndDataEntregaLessThanEqual(usuarioId, limite);
    }

    private String texto(long dias) {
        if (dias < 0) {
            long atraso = -dias;
            return atraso == 1 ? "Atrasada há 1 dia" : "Atrasada há " + atraso + " dias";
        }
        if (dias == 0) {
            return "Hoje";
        }
        if (dias == 1) {
            return "Amanhã";
        }
        return "Em " + dias + " dias";
    }
}