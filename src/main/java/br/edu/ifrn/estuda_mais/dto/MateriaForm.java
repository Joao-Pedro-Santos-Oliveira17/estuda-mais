package br.edu.ifrn.estuda_mais.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class MateriaForm {

    @NotBlank(message = "Informe o nome da matéria.")
    @Size(max = 100, message = "O nome pode ter no máximo 100 caracteres.")
    private String nome;

    @NotBlank(message = "Escolha uma cor.")
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Cor inválida.")
    private String cor = "#3B82F6";

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCor() { return cor; }
    public void setCor(String cor) { this.cor = cor; }
}