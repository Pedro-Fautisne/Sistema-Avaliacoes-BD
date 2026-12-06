package br.uel.backendjava.model.dto;

/**
 * Indicadores gerais do sistema para o cabeçalho/dashboard.
 */
public class ResumoGeralDTO {
    private int totalUsuarios;
    private int totalJogatinas;
    private int totalAvaliacoes;
    private int totalQuestoes;
    private int totalRespostasEscala;
    private int totalRespostasLivre;

    public int getTotalUsuarios() {
        return totalUsuarios;
    }

    public void setTotalUsuarios(int totalUsuarios) {
        this.totalUsuarios = totalUsuarios;
    }

    public int getTotalJogatinas() {
        return totalJogatinas;
    }

    public void setTotalJogatinas(int totalJogatinas) {
        this.totalJogatinas = totalJogatinas;
    }

    public int getTotalAvaliacoes() {
        return totalAvaliacoes;
    }

    public void setTotalAvaliacoes(int totalAvaliacoes) {
        this.totalAvaliacoes = totalAvaliacoes;
    }

    public int getTotalQuestoes() {
        return totalQuestoes;
    }

    public void setTotalQuestoes(int totalQuestoes) {
        this.totalQuestoes = totalQuestoes;
    }

    public int getTotalRespostasEscala() {
        return totalRespostasEscala;
    }

    public void setTotalRespostasEscala(int totalRespostasEscala) {
        this.totalRespostasEscala = totalRespostasEscala;
    }

    public int getTotalRespostasLivre() {
        return totalRespostasLivre;
    }

    public void setTotalRespostasLivre(int totalRespostasLivre) {
        this.totalRespostasLivre = totalRespostasLivre;
    }
}
