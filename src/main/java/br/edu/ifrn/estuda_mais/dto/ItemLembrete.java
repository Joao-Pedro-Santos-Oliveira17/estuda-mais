package br.edu.ifrn.estuda_mais.dto;

import br.edu.ifrn.estuda_mais.model.Tarefa;

public class ItemLembrete {

    private final Tarefa tarefa;
    private final long dias;      // negativo = atrasada
    private final String texto;   // ex.: "Hoje", "Amanhã", "Atrasada há 3 dias"

    public ItemLembrete(Tarefa tarefa, long dias, String texto) {
        this.tarefa = tarefa;
        this.dias = dias;
        this.texto = texto;
    }

    public Tarefa getTarefa() { return tarefa; }
    public long getDias() { return dias; }
    public String getTexto() { return texto; }
}