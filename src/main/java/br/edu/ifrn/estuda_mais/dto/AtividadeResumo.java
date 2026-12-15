package br.edu.ifrn.estuda_mais.dto;

import br.edu.ifrn.estuda_mais.model.Atividade;

public class AtividadeResumo {

    private final Atividade atividade;
    private final long totalEstudantes;   // quantos receberam a tarefa
    private final long concluidas;        // quantos já concluíram

    public AtividadeResumo(Atividade atividade, long totalEstudantes, long concluidas) {
        this.atividade = atividade;
        this.totalEstudantes = totalEstudantes;
        this.concluidas = concluidas;
    }

    public Atividade getAtividade() { return atividade; }
    public long getTotalEstudantes() { return totalEstudantes; }
    public long getConcluidas() { return concluidas; }
}