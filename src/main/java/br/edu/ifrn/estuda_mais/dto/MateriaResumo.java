package br.edu.ifrn.estuda_mais.dto;

import br.edu.ifrn.estuda_mais.model.Materia;

public class MateriaResumo {

    private final Materia materia;
    private final long total;
    private final long pendentes;

    public MateriaResumo(Materia materia, long total, long pendentes) {
        this.materia = materia;
        this.total = total;
        this.pendentes = pendentes;
    }

    public Materia getMateria() { return materia; }
    public long getTotal() { return total; }
    public long getPendentes() { return pendentes; }
}