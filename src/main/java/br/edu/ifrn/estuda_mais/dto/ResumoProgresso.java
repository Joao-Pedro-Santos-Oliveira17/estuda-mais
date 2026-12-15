package br.edu.ifrn.estuda_mais.dto;

import java.util.List;

public class ResumoProgresso {

    private final long total;
    private final long concluidas;
    private final long pendentes;       // inclui as atrasadas
    private final long atrasadas;
    private final long noPrazo;         // pendentes que ainda não venceram
    private final int percentual;
    private final long concluidasUltimos7;
    private final long concluidasUltimos30;
    private final Integer entregaNoPrazoPercentual;   // null se ainda não há conclusões registradas
    private final List<ConclusaoDia> ultimosDias;
    private final List<ProgressoMateria> materias;

    public ResumoProgresso(long total, long concluidas, long pendentes, long atrasadas,
                           int percentual, long concluidasUltimos7, long concluidasUltimos30,
                           Integer entregaNoPrazoPercentual,
                           List<ConclusaoDia> ultimosDias, List<ProgressoMateria> materias) {
        this.total = total;
        this.concluidas = concluidas;
        this.pendentes = pendentes;
        this.atrasadas = atrasadas;
        this.noPrazo = pendentes - atrasadas;
        this.percentual = percentual;
        this.concluidasUltimos7 = concluidasUltimos7;
        this.concluidasUltimos30 = concluidasUltimos30;
        this.entregaNoPrazoPercentual = entregaNoPrazoPercentual;
        this.ultimosDias = ultimosDias;
        this.materias = materias;
    }

    public long getTotal() { return total; }
    public long getConcluidas() { return concluidas; }
    public long getPendentes() { return pendentes; }
    public long getAtrasadas() { return atrasadas; }
    public long getNoPrazo() { return noPrazo; }
    public int getPercentual() { return percentual; }
    public long getConcluidasUltimos7() { return concluidasUltimos7; }
    public long getConcluidasUltimos30() { return concluidasUltimos30; }
    public Integer getEntregaNoPrazoPercentual() { return entregaNoPrazoPercentual; }
    public List<ConclusaoDia> getUltimosDias() { return ultimosDias; }
    public List<ProgressoMateria> getMaterias() { return materias; }
}