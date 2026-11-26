package com.paquelibre.modelo;

import com.paquelibre.estados.EstadoEnvio;
import com.paquelibre.excepciones.GuiaInvalidaException;
import com.paquelibre.excepciones.PesoInvalidoException;

public class EnvioInternacional extends Envio implements Asegurable {
    public EnvioInternacional(String numeroGuia, String remitente, String destinatario, String destino,
                              double pesoReal, double largo, double ancho, double alto,
                              double valorDeclarado, EstadoEnvio estadoInicial)
            throws GuiaInvalidaException, PesoInvalidoException {
        super(numeroGuia, remitente, destinatario, destino, pesoReal, largo, ancho, alto, valorDeclarado, estadoInicial);
    }

    @Override
    public double getPesoMaximoPermitido() {
        return 30.0;
    }

    @Override
    public String getTipoServicio() {
        return "INTERNACIONAL";
    }

    @Override
    public double calcularFlete() {
        double base = 60000.0 + (12000.0 * calcularPesoFacturable());
        double arancel = getValorDeclarado() * 0.10;
        return base + arancel;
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
