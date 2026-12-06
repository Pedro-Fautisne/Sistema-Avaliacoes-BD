package br.uel.backendjava.model.dto;

import br.uel.backendjava.model.Questao;

import java.time.LocalDate;
import java.util.List;

/**
 * Visão detalhada de uma avaliação com questões vinculadas, métricas e elegibilidade do usuário ativo.
 */
public class AvaliacaoDetalheDTO {
    private Integer codigo;
    private String jogoAvaliado;
    private LocalDate dataAvaliacao;
    private String descricao;
    private List<Questao> questoes;
    private int totalAvaliadores;
    private int totalRequisitados;
    private Double mediaNotas;
    private boolean usuarioJogou;
    private boolean usuarioRequisitado;
    private boolean usuarioJaRespondeu;
    private Boolean usuarioAnonimato;

    public Integer getCodigo() {
        return codigo;
    }

    public void setCodigo(Integer codigo) {
        this.codigo = codigo;
    }

    public String getJogoAvaliado() {
        return jogoAvaliado;
    }

    public void setJogoAvaliado(String jogoAvaliado) {
        this.jogoAvaliado = jogoAvaliado;
    }

    public LocalDate getDataAvaliacao() {
        return dataAvaliacao;
    }

    public void setDataAvaliacao(LocalDate dataAvaliacao) {
        this.dataAvaliacao = dataAvaliacao;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public List<Questao> getQuestoes() {
        return questoes;
    }

    public void setQuestoes(List<Questao> questoes) {
        this.questoes = questoes;
    }

    public int getTotalAvaliadores() {
        return totalAvaliadores;
    }

    public void setTotalAvaliadores(int totalAvaliadores) {
        this.totalAvaliadores = totalAvaliadores;
    }

    public int getTotalRequisitados() {
        return totalRequisitados;
    }

    public void setTotalRequisitados(int totalRequisitados) {
        this.totalRequisitados = totalRequisitados;
    }

    public Double getMediaNotas() {
        return mediaNotas;
    }

    public void setMediaNotas(Double mediaNotas) {
        this.mediaNotas = mediaNotas;
    }

    public boolean isUsuarioJogou() {
        return usuarioJogou;
    }

    public void setUsuarioJogou(boolean usuarioJogou) {
        this.usuarioJogou = usuarioJogou;
    }

    public boolean isUsuarioRequisitado() {
        return usuarioRequisitado;
    }

    public void setUsuarioRequisitado(boolean usuarioRequisitado) {
        this.usuarioRequisitado = usuarioRequisitado;
    }

    public boolean isUsuarioJaRespondeu() {
        return usuarioJaRespondeu;
    }

    public void setUsuarioJaRespondeu(boolean usuarioJaRespondeu) {
        this.usuarioJaRespondeu = usuarioJaRespondeu;
    }

    public Boolean getUsuarioAnonimato() {
        return usuarioAnonimato;
    }

    public void setUsuarioAnonimato(Boolean usuarioAnonimato) {
        this.usuarioAnonimato = usuarioAnonimato;
    }
}
