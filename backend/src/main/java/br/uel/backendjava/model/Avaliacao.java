package br.uel.backendjava.model;

import java.time.LocalDate;

/**
 * Entidade que representa a tabela avaliacao.
 */
public class Avaliacao {
    private Integer codigo;
    private String jogoAvaliado;
    private LocalDate dataAvaliacao;
    private String descricao;

    public Avaliacao() {
    }

    public Avaliacao(Integer codigo, String jogoAvaliado, LocalDate dataAvaliacao, String descricao) {
        this.codigo = codigo;
        this.jogoAvaliado = jogoAvaliado;
        this.dataAvaliacao = dataAvaliacao;
        this.descricao = descricao;
    }

    public Integer getCodigo() {
        return codigo;
    }

    public void setCodigo(Integer codigo) {
        this.codigo = codigo;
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
}
