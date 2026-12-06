package br.uel.backendjava.model.dto;

import java.time.LocalDate;

public class RelatorioMediaJogoDTO {
    private int posicaoRanking;
    private Integer codigoAvaliacao;
    private String jogoAvaliado;
    private LocalDate dataAvaliacao;
    private String descricao;
    private int totalAvaliadores;
    private int totalRespostas;
    private double mediaAvaliacao;
    private double mediaDemaisJogos;
    private double diferencaDemais;

    public int getPosicaoRanking() {
        return posicaoRanking;
    }

    public void setPosicaoRanking(int posicaoRanking) {
        this.posicaoRanking = posicaoRanking;
    }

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

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public int getTotalAvaliadores() {
        return totalAvaliadores;
    }

    public void setTotalAvaliadores(int totalAvaliadores) {
        this.totalAvaliadores = totalAvaliadores;
    }

    public int getTotalRespostas() {
        return totalRespostas;
    }

    public void setTotalRespostas(int totalRespostas) {
        this.totalRespostas = totalRespostas;
    }

    public double getMediaAvaliacao() {
        return mediaAvaliacao;
    }

    public void setMediaAvaliacao(double mediaAvaliacao) {
        this.mediaAvaliacao = mediaAvaliacao;
    }

    public double getMediaDemaisJogos() {
        return mediaDemaisJogos;
    }

    public void setMediaDemaisJogos(double mediaDemaisJogos) {
        this.mediaDemaisJogos = mediaDemaisJogos;
    }

    public double getDiferencaDemais() {
        return diferencaDemais;
    }

    public void setDiferencaDemais(double diferencaDemais) {
        this.diferencaDemais = diferencaDemais;
    }
}