package br.uel.backendjava.model;

/**
 * Entidade que representa a tabela questao ('escala' ou 'livre').
 */
public class Questao {
    private String enunciado;
    private String tipo;

    public Questao() {
    }

    public Questao(String enunciado, String tipo) {
        this.enunciado = enunciado;
        this.tipo = tipo;
    }

    public String getEnunciado() {
        return enunciado;
    }

    public void setEnunciado(String enunciado) {
        this.enunciado = enunciado;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
}
