package br.edu.ifrn.estuda_mais.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import br.edu.ifrn.estuda_mais.model.Tarefa;
import br.edu.ifrn.estuda_mais.model.TipoTarefa;

public interface TarefaRepository extends JpaRepository<Tarefa, Long> {

    // Quantidade de tarefas do usuário, concluídas ou não
    long countByUsuarioIdAndConcluida(Long usuarioId, boolean concluida);

    // Tarefas não concluídas com data de entrega anterior a hoje
    @Query("select count(t) from Tarefa t "
         + "where t.usuario.id = :usuarioId and t.concluida = false and t.dataEntrega < :hoje")
    long contarAtrasadas(@Param("usuarioId") Long usuarioId, @Param("hoje") LocalDate hoje);
    
    long countByMateriaId(Long materiaId);

    long countByMateriaIdAndConcluida(Long materiaId, boolean concluida);

    List<Tarefa> findByMateriaIdAndUsuarioIdOrderByDataEntregaAsc(Long materiaId, Long usuarioId);
    // Próximas tarefas pendentes (de hoje em diante), da mais próxima para a mais distante
    @Query("select t from Tarefa t join fetch t.materia "
         + "where t.usuario.id = :usuarioId and t.concluida = false and t.dataEntrega >= :hoje "
         + "order by t.dataEntrega asc, t.id asc")
    List<Tarefa> proximas(@Param("usuarioId") Long usuarioId,
                          @Param("hoje") LocalDate hoje,
                          Pageable limite);

    // Mesma consulta, filtrando por tipo (ex.: PROVA)
    @Query("select t from Tarefa t join fetch t.materia "
         + "where t.usuario.id = :usuarioId and t.tipo = :tipo and t.concluida = false "
         + "and t.dataEntrega >= :hoje "
         + "order by t.dataEntrega asc, t.id asc")
    List<Tarefa> proximasPorTipo(@Param("usuarioId") Long usuarioId,
                                 @Param("tipo") TipoTarefa tipo,
                                 @Param("hoje") LocalDate hoje,
                                 Pageable limite);

    // Todas as tarefas do usuário (a matéria já vem carregada, evita consultas extras)
    @Query("select t from Tarefa t join fetch t.materia "
         + "where t.usuario.id = :usuarioId order by t.dataEntrega asc, t.id asc")
    List<Tarefa> listarDoUsuario(@Param("usuarioId") Long usuarioId);

    // Busca SEMPRE filtrando pelo dono
    Optional<Tarefa> findByIdAndUsuarioId(Long id, Long usuarioId);

    // Tarefas do usuário dentro de um período (usado pelo calendário)
    @Query("select t from Tarefa t join fetch t.materia "
         + "where t.usuario.id = :usuarioId and t.dataEntrega between :inicio and :fim "
         + "order by t.dataEntrega asc, t.id asc")
    List<Tarefa> listarPorPeriodo(@Param("usuarioId") Long usuarioId,
                                  @Param("inicio") LocalDate inicio,
                                  @Param("fim") LocalDate fim);

    // Tarefas não concluídas até uma data limite (usado no contador do menu)
    long countByUsuarioIdAndConcluidaFalseAndDataEntregaLessThanEqual(Long usuarioId, LocalDate limite);

    // Todas as tarefas pendentes do usuário, da data mais antiga para a mais distante
    @Query("select t from Tarefa t join fetch t.materia "
         + "where t.usuario.id = :usuarioId and t.concluida = false "
         + "order by t.dataEntrega asc, t.id asc")
    List<Tarefa> listarPendentes(@Param("usuarioId") Long usuarioId);

    boolean existsByUsuarioIdAndAtividadeId(Long usuarioId, Long atividadeId);

    long countByAtividadeId(Long atividadeId);

    long countByAtividadeIdAndConcluida(Long atividadeId, boolean concluida);

    List<Tarefa> findByAtividadeId(Long atividadeId);

    // Tarefas geradas pelas atividades de uma turma (para o acompanhamento do professor)
    @Query("select t from Tarefa t join fetch t.usuario where t.atividade.turma.id = :turmaId")
    List<Tarefa> listarDaTurma(@Param("turmaId") Long turmaId);
}