package br.uel.backendjava.model;

/**
 * Entidade que representa uma resposta textual na tabela resposta_livre.
 */
public class RespostaLivre {
    private String emailAvaliador;
    private Integer codigoAvaliacao;
    private String enunciadoQuestao;
    private String respostaTexto;

    public RespostaLivre() {
    }

    public RespostaLivre(String emailAvaliador, Integer codigoAvaliacao, String enunciadoQuestao, String respostaTexto) {
        this.emailAvaliador = emailAvaliador;
        this.codigoAvaliacao = codigoAvaliacao;
        this.enunciadoQuestao = enunciadoQuestao;
        this.respostaTexto = respostaTexto;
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

    public String getRespostaTexto() {
        return respostaTexto;
    }

    public void setRespostaTexto(String respostaTexto) {
        this.respostaTexto = respostaTexto;
    }
}
