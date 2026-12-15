package br.edu.ifrn.estuda_mais.dto;

public class EventoCalendario {

    private final Long id;
    private final String titulo;
    private final String data;        // formato yyyy-MM-dd
    private final String tipo;        // TAREFA, TRABALHO, PROVA ou ESTUDO
    private final String tipoRotulo;
    private final String materia;
    private final String cor;
    private final boolean concluida;
    private final boolean atrasada;

    public EventoCalendario(Long id, String titulo, String data, String tipo, String tipoRotulo,
                            String materia, String cor, boolean concluida, boolean atrasada) {
        this.id = id;
        this.titulo = titulo;
        this.data = data;
        this.tipo = tipo;
        this.tipoRotulo = tipoRotulo;
        this.materia = materia;
        this.cor = cor;
        this.concluida = concluida;
        this.atrasada = atrasada;
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getData() { return data; }
    public String getTipo() { return tipo; }
    public String getTipoRotulo() { return tipoRotulo; }
    public String getMateria() { return materia; }
    public String getCor() { return cor; }
    public boolean isConcluida() { return concluida; }
    public boolean isAtrasada() { return atrasada; }
}