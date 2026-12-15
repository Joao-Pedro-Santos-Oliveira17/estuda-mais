package br.edu.ifrn.estuda_mais.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.edu.ifrn.estuda_mais.model.Atividade;

public interface AtividadeRepository extends JpaRepository<Atividade, Long> {

    @Query("select a from Atividade a join fetch a.turma "
         + "where a.professor.id = :professorId order by a.dataEntrega asc, a.id asc")
    List<Atividade> listarDoProfessor(@Param("professorId") Long professorId);

    List<Atividade> findByTurmaIdOrderByDataEntregaAscIdAsc(Long turmaId);

    // Busca SEMPRE filtrando pelo professor dono
    Optional<Atividade> findByIdAndProfessorId(Long id, Long professorId);
}