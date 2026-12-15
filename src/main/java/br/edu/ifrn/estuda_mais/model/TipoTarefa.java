package br.edu.ifrn.estuda_mais.model;

public enum TipoTarefa {
    TAREFA("Tarefa"), TRABALHO("Trabalho"), PROVA("Prova"), ESTUDO("Estudo");

    private final String rotulo;

    TipoTarefa(String rotulo) { this.rotulo = rotulo; }

    public String getRotulo() { return rotulo; }
}