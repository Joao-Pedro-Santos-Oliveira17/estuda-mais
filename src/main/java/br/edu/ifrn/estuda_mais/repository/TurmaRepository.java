package br.edu.ifrn.estuda_mais.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.edu.ifrn.estuda_mais.model.Turma;

public interface TurmaRepository extends JpaRepository<Turma, Long> {

    List<Turma> findByProfessorIdOrderByNomeAsc(Long professorId);

    // Busca SEMPRE filtrando pelo professor dono
    Optional<Turma> findByIdAndProfessorId(Long id, Long professorId);

    Optional<Turma> findByCodigoAcessoIgnoreCase(String codigoAcesso);

    boolean existsByCodigoAcesso(String codigoAcesso);

    // Turmas em que o estudante está matriculado (relação N:N)
    @Query("select t from Turma t join fetch t.professor join t.estudantes e "
         + "where e.id = :estudanteId order by t.nome asc")
    List<Turma> listarDoEstudante(@Param("estudanteId") Long estudanteId);
}