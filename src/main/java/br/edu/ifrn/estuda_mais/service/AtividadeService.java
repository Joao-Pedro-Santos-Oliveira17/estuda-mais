package br.edu.ifrn.estuda_mais.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifrn.estuda_mais.dto.AtividadeForm;
import br.edu.ifrn.estuda_mais.dto.AtividadeResumo;
import br.edu.ifrn.estuda_mais.exception.RecursoNaoEncontradoException;
import br.edu.ifrn.estuda_mais.model.Atividade;
import br.edu.ifrn.estuda_mais.model.Materia;
import br.edu.ifrn.estuda_mais.model.Prioridade;
import br.edu.ifrn.estuda_mais.model.Tarefa;
import br.edu.ifrn.estuda_mais.model.TipoAtividade;
import br.edu.ifrn.estuda_mais.model.TipoTarefa;
import br.edu.ifrn.estuda_mais.model.Turma;
import br.edu.ifrn.estuda_mais.model.Usuario;
import br.edu.ifrn.estuda_mais.repository.AtividadeRepository;
import br.edu.ifrn.estuda_mais.repository.MateriaRepository;
import br.edu.ifrn.estuda_mais.repository.TarefaRepository;
import br.edu.ifrn.estuda_mais.repository.TurmaRepository;
import br.edu.ifrn.estuda_mais.repository.UsuarioRepository;

@Service
public class AtividadeService {

    private final AtividadeRepository atividadeRepository;
    private final TurmaRepository turmaRepository;
    private final TarefaRepository tarefaRepository;
    private final MateriaRepository materiaRepository;
    private final UsuarioRepository usuarioRepository;

    public AtividadeService(AtividadeRepository atividadeRepository,
                            TurmaRepository turmaRepository,
                            TarefaRepository tarefaRepository,
                            MateriaRepository materiaRepository,
                            UsuarioRepository usuarioRepository) {
        this.atividadeRepository = atividadeRepository;
        this.turmaRepository = turmaRepository;
        this.tarefaRepository = tarefaRepository;
        this.materiaRepository = materiaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // ---------- Consultas ----------

    @Transactional(readOnly = true)
    public List<AtividadeResumo> listar(Long professorId, Long turmaId) {
        return atividadeRepository.listarDoProfessor(professorId).stream()
                .filter(a -> turmaId == null || a.getTurma().getId().equals(turmaId))
                .map(this::resumir)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AtividadeResumo> listarDaTurma(Long turmaId) {
        return atividadeRepository.findByTurmaIdOrderByDataEntregaAscIdAsc(turmaId).stream()
                .map(this::resumir)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Turma> turmasDoProfessor(Long professorId) {
        return turmaRepository.findByProfessorIdOrderByNomeAsc(professorId);
    }

    @Transactional(readOnly = true)
    public boolean turmaDoProfessor(Long professorId, Long turmaId) {
        return turmaRepository.findByIdAndProfessorId(turmaId, professorId).isPresent();
    }

    /** Retorna a atividade SOMENTE se pertencer ao professor; senão, 404. */
    @Transactional(readOnly = true)
    public Atividade buscar(Long id, Long professorId) {
        return atividadeRepository.findByIdAndProfessorId(id, professorId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Atividade não encontrada"));
    }

    @Transactional(readOnly = true)
    public long contarTarefas(Long atividadeId) {
        return tarefaRepository.countByAtividadeId(atividadeId);
    }

    // ---------- Alterações ----------

    @Transactional
    public Atividade criar(Long professorId, AtividadeForm form) {
        Turma turma = turmaRepository.findByIdAndProfessorId(form.getTurmaId(), professorId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Turma não encontrada"));

        Atividade atividade = new Atividade();
        atividade.setProfessor(usuarioRepository.getReferenceById(professorId));
        atividade.setTurma(turma);
        preencher(atividade, form);
        atividadeRepository.save(atividade);

        // Envia a tarefa para cada estudante da turma
        for (Usuario estudante : turma.getEstudantes()) {
            gerarTarefa(atividade, estudante);
        }
        return atividade;
    }

    @Transactional
    public Atividade atualizar(Long id, Long professorId, AtividadeForm form) {
        Atividade atividade = buscar(id, professorId);
        preencher(atividade, form);
        atividadeRepository.save(atividade);

        // Propaga as mudanças para as tarefas dos estudantes (mantém o status de conclusão)
        for (Tarefa tarefa : tarefaRepository.findByAtividadeId(id)) {
            tarefa.setMateria(resolverMateria(tarefa.getUsuario().getId(), atividade.getDisciplina()));
            copiarDados(tarefa, atividade);
        }
        return atividade;
    }

    /** As tarefas dos estudantes são removidas pelo banco (ON DELETE CASCADE). */
    @Transactional
    public void excluir(Long id, Long professorId) {
        atividadeRepository.delete(buscar(id, professorId));
    }

    /** Cria a tarefa de um estudante para a atividade (não duplica se já existir). */
    @Transactional
    public void gerarTarefa(Atividade atividade, Usuario estudante) {
        if (tarefaRepository.existsByUsuarioIdAndAtividadeId(estudante.getId(), atividade.getId())) {
            return;
        }
        Tarefa tarefa = new Tarefa();
        tarefa.setUsuario(estudante);
        tarefa.setAtividade(atividade);
        tarefa.setMateria(resolverMateria(estudante.getId(), atividade.getDisciplina()));
        copiarDados(tarefa, atividade);
        tarefaRepository.save(tarefa);
    }

    // ---------- Internos ----------

    private AtividadeResumo resumir(Atividade a) {
        return new AtividadeResumo(a,
                tarefaRepository.countByAtividadeId(a.getId()),
                tarefaRepository.countByAtividadeIdAndConcluida(a.getId(), true));
    }

    private void preencher(Atividade atividade, AtividadeForm form) {
        atividade.setTitulo(form.getTitulo().trim());
        String descricao = form.getDescricao() == null ? "" : form.getDescricao().trim();
        atividade.setDescricao(descricao.isEmpty() ? null : descricao);
        atividade.setTipo(form.getTipo());
        atividade.setDisciplina(form.getDisciplina().trim());
        atividade.setDataEntrega(form.getDataEntrega());
    }

    private void copiarDados(Tarefa tarefa, Atividade atividade) {
        tarefa.setTitulo(atividade.getTitulo());
        tarefa.setDescricao(atividade.getDescricao());
        tarefa.setDataEntrega(atividade.getDataEntrega());
        tarefa.setTipo(converter(atividade.getTipo()));
        tarefa.setPrioridade(atividade.getTipo() == TipoAtividade.PROVA
                ? Prioridade.ALTA : Prioridade.MEDIA);
    }

    private TipoTarefa converter(TipoAtividade tipo) {
        switch (tipo) {
            case PROVA:    return TipoTarefa.PROVA;
            case TRABALHO: return TipoTarefa.TRABALHO;
            default:       return TipoTarefa.TAREFA;
        }
    }

    /** Usa a matéria do estudante com esse nome; se não existir, cria. */
    private Materia resolverMateria(Long estudanteId, String disciplina) {
        return materiaRepository.findByUsuarioIdAndNomeIgnoreCase(estudanteId, disciplina)
                .orElseGet(() -> {
                    Materia materia = new Materia();
                    materia.setNome(disciplina);
                    materia.setUsuario(usuarioRepository.getReferenceById(estudanteId));
                    return materiaRepository.save(materia);
                });
    }
}