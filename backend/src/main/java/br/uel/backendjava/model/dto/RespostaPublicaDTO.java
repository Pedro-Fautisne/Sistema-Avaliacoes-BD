package br.uel.backendjava.model.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Exibição pública de uma avaliação respondida, respeitando a flag anonimato.
 */
public class RespostaPublicaDTO {
    private String autorExibicao;
    private String emailExibicao;
    private boolean anonimato;
    private Double mediaAvaliador;
    private List<ItemRespostaPublica> itens = new ArrayList<>();

    public static class ItemRespostaPublica {
        private String enunciadoQuestao;
        private String tipo;
        private Integer respostaNumero;
        private String respostaTexto;

        public String getEnunciadoQuestao() {
            return enunciadoQuestao;
        }

        public void setEnunciadoQuestao(String enunciadoQuestao) {
            this.enunciadoQuestao = enunciadoQuestao;
        }

        public String getTipo() {
            return tipo;
        }

        public void setTipo(String tipo) {
            this.tipo = tipo;
        }

        public Integer getRespostaNumero() {
            return respostaNumero;
        }

        public void setRespostaNumero(Integer respostaNumero) {
            this.respostaNumero = respostaNumero;
        }

        public String getRespostaTexto() {
            return respostaTexto;
        }

        public void setRespostaTexto(String respostaTexto) {
            this.respostaTexto = respostaTexto;
        }
    }

    public String getAutorExibicao() {
        return autorExibicao;
    }

    public void setAutorExibicao(String autorExibicao) {
        this.autorExibicao = autorExibicao;
    }

    public String getEmailExibicao() {
        return emailExibicao;
    }

    public void setEmailExibicao(String emailExibicao) {
        this.emailExibicao = emailExibicao;
    }

    public boolean isAnonimato() {
        return anonimato;
    }

    public void setAnonimato(boolean anonimato) {
        this.anonimato = anonimato;
    }

    public Double getMediaAvaliador() {
        return mediaAvaliador;
    }

    public void setMediaAvaliador(Double mediaAvaliador) {
        this.mediaAvaliador = mediaAvaliador;
    }

    public List<ItemRespostaPublica> getItens() {
        return itens;
    }

    public void setItens(List<ItemRespostaPublica> itens) {
        this.itens = itens;
    }
}
