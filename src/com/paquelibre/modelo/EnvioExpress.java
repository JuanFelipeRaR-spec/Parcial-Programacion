package com.paquelibre.modelo;

import com.paquelibre.estados.EstadoEnvio;
import com.paquelibre.excepciones.GuiaInvalidaException;
import com.paquelibre.excepciones.PesoInvalidoException;

public class EnvioExpress extends Envio implements Asegurable {
    public EnvioExpress(String numeroGuia, String remitente, String destinatario, String destino,
                        double pesoReal, double largo, double ancho, double alto,
                        double valorDeclarado, EstadoEnvio estadoInicial)
            throws GuiaInvalidaException, PesoInvalidoException {
        super(numeroGuia, remitente, destinatario, destino, pesoReal, largo, ancho, alto, valorDeclarado, estadoInicial);
    }

    @Override
    public String getTipoServicio() {
        return "EXPRESS";
    }

    @Override
    public double calcularFlete() {
        return 15000.0 + (3500.0 * calcularPesoFacturable());
    }

    @Override
    public double calcularSeguro() {
        return Math.max(5000.0, getValorDeclarado() * 0.01);
    }

    @Override
    public double obtenerSeguro() {
        return calcularSeguro();
    }
}
