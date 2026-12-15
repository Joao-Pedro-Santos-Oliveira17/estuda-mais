package br.edu.ifrn.estuda_mais.service;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifrn.estuda_mais.dto.AtividadeResumo;
import br.edu.ifrn.estuda_mais.dto.LinhaEstudanteTurma;
import br.edu.ifrn.estuda_mais.dto.TurmaForm;
import br.edu.ifrn.estuda_mais.dto.TurmaResumo;
import br.edu.ifrn.estuda_mais.exception.RecursoNaoEncontradoException;
import br.edu.ifrn.estuda_mais.exception.RegraDeNegocioException;
import br.edu.ifrn.estuda_mais.model.Atividade;
import br.edu.ifrn.estuda_mais.model.Tarefa;
import br.edu.ifrn.estuda_mais.model.Turma;
import br.edu.ifrn.estuda_mais.model.Usuario;
import br.edu.ifrn.estuda_mais.repository.AtividadeRepository;
import br.edu.ifrn.estuda_mais.repository.TarefaRepository;
import br.edu.ifrn.estuda_mais.repository.TurmaRepository;
import br.edu.ifrn.estuda_mais.repository.UsuarioRepository;

@Service
public class TurmaService {

    // Sem 0, O, 1 e I, que se confundem na hora de digitar
    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int TAMANHO_CODIGO = 6;
    private static final ZoneId FUSO = ZoneId.of("America/Fortaleza");

    private final SecureRandom aleatorio = new SecureRandom();
    private final TurmaRepository turmaRepository;
    private final UsuarioRepository usuarioRepository;
    private final AtividadeRepository atividadeRepository;
    private final TarefaRepository tarefaRepository;
    private final AtividadeService atividadeService;

    public TurmaService(TurmaRepository turmaRepository,
                        UsuarioRepository usuarioRepository,
                        AtividadeRepository atividadeRepository,
                        TarefaRepository tarefaRepository,
                        AtividadeService atividadeService) {
        this.turmaRepository = turmaRepository;
        this.usuarioRepository = usuarioRepository;
        this.atividadeRepository = atividadeRepository;
        this.tarefaRepository = tarefaRepository;
        this.atividadeService = atividadeService;
    }

    // ---------- Professor ----------

    @Transactional(readOnly = true)
    public List<TurmaResumo> listar(Long professorId) {
        return turmaRepository.findByProfessorIdOrderByNomeAsc(professorId).stream()
                .map(t -> new TurmaResumo(t, t.getEstudantes().size()))
                .toList();
    }

    @Transactional(readOnly = true)
    public long contarEstudantesDistintos(Long professorId) {
        return turmaRepository.findByProfessorIdOrderByNomeAsc(professorId).stream()
                .flatMap(t -> t.getEstudantes().stream())
                .map(Usuario::getId)
                .distinct()
                .count();
    }

    /** Retorna a turma SOMENTE se pertencer ao professor; senão, 404. */
    @Transactional(readOnly = true)
    public Turma buscar(Long id, Long professorId) {
        return turmaRepository.findByIdAndProfessorId(id, professorId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Turma não encontrada"));
    }

    /** Estudantes da turma com quantas atividades do professor cada um já concluiu. */
    @Transactional(readOnly = true)
    public List<LinhaEstudanteTurma> linhasDosEstudantes(Long id, Long professorId) {
        Turma turma = buscar(id, professorId);

        Map<Long, List<Tarefa>> porEstudante = tarefaRepository.listarDaTurma(id).stream()
                .collect(Collectors.groupingBy(t -> t.getUsuario().getId()));

        return turma.getEstudantes().stream()
                .sorted(Comparator.comparing(Usuario::getNome, String.CASE_INSENSITIVE_ORDER))
                .map(u -> {
                    List<Tarefa> tarefas = porEstudante.getOrDefault(u.getId(), List.of());
                    long concluidas = tarefas.stream().filter(Tarefa::isConcluida).count();
                    return new LinhaEstudanteTurma(u.getNome(), u.getEmail(), concluidas, tarefas.size());
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AtividadeResumo> atividadesDaTurma(Long id, Long professorId) {
        buscar(id, professorId); // garante que a turma é do professor
        return atividadeService.listarDaTurma(id);
    }

    @Transactional
    public Turma criar(Long professorId, TurmaForm form) {
        Turma turma = new Turma();
        turma.setProfessor(usuarioRepository.getReferenceById(professorId));
        turma.setCodigoAcesso(gerarCodigoUnico());
        preencher(turma, form);
        return turmaRepository.save(turma);
    }

    @Transactional
    public Turma atualizar(Long id, Long professorId, TurmaForm form) {
        Turma turma = buscar(id, professorId);
        preencher(turma, form);
        return turmaRepository.save(turma);
    }

    /** Remove os vínculos com estudantes (tabela de junção); as atividades saem por cascata. */
    @Transactional
    public void excluir(Long id, Long professorId) {
        turmaRepository.delete(buscar(id, professorId));
    }

    // ---------- Estudante ----------

    @Transactional(readOnly = true)
    public List<Turma> turmasDoEstudante(Long estudanteId) {
        return turmaRepository.listarDoEstudante(estudanteId);
    }

    @Transactional
    public Turma entrar(Long estudanteId, String codigo) {
        String limpo = codigo == null ? "" : codigo.trim().toUpperCase();

        Turma turma = turmaRepository.findByCodigoAcessoIgnoreCase(limpo)
                .orElseThrow(() -> new RegraDeNegocioException("Código de turma inválido."));

        boolean jaParticipa = turma.getEstudantes().stream()
                .anyMatch(e -> e.getId().equals(estudanteId));
        if (jaParticipa) {
            throw new RegraDeNegocioException("Você já participa desta turma.");
        }

        Usuario estudante = usuarioRepository.getReferenceById(estudanteId);
        turma.getEstudantes().add(estudante);
        turmaRepository.save(turma);

        // Recebe as atividades da turma que ainda não venceram
        LocalDate hoje = LocalDate.now(FUSO);
        for (Atividade atividade
                : atividadeRepository.findByTurmaIdOrderByDataEntregaAscIdAsc(turma.getId())) {
            if (!atividade.getDataEntrega().isBefore(hoje)) {
                atividadeService.gerarTarefa(atividade, estudante);
            }
        }
        return turma;
    }

    // ---------- Internos ----------

    private void preencher(Turma turma, TurmaForm form) {
        turma.setNome(form.getNome().trim());
        String descricao = form.getDescricao() == null ? "" : form.getDescricao().trim();
        turma.setDescricao(descricao.isEmpty() ? null : descricao);
    }

    private String gerarCodigoUnico() {
        for (int tentativa = 0; tentativa < 20; tentativa++) {
            StringBuilder codigo = new StringBuilder();
            for (int i = 0; i < TAMANHO_CODIGO; i++) {
                codigo.append(ALFABETO.charAt(aleatorio.nextInt(ALFABETO.length())));
            }
            if (!turmaRepository.existsByCodigoAcesso(codigo.toString())) {
                return codigo.toString();
            }
        }
        throw new IllegalStateException("Não foi possível gerar um código de turma único.");
    }
}