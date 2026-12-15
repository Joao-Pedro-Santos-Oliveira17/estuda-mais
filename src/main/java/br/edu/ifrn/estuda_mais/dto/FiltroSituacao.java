package br.edu.ifrn.estuda_mais.dto;

public enum FiltroSituacao {
    TODAS("Todas"), PENDENTES("Pendentes"), CONCLUIDAS("Concluídas"), ATRASADAS("Atrasadas");

    private final String rotulo;

    FiltroSituacao(String rotulo) { this.rotulo = rotulo; }

    public String getRotulo() { return rotulo; }

    /** Converte o texto da URL; qualquer valor inválido vira TODAS. */
    public static FiltroSituacao de(String valor) {
        try {
            return valueOf(valor.trim().toUpperCase());
        } catch (Exception e) {
            return TODAS;
        }
    }
}