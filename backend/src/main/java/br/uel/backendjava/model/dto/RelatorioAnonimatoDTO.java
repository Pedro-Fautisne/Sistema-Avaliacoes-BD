package br.uel.backendjava.model.dto;

import java.time.LocalDate;

public class RelatorioAnonimatoDTO {
    private Integer codigoAvaliacao;
    private String jogoAvaliado;
    private LocalDate dataAvaliacao;
    private int totalParticipantes;
    private int qtdAnonimos;
    private int qtdIdentificados;
    private double percentualAnonimato;

    public Integer getCodigoAvaliacao() {
        return codigoAvaliacao;
    }

    public void setCodigoAvaliacao(Integer codigoAvaliacao) {
        this.codigoAvaliacao = codigoAvaliacao;
    }

    public String getJogoAvaliado() {
        return jogoAvaliado;
    }

    public void setJogoAvaliado(String jogoAvaliado) {
        this.jogoAvaliado = jogoAvaliado;
    }

    public LocalDate getDataAvaliacao() {
        return dataAvaliacao;
    }

    public void setDataAvaliacao(LocalDate dataAvaliacao) {
        this.dataAvaliacao = dataAvaliacao;
    }

    public int getTotalParticipantes() {
        return totalParticipantes;
    }

    public void setTotalParticipantes(int totalParticipantes) {
        this.totalParticipantes = totalParticipantes;
    }

    public int getQtdAnonimos() {
        return qtdAnonimos;
    }

    public void setQtdAnonimos(int qtdAnonimos) {
        this.qtdAnonimos = qtdAnonimos;
    }

    public int getQtdIdentificados() {
        return qtdIdentificados;
    }

    public void setQtdIdentificados(int qtdIdentificados) {
        this.qtdIdentificados = qtdIdentificados;
    }

    public double getPercentualAnonimato() {
        return percentualAnonimato;
    }

    public void setPercentualAnonimato(double percentualAnonimato) {
        this.percentualAnonimato = percentualAnonimato;
    }
}