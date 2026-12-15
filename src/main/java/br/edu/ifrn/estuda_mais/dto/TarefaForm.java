package br.edu.ifrn.estuda_mais.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import br.edu.ifrn.estuda_mais.model.Prioridade;
import br.edu.ifrn.estuda_mais.model.TipoTarefa;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class TarefaForm {

    @NotBlank(message = "Informe o título da tarefa.")
    @Size(max = 150, message = "O título pode ter no máximo 150 caracteres.")
    private String titulo;

    @Size(max = 1000, message = "A descrição pode ter no máximo 1000 caracteres.")
    private String descricao;

    @NotNull(message = "Escolha o tipo.")
    private TipoTarefa tipo = TipoTarefa.TAREFA;

    @NotNull(message = "Informe a data de entrega.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dataEntrega;

    @NotNull(message = "Escolha a prioridade.")
    private Prioridade prioridade = Prioridade.MEDIA;

    @NotNull(message = "Escolha uma matéria.")
    private Long materiaId;

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public TipoTarefa getTipo() { return tipo; }
    public void setTipo(TipoTarefa tipo) { this.tipo = tipo; }
    public LocalDate getDataEntrega() { return dataEntrega; }
    public void setDataEntrega(LocalDate dataEntrega) { this.dataEntrega = dataEntrega; }
    public Prioridade getPrioridade() { return prioridade; }
    public void setPrioridade(Prioridade prioridade) { this.prioridade = prioridade; }
    public Long getMateriaId() { return materiaId; }
    public void setMateriaId(Long materiaId) { this.materiaId = materiaId; }
}