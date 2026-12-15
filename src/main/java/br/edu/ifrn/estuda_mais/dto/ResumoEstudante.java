package br.edu.ifrn.estuda_mais.dto;

import java.util.List;

import br.edu.ifrn.estuda_mais.model.Tarefa;

public class ResumoEstudante {

    private final String saudacao;
    private final long pendentes;
    private final long concluidas;
    private final long atrasadas;
    private final long total;
    private final int percentual;
    private final List<Tarefa> proximasProvas;
    private final List<Tarefa> proximasAtividades;

    public ResumoEstudante(String saudacao, long pendentes, long concluidas, long atrasadas,
                           long total, int percentual,
                           List<Tarefa> proximasProvas, List<Tarefa> proximasAtividades) {
        this.saudacao = saudacao;
        this.pendentes = pendentes;
        this.concluidas = concluidas;
        this.atrasadas = atrasadas;
        this.total = total;
        this.percentual = percentual;
        this.proximasProvas = proximasProvas;
        this.proximasAtividades = proximasAtividades;
    }

    public String getSaudacao() { return saudacao; }
    public long getPendentes() { return pendentes; }
    public long getConcluidas() { return concluidas; }
    public long getAtrasadas() { return atrasadas; }
    public long getTotal() { return total; }
    public int getPercentual() { return percentual; }
    public List<Tarefa> getProximasProvas() { return proximasProvas; }
    public List<Tarefa> getProximasAtividades() { return proximasAtividades; }
}