package br.uel.backendjava.model;

/**
 * Entidade associativa entre Questão e Avaliação.
 */
public class QuestaoEmAvaliacao {
    private String enunciadoQuestao;
    private Integer codigoAvaliacao;

    public QuestaoEmAvaliacao() {
    }

    public QuestaoEmAvaliacao(String enunciadoQuestao, Integer codigoAvaliacao) {
        this.enunciadoQuestao = enunciadoQuestao;
        this.codigoAvaliacao = codigoAvaliacao;
    }

    public String getEnunciadoQuestao() {
        return enunciadoQuestao;
    }

    public void setEnunciadoQuestao(String enunciadoQuestao) {
        this.enunciadoQuestao = enunciadoQuestao;
    }

    public Integer getCodigoAvaliacao() {
        return codigoAvaliacao;
    }

    public void setCodigoAvaliacao(Integer codigoAvaliacao) {
        this.codigoAvaliacao = codigoAvaliacao;
    }
}
