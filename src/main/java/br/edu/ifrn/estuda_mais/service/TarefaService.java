package br.edu.ifrn.estuda_mais.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifrn.estuda_mais.dto.FiltroSituacao;
import br.edu.ifrn.estuda_mais.dto.TarefaForm;
import br.edu.ifrn.estuda_mais.exception.RecursoNaoEncontradoException;
import br.edu.ifrn.estuda_mais.exception.RegraDeNegocioException;
import br.edu.ifrn.estuda_mais.model.Materia;
import br.edu.ifrn.estuda_mais.model.Tarefa;
import br.edu.ifrn.estuda_mais.repository.MateriaRepository;
import br.edu.ifrn.estuda_mais.repository.TarefaRepository;
import br.edu.ifrn.estuda_mais.repository.UsuarioRepository;

@Service
public class TarefaService {

    private static final ZoneId FUSO = ZoneId.of("America/Fortaleza");
    public static final String MSG_DO_PROFESSOR =
            "Tarefas enviadas pelo professor só podem ser marcadas como concluídas.";

    private final TarefaRepository tarefaRepository;
    private final MateriaRepository materiaRepository;
    private final UsuarioRepository usuarioRepository;

    public TarefaService(TarefaRepository tarefaRepository,
                         MateriaRepository materiaRepository,
                         UsuarioRepository usuarioRepository) {
        this.tarefaRepository = tarefaRepository;
        this.materiaRepository = materiaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public LocalDate hoje() {
        return LocalDate.now(FUSO);
    }

    @Transactional(readOnly = true)
    public List<Tarefa> listar(Long usuarioId, Long materiaId, FiltroSituacao filtro) {
        LocalDate hoje = hoje();
        return tarefaRepository.listarDoUsuario(usuarioId).stream()
                .filter(t -> materiaId == null || t.getMateria().getId().equals(materiaId))
                .filter(t -> switch (filtro) {
                    case TODAS -> true;
                    case PENDENTES -> !t.isConcluida();
                    case CONCLUIDAS -> t.isConcluida();
                    case ATRASADAS -> !t.isConcluida() && t.getDataEntrega().isBefore(hoje);
                })
                .sorted(Comparator.comparing(Tarefa::isConcluida)
                        .thenComparing(Tarefa::getDataEntrega)
                        .thenComparing(Tarefa::getId))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Materia> materiasDoUsuario(Long usuarioId) {
        return materiaRepository.findByUsuarioIdOrderByNomeAsc(usuarioId);
    }

    @Transactional(readOnly = true)
    public boolean materiaDoUsuario(Long usuarioId, Long materiaId) {
        return materiaRepository.findByIdAndUsuarioId(materiaId, usuarioId).isPresent();
    }

    /** Retorna a tarefa SOMENTE se pertencer ao usuário; senão, 404. */
    @Transactional(readOnly = true)
    public Tarefa buscar(Long id, Long usuarioId) {
        return tarefaRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tarefa não encontrada"));
    }

    @Transactional
    public Tarefa criar(Long usuarioId, TarefaForm form) {
        Materia materia = buscarMateria(usuarioId, form.getMateriaId());

        Tarefa tarefa = new Tarefa();
        tarefa.setUsuario(usuarioRepository.getReferenceById(usuarioId));
        preencher(tarefa, form, materia);
        return tarefaRepository.save(tarefa);
    }

    @Transactional
    public Tarefa atualizar(Long id, Long usuarioId, TarefaForm form) {
        Tarefa tarefa = buscar(id, usuarioId);
        exigirEditavel(tarefa);
        preencher(tarefa, form, buscarMateria(usuarioId, form.getMateriaId()));
        return tarefaRepository.save(tarefa);
    }

    /** Marca como concluída ou reabre. Retorna o novo estado (true = concluída). */
    @Transactional
    public boolean alternarConclusao(Long id, Long usuarioId) {
        Tarefa tarefa = buscar(id, usuarioId);
        boolean concluir = !tarefa.isConcluida();
        tarefa.setConcluida(concluir);
        tarefa.setConcluidaEm(concluir ? LocalDateTime.now(FUSO) : null);
        tarefaRepository.save(tarefa);
        return concluir;
    }

    @Transactional
    public void excluir(Long id, Long usuarioId) {
        Tarefa tarefa = buscar(id, usuarioId);
        exigirEditavel(tarefa);
        tarefaRepository.delete(tarefa);
    }

    /** Tarefas geradas por atividades de professor não podem ser alteradas nem excluídas. */
    public void exigirEditavel(Tarefa tarefa) {
        if (tarefa.getAtividade() != null) {
            throw new RegraDeNegocioException(MSG_DO_PROFESSOR);
        }
    }

    private Materia buscarMateria(Long usuarioId, Long materiaId) {
        return materiaRepository.findByIdAndUsuarioId(materiaId, usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matéria não encontrada"));
    }

    private void preencher(Tarefa tarefa, TarefaForm form, Materia materia) {
        tarefa.setTitulo(form.getTitulo().trim());
        String descricao = form.getDescricao() == null ? "" : form.getDescricao().trim();
        tarefa.setDescricao(descricao.isEmpty() ? null : descricao);
        tarefa.setTipo(form.getTipo());
        tarefa.setDataEntrega(form.getDataEntrega());
        tarefa.setPrioridade(form.getPrioridade());
        tarefa.setMateria(materia);
    }
}