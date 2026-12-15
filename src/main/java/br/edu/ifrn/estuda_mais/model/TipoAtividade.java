package br.edu.ifrn.estuda_mais.model;

public enum TipoAtividade {
    ATIVIDADE("Atividade"), TRABALHO("Trabalho"), PROVA("Prova");

    private final String rotulo;

    TipoAtividade(String rotulo) { this.rotulo = rotulo; }

    public String getRotulo() { return rotulo; }
}