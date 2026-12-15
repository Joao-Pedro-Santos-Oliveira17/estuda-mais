package br.edu.ifrn.estuda_mais.dto;

public class LinhaEstudanteTurma {

    private final String nome;
    private final String email;
    private final long concluidas;
    private final long total;

    public LinhaEstudanteTurma(String nome, String email, long concluidas, long total) {
        this.nome = nome;
        this.email = email;
        this.concluidas = concluidas;
        this.total = total;
    }

    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public long getConcluidas() { return concluidas; }
    public long getTotal() { return total; }
}