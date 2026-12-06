package br.uel.backendjava.model;

/**
 * Entidade que representa a tabela usuario (3FN).
 */
public class Usuario {
    private String email;
    private String nome;
    private Integer idade;
    private String genero;

    public Usuario() {
    }

    public Usuario(String email, String nome, Integer idade, String genero) {
        this.email = email;
        this.nome = nome;
        this.idade = idade;
        this.genero = genero;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Integer getIdade() {
        return idade;
    }

    public void setIdade(Integer idade) {
        this.idade = idade;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }
}
