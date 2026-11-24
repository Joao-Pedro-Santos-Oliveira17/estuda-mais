package br.edu.ifrn.estuda_mais.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.ifrn.estuda_mais.model.Tarefa;

public interface TarefaRepository extends JpaRepository<Tarefa, Long> {
}