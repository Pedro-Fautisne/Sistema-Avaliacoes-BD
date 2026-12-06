package br.uel.backendjava.model.dto;

import java.util.List;

/**
 * Payload enviado pelo front-end ao responder uma avaliação (escala 1-5 e texto livre).
 */
public class SubmissaoRespostaDTO {
    private String emailAvaliador;
    private Boolean anonimato;
    private List<ItemRespostaEscala> respostasEscala;
    private List<ItemRespostaLivre> respostasLivre;

    public static class ItemRespostaEscala {
        private String enunciadoQuestao;
        private Integer respostaNumero;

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

    public static class ItemRespostaLivre {
        private String enunciadoQuestao;
        private String respostaTexto;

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

    public String getEmailAvaliador() {
        return emailAvaliador;
    }

    public void setEmailAvaliador(String emailAvaliador) {
        this.emailAvaliador = emailAvaliador;
    }

    public Boolean getAnonimato() {
        return anonimato;
    }

    public void setAnonimato(Boolean anonimato) {
        this.anonimato = anonimato;
    }

    public List<ItemRespostaEscala> getRespostasEscala() {
        return respostasEscala;
    }

    public void setRespostasEscala(List<ItemRespostaEscala> respostasEscala) {
        this.respostasEscala = respostasEscala;
    }

    public List<ItemRespostaLivre> getRespostasLivre() {
        return respostasLivre;
    }

    public void setRespostasLivre(List<ItemRespostaLivre> respostasLivre) {
        this.respostasLivre = respostasLivre;
    }
}
