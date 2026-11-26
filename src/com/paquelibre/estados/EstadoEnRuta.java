package com.paquelibre.estados;

import com.paquelibre.excepciones.TransicionInvalidaException;
import com.paquelibre.modelo.Envio;

public class EstadoEnRuta implements EstadoEnvio {
    @Override
    public String getNombre() {
        return "EN_RUTA";
    }

    @Override
    public void pasarAEnRuta(Envio envio) throws TransicionInvalidaException {
        throw new TransicionInvalidaException("El envío ya se encuentra en estado EN_RUTA.");
    }

    @Override
    public void pasarAEntregado(Envio envio) {
        envio.asignarEstadoInterno(new EstadoEntregado());
    }

    @Override
    public void pasarADevuelto(Envio envio) {
        envio.asignarEstadoInterno(new EstadoDevuelto());
    }

    @Override
    public void corregirPesoYDimensiones(Envio envio, double pesoReal, double largo, double ancho, double alto)
            throws TransicionInvalidaException {
        throw new TransicionInvalidaException("No se pueden corregir peso ni dimensiones cuando el envío está EN_RUTA.");
    }
}