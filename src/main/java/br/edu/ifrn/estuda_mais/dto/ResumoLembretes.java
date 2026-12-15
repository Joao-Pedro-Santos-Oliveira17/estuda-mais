package br.edu.ifrn.estuda_mais.dto;

import java.util.List;

public class ResumoLembretes {

    private final List<ItemLembrete> atrasadas;
    private final List<ItemLembrete> deHoje;
    private final List<ItemLembrete> proximos;
    private final List<ItemLembrete> avaliacoes;

    public ResumoLembretes(List<ItemLembrete> atrasadas, List<ItemLembrete> deHoje,
                           List<ItemLembrete> proximos, List<ItemLembrete> avaliacoes) {
        this.atrasadas = atrasadas;
        this.deHoje = deHoje;
        this.proximos = proximos;
        this.avaliacoes = avaliacoes;
    }

    public List<ItemLembrete> getAtrasadas() { return atrasadas; }
    public List<ItemLembrete> getDeHoje() { return deHoje; }
    public List<ItemLembrete> getProximos() { return proximos; }
    public List<ItemLembrete> getAvaliacoes() { return avaliacoes; }

    public boolean isVazio() {
        return atrasadas.isEmpty() && deHoje.isEmpty() && proximos.isEmpty() && avaliacoes.isEmpty();
    }
}