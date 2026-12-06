package br.uel.backendjava.model.dto;

import java.time.LocalDate;

/**
 * Representa um jogador elegível ou já requisitado para uma avaliação.
 */
public class RequisicaoAvaliadorDTO {
    private String emailAvaliador;
    private String nomeAvaliador;
    private LocalDate dataJogatina;
    private boolean anonimato;
    private boolean requisitado;
    private boolean jaRespondeu;

    public String getEmailAvaliador() {
        return emailAvaliador;
    }

    public void setEmailAvaliador(String emailAvaliador) {
        this.emailAvaliador = emailAvaliador;
    }

    public String getNomeAvaliador() {
        return nomeAvaliador;
    }

    public void setNomeAvaliador(String nomeAvaliador) {
        this.nomeAvaliador = nomeAvaliador;
    }

    public LocalDate getDataJogatina() {
        return dataJogatina;
    }

    public void setDataJogatina(LocalDate dataJogatina) {
        this.dataJogatina = dataJogatina;
    }

    public boolean isAnonimato() {
        return anonimato;
    }

    public void setAnonimato(boolean anonimato) {
        this.anonimato = anonimato;
    }

    public boolean isRequisitado() {
        return requisitado;
    }

    public void setRequisitado(boolean requisitado) {
        this.requisitado = requisitado;
    }

    public boolean isJaRespondeu() {
        return jaRespondeu;
    }

    public void setJaRespondeu(boolean jaRespondeu) {
        this.jaRespondeu = jaRespondeu;
    }
}
