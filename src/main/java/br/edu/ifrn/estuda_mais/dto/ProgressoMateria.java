package br.edu.ifrn.estuda_mais.dto;

public class ProgressoMateria {

    private final String nome;
    private final String cor;
    private final long total;
    private final long concluidas;
    private final int percentual;

    public ProgressoMateria(String nome, String cor, long total, long concluidas, int percentual) {
        this.nome = nome;
        this.cor = cor;
        this.total = total;
        this.concluidas = concluidas;
        this.percentual = percentual;
    }

    public String getNome() { return nome; }
    public String getCor() { return cor; }
    public long getTotal() { return total; }
    public long getConcluidas() { return concluidas; }
    public int getPercentual() { return percentual; }
}