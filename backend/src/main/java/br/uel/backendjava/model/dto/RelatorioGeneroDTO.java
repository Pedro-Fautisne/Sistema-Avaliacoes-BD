package br.uel.backendjava.model.dto;

public class RelatorioGeneroDTO {
    private String genero;
    private int totalUsuarios;
    private int usuariosConvocados;
    private double percentualUsuarios;

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public int getTotalUsuarios() {
        return totalUsuarios;
    }

    public void setTotalUsuarios(int totalUsuarios) {
        this.totalUsuarios = totalUsuarios;
    }

    public int getUsuariosConvocados() {
        return usuariosConvocados;
    }

    public void setUsuariosConvocados(int usuariosConvocados) {
        this.usuariosConvocados = usuariosConvocados;
    }

    public double getPercentualUsuarios() {
        return percentualUsuarios;
    }

    public void setPercentualUsuarios(double percentualUsuarios) {
        this.percentualUsuarios = percentualUsuarios;
    }
}