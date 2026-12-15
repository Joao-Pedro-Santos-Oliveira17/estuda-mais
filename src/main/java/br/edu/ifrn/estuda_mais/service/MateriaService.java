package br.edu.ifrn.estuda_mais.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifrn.estuda_mais.dto.MateriaForm;
import br.edu.ifrn.estuda_mais.dto.MateriaResumo;
import br.edu.ifrn.estuda_mais.exception.RecursoNaoEncontradoException;
import br.edu.ifrn.estuda_mais.model.Materia;
import br.edu.ifrn.estuda_mais.model.Tarefa;
import br.edu.ifrn.estuda_mais.repository.MateriaRepository;
import br.edu.ifrn.estuda_mais.repository.TarefaRepository;
import br.edu.ifrn.estuda_mais.repository.UsuarioRepository;

@Service
public class MateriaService {

    private final MateriaRepository materiaRepository;
    private final TarefaRepository tarefaRepository;
    private final UsuarioRepository usuarioRepository;

    public MateriaService(MateriaRepository materiaRepository,
                          TarefaRepository tarefaRepository,
                          UsuarioRepository usuarioRepository) {
        this.materiaRepository = materiaRepository;
        this.tarefaRepository = tarefaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<MateriaResumo> listar(Long usuarioId) {
        return materiaRepository.findByUsuarioIdOrderByNomeAsc(usuarioId).stream()
                .map(m -> new MateriaResumo(
                        m,
                        tarefaRepository.countByMateriaId(m.getId()),
                        tarefaRepository.countByMateriaIdAndConcluida(m.getId(), false)))
                .toList();
    }

    /** Retorna a matéria SOMENTE se pertencer ao usuário; senão, 404. */
    @Transactional(readOnly = true)
    public Materia buscar(Long id, Long usuarioId) {
        return materiaRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matéria não encontrada"));
    }

    @Transactional(readOnly = true)
    public List<Tarefa> tarefasDaMateria(Long id, Long usuarioId) {
        buscar(id, usuarioId); // garante que a matéria é do usuário
        return tarefaRepository.findByMateriaIdAndUsuarioIdOrderByDataEntregaAsc(id, usuarioId);
    }

    /** idIgnorado: usado na edição, para não acusar duplicidade com a própria matéria. */
    @Transactional(readOnly = true)
    public boolean nomeEmUso(Long usuarioId, String nome, Long idIgnorado) {
        String limpo = nome.trim();
        if (idIgnorado == null) {
            return materiaRepository.existsByUsuarioIdAndNomeIgnoreCase(usuarioId, limpo);
        }
        return materiaRepository.existsByUsuarioIdAndNomeIgnoreCaseAndIdNot(usuarioId, limpo, idIgnorado);
    }

    @Transactional
    public Materia criar(Long usuarioId, MateriaForm form) {
        Materia materia = new Materia();
        materia.setNome(form.getNome().trim());
        materia.setCor(form.getCor().toUpperCase());
        materia.setUsuario(usuarioRepository.getReferenceById(usuarioId));
        return materiaRepository.save(materia);
    }

    @Transactional
    public Materia atualizar(Long id, Long usuarioId, MateriaForm form) {
        Materia materia = buscar(id, usuarioId);
        materia.setNome(form.getNome().trim());
        materia.setCor(form.getCor().toUpperCase());
        return materiaRepository.save(materia);
    }

    /** As tarefas da matéria são removidas pelo banco (ON DELETE CASCADE). */
    @Transactional
    public void excluir(Long id, Long usuarioId) {
        Materia materia = buscar(id, usuarioId);
        materiaRepository.delete(materia);
    }
}