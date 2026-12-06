package br.uel.backendjava.model;

import java.time.LocalDate;

/**
 * Entidade que representa a tabela jogatina (Email do Usuário, Jogo, Data).
 */
public class Jogatina {
    private String emailUsuario;
    private String jogo;
    private LocalDate dataJogatina;

    public Jogatina() {
    }

    public Jogatina(String emailUsuario, String jogo, LocalDate dataJogatina) {
        this.emailUsuario = emailUsuario;
        this.jogo = jogo;
        this.dataJogatina = dataJogatina;
    }

    public String getEmailUsuario() {
        return emailUsuario;
    }

    public void setEmailUsuario(String emailUsuario) {
        this.emailUsuario = emailUsuario;
    }

    public String getJogo() {
        return jogo;
    }

    public void setJogo(String jogo) {
        this.jogo = jogo;
    }

    public LocalDate getDataJogatina() {
        return dataJogatina;
    }

    public void setDataJogatina(LocalDate dataJogatina) {
        this.dataJogatina = dataJogatina;
    }
}
