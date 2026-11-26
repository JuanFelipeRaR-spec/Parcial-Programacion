package com.paquelibre.modelo;

import com.paquelibre.estados.EstadoEnvio;
import com.paquelibre.excepciones.GuiaInvalidaException;
import com.paquelibre.excepciones.PesoInvalidoException;

public class EnvioEstandar extends Envio {
    public EnvioEstandar(String numeroGuia, String remitente, String destinatario, String destino,
                         double pesoReal, double largo, double ancho, double alto,
                         double valorDeclarado, EstadoEnvio estadoInicial)
            throws GuiaInvalidaException, PesoInvalidoException {
        super(numeroGuia, remitente, destinatario, destino, pesoReal, largo, ancho, alto, valorDeclarado, estadoInicial);
    }

    @Override
    public String getTipoServicio() {
        return "ESTANDAR";
    }

    @Override
    public double calcularFlete() {
        return 8000.0 + (2000.0 * calcularPesoFacturable());
    }
}