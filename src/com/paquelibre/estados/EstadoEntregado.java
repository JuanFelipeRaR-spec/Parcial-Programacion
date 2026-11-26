package com.paquelibre.estados;

import com.paquelibre.excepciones.TransicionInvalidaException;
import com.paquelibre.modelo.Envio;

public class EstadoEntregado implements EstadoEnvio {
    @Override
    public String getNombre() {
        return "ENTREGADO";
    }

    @Override
    public void pasarAEnRuta(Envio envio) throws TransicionInvalidaException {
        throw new TransicionInvalidaException("El envío ya está ENTREGADO (estado final) y no acepta cambios.");
    }

    @Override
    public void pasarAEntregado(Envio envio) throws TransicionInvalidaException {
        throw new TransicionInvalidaException("El envío ya está ENTREGADO.");
    }

    @Override
    public void pasarADevuelto(Envio envio) throws TransicionInvalidaException {
        throw new TransicionInvalidaException("El envío ya está ENTREGADO (estado final) y no puede devolverse.");
    }

    @Override
    public void corregirPesoYDimensiones(Envio envio, double pesoReal, double largo, double ancho, double alto)
            throws TransicionInvalidaException {
        throw new TransicionInvalidaException("No se pueden modificar datos de un envío ENTREGADO.");
    }
}