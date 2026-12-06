package br.uel.backendjava.model.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * Payload de criação de avaliação com lista inicial de enunciados de questões.
 */
public class AvaliacaoRequestDTO {
    private String jogoAvaliado;
    private LocalDate dataAvaliacao;
    private String descricao;
    private List<String> enunciadosQuestoes;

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

    public List<String> getEnunciadosQuestoes() {
        return enunciadosQuestoes;
    }

    public void setEnunciadosQuestoes(List<String> enunciadosQuestoes) {
        this.enunciadosQuestoes = enunciadosQuestoes;
    }
}
