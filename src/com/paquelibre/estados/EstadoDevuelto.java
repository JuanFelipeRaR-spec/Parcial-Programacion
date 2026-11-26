package com.paquelibre.estados;

import com.paquelibre.excepciones.TransicionInvalidaException;
import com.paquelibre.modelo.Envio;

public class EstadoDevuelto implements EstadoEnvio {
    @Override
    public String getNombre() {
        return "DEVUELTO";
    }

    @Override
    public void pasarAEnRuta(Envio envio) throws TransicionInvalidaException {
        throw new TransicionInvalidaException("El envío está DEVUELTO (estado final) y no acepta cambios.");
    }

    @Override
    public void pasarAEntregado(Envio envio) throws TransicionInvalidaException {
        throw new TransicionInvalidaException("Un envío DEVUELTO (estado final) no puede pasar a ENTREGADO.");
    }

    @Override
    public void pasarADevuelto(Envio envio) throws TransicionInvalidaException {
        throw new TransicionInvalidaException("El envío ya está DEVUELTO.");
    }

    @Override
    public void corregirPesoYDimensiones(Envio envio, double pesoReal, double largo, double ancho, double alto)
            throws TransicionInvalidaException {
        throw new TransicionInvalidaException("No se pueden corregir datos de un envío DEVUELTO.");
    }
}