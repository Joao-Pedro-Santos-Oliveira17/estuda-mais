package br.edu.ifrn.estuda_mais.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import br.edu.ifrn.estuda_mais.model.TipoAtividade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AtividadeForm {

    @NotBlank(message = "Informe o título da atividade.")
    @Size(max = 150, message = "O título pode ter no máximo 150 caracteres.")
    private String titulo;

    @Size(max = 1000, message = "A descrição pode ter no máximo 1000 caracteres.")
    private String descricao;

    @NotNull(message = "Escolha o tipo.")
    private TipoAtividade tipo = TipoAtividade.ATIVIDADE;

    @NotBlank(message = "Informe a matéria (disciplina).")
    @Size(max = 100, message = "A matéria pode ter no máximo 100 caracteres.")
    private String disciplina;

    @NotNull(message = "Informe a data de entrega.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dataEntrega;

    // Usado só na criação (a turma não pode ser trocada depois)
    private Long turmaId;

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public TipoAtividade getTipo() { return tipo; }
    public void setTipo(TipoAtividade tipo) { this.tipo = tipo; }
    public String getDisciplina() { return disciplina; }
    public void setDisciplina(String disciplina) { this.disciplina = disciplina; }
    public LocalDate getDataEntrega() { return dataEntrega; }
    public void setDataEntrega(LocalDate dataEntrega) { this.dataEntrega = dataEntrega; }
    public Long getTurmaId() { return turmaId; }
    public void setTurmaId(Long turmaId) { this.turmaId = turmaId; }
}