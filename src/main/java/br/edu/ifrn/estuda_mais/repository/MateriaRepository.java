package br.edu.ifrn.estuda_mais.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.ifrn.estuda_mais.model.Materia;

public interface MateriaRepository extends JpaRepository<Materia, Long> {

    List<Materia> findByUsuarioIdOrderByNomeAsc(Long usuarioId);

    // Busca SEMPRE filtrando pelo dono: impede acessar matérias de outros usuários
    Optional<Materia> findByIdAndUsuarioId(Long id, Long usuarioId);

    boolean existsByUsuarioIdAndNomeIgnoreCase(Long usuarioId, String nome);

    boolean existsByUsuarioIdAndNomeIgnoreCaseAndIdNot(Long usuarioId, String nome, Long id);
    
    Optional<Materia> findByUsuarioIdAndNomeIgnoreCase(Long usuarioId, String nome);
}