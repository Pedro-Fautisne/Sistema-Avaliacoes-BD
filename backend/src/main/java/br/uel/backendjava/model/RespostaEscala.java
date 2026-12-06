package br.uel.backendjava.model;

/**
 * Entidade que representa uma resposta numérica (1 a 5) na tabela resposta_escala.
 */
public class RespostaEscala {
    private String emailAvaliador;
    private Integer codigoAvaliacao;
    private String enunciadoQuestao;
    private Integer respostaNumero;

    public RespostaEscala() {
    }

    public RespostaEscala(String emailAvaliador, Integer codigoAvaliacao, String enunciadoQuestao, Integer respostaNumero) {
        this.emailAvaliador = emailAvaliador;
        this.codigoAvaliacao = codigoAvaliacao;
        this.enunciadoQuestao = enunciadoQuestao;
        this.respostaNumero = respostaNumero;
    }

    public String getEmailAvaliador() {
        return emailAvaliador;
    }

    public void setEmailAvaliador(String emailAvaliador) {
        this.emailAvaliador = emailAvaliador;
    }

    public Integer getCodigoAvaliacao() {
        return codigoAvaliacao;
    }

    public void setCodigoAvaliacao(Integer codigoAvaliacao) {
        this.codigoAvaliacao = codigoAvaliacao;
    }

    public String getEnunciadoQuestao() {
        return enunciadoQuestao;
    }

    public void setEnunciadoQuestao(String enunciadoQuestao) {
        this.enunciadoQuestao = enunciadoQuestao;
    }

    public Integer getRespostaNumero() {
        return respostaNumero;
    }

    public void setRespostaNumero(Integer respostaNumero) {
        this.respostaNumero = respostaNumero;
    }
}
