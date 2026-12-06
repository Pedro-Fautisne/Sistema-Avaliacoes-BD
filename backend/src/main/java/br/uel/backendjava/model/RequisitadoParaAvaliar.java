package br.uel.backendjava.model;

/**
 * Entidade que representa quem foi requisitado para avaliar uma avaliação e se optou por anonimato.
 */
public class RequisitadoParaAvaliar {
    private String emailAvaliador;
    private Integer codigoAvaliacao;
    private Boolean anonimato;

    public RequisitadoParaAvaliar() {
    }

    public RequisitadoParaAvaliar(String emailAvaliador, Integer codigoAvaliacao, Boolean anonimato) {
        this.emailAvaliador = emailAvaliador;
        this.codigoAvaliacao = codigoAvaliacao;
        this.anonimato = anonimato;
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

    public Boolean getAnonimato() {
        return anonimato;
    }

    public void setAnonimato(Boolean anonimato) {
        this.anonimato = anonimato;
    }
}
