package br.edu.ifrn.estuda_mais.dto;

import br.edu.ifrn.estuda_mais.model.Turma;

public class TurmaResumo {

    private final Turma turma;
    private final long quantidadeEstudantes;

    public TurmaResumo(Turma turma, long quantidadeEstudantes) {
        this.turma = turma;
        this.quantidadeEstudantes = quantidadeEstudantes;
    }

    public Turma getTurma() { return turma; }
    public long getQuantidadeEstudantes() { return quantidadeEstudantes; }
}