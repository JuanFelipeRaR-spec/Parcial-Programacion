package com.paquelibre.modelo;

public class CambioEstado {
    private final String numeroGuia;
    private final String estado;
    private final String fechaHora;

    public CambioEstado(String numeroGuia, String estado, String fechaHora) {
        this.numeroGuia = numeroGuia;
        this.estado = estado;
        this.fechaHora = fechaHora;
    }

    public String getNumeroGuia() { return numeroGuia; }
    public String getEstado() { return estado; }
    public String getFechaHora() { return fechaHora; }
}