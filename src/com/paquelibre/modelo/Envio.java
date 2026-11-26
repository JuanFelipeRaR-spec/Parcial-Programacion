package com.paquelibre.modelo;

import com.paquelibre.estados.EstadoEnvio;
import com.paquelibre.estados.EstadoRegistrado;
import com.paquelibre.excepciones.GuiaInvalidaException;
import com.paquelibre.excepciones.PesoInvalidoException;
import com.paquelibre.excepciones.TransicionInvalidaException;

public abstract class Envio {
    private String numeroGuia;
    private String remitente;
    private String destinatario;
    private String destino;
    private double pesoReal;
    private double largo;
    private double ancho;
    private double alto;
    private double valorDeclarado;
    private EstadoEnvio estado;

    protected Envio(String numeroGuia, String remitente, String destinatario, String destino,
                    double pesoReal, double largo, double ancho, double alto,
                    double valorDeclarado, EstadoEnvio estadoInicial)
            throws GuiaInvalidaException, PesoInvalidoException {
        setNumeroGuia(numeroGuia);
        setRemitente(remitente);
        setDestinatario(destinatario);
        setDestino(destino);
        setPesoReal(pesoReal);
        setDimensiones(largo, ancho, alto);
        setValorDeclarado(valorDeclarado);
        this.estado = (estadoInicial != null) ? estadoInicial : new EstadoRegistrado();
    }

    public String getNumeroGuia() {
        return numeroGuia;
    }

    public void setNumeroGuia(String numeroGuia) throws GuiaInvalidaException {
        if (numeroGuia == null || !numeroGuia.trim().matches("^PL-\\d{6}$")) {
            throw new GuiaInvalidaException("La guía debe tener el formato PL- seguido de 6 dígitos (ej: PL-000101).");
        }
        this.numeroGuia = numeroGuia.trim();
    }

    public String getRemitente() {
        return remitente;
    }

    public void setRemitente(String remitente) {
        if (remitente == null || remitente.trim().isEmpty()) {
            throw new IllegalArgumentException("El remitente es obligatorio.");
        }
        this.remitente = remitente.trim();
    }

    public String getDestinatario() {
        return destinatario;
    }

    public void setDestinatario(String destinatario) {
        if (destinatario == null || destinatario.trim().isEmpty()) {
            throw new IllegalArgumentException("El destinatario es obligatorio.");
        }
        this.destinatario = destinatario.trim();
    }

    public String getDestino() {
        return destino;
    }

    public void setDestino(String destino) {
        if (destino == null || destino.trim().isEmpty()) {
            throw new IllegalArgumentException("La ciudad o país de destino es obligatorio.");
        }
        this.destino = destino.trim();
    }

    public double getPesoReal() {
        return pesoReal;
    }

    public double getPesoMaximoPermitido() {
        return 50.0;
    }

    public void setPesoReal(double pesoReal) throws PesoInvalidoException {
        double max = getPesoMaximoPermitido();
        if (pesoReal <= 0 || pesoReal > max) {
            throw new PesoInvalidoException(
                    "El peso real debe ser mayor que 0 y máximo " + (int) max + " kg para el servicio " + getTipoServicio() + "."
            );
        }
        this.pesoReal = pesoReal;
    }

    public double getLargo() {
        return largo;
    }

    public double getAncho() {
        return ancho;
    }

    public double getAlto() {
        return alto;
    }

    public void setDimensiones(double largo, double ancho, double alto) {
        if (largo <= 0 || ancho <= 0 || alto <= 0) {
            throw new IllegalArgumentException("Las dimensiones (largo, ancho y alto) deben ser mayores que 0.");
        }
        this.largo = largo;
        this.ancho = ancho;
        this.alto = alto;
    }

    public double getValorDeclarado() {
        return valorDeclarado;
    }

    public void setValorDeclarado(double valorDeclarado) {
        if (valorDeclarado < 0) {
            throw new IllegalArgumentException("El valor declarado debe ser mayor o igual a 0.");
        }
        this.valorDeclarado = valorDeclarado;
    }

    public EstadoEnvio getEstado() {
        return estado;
    }

    public String getNombreEstado() {
        return estado.getNombre();
    }

    public void asignarEstadoInterno(EstadoEnvio nuevoEstado) {
        this.estado = nuevoEstado;
    }

    public void aplicarCorreccionFisica(double nuevoPeso, double nuevoLargo, double nuevoAncho, double nuevoAlto)
            throws PesoInvalidoException {
        setPesoReal(nuevoPeso);
        setDimensiones(nuevoLargo, nuevoAncho, nuevoAlto);
    }

    public void pasarAEnRuta() throws TransicionInvalidaException {
        estado.pasarAEnRuta(this);
    }

    public void pasarAEntregado() throws TransicionInvalidaException {
        estado.pasarAEntregado(this);
    }

    public void pasarADevuelto() throws TransicionInvalidaException {
        estado.pasarADevuelto(this);
    }

    public void corregirPesoYDimensiones(double nuevoPeso, double nuevoLargo, double nuevoAncho, double nuevoAlto)
            throws TransicionInvalidaException, PesoInvalidoException {
        estado.corregirPesoYDimensiones(this, nuevoPeso, nuevoLargo, nuevoAncho, nuevoAlto);
    }

    public double calcularPesoVolumetrico() {
        return (largo * ancho * alto) / 5000.0;
    }

    public int calcularPesoFacturable() {
        double mayor = Math.max(pesoReal, calcularPesoVolumetrico());
        return (int) Math.ceil(mayor);
    }

    public abstract String getTipoServicio();

    public abstract double calcularFlete();

    public double obtenerSeguro() {
        return 0.0;
    }

    public double calcularTotal() {
        return calcularFlete() + obtenerSeguro();
    }

    public void aplicarPesoYDimensionesInterno(double pesoReal, double largo, double ancho, double alto)
            throws com.paquelibre.excepciones.PesoInvalidoException {
        setPesoReal(pesoReal);
        this.largo = largo;
        this.ancho = ancho;
        this.alto = alto;
    }
}