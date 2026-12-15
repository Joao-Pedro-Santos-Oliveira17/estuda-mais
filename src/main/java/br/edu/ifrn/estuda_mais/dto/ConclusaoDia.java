package br.edu.ifrn.estuda_mais.dto;

public class ConclusaoDia {

    private final String data;      // yyyy-MM-dd
    private final String rotulo;    // dd/MM
    private final long quantidade;

    public ConclusaoDia(String data, String rotulo, long quantidade) {
        this.data = data;
        this.rotulo = rotulo;
        this.quantidade = quantidade;
    }

    public String getData() { return data; }
    public String getRotulo() { return rotulo; }
    public long getQuantidade() { return quantidade; }
}