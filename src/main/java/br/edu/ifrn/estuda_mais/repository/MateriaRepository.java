package br.edu.ifrn.estuda_mais.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.ifrn.estuda_mais.model.Materia;

public interface MateriaRepository extends JpaRepository<Materia, Long> {
}
