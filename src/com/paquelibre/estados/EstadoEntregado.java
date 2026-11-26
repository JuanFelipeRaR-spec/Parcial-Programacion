package com.paquelibre.estados;

import com.paquelibre.excepciones.TransicionInvalidaException;
import com.paquelibre.modelo.Envio;

public class EstadoEntregado implements EstadoEnvio {
    @Override
    public String getNombre() {
        return "Entregado";
    }

    @Override
    public void pasarAEnRuta(Envio envio) throws TransicionInvalidaException {
        throw new TransicionInvalidaException("El envío ya está Entregado (estado final) y no acepta cambios.");
    }

    @Override
    public void pasarAEntregado(Envio envio) throws TransicionInvalidaException {
        throw new TransicionInvalidaException("El envío ya está Entregado.");
    }

    @Override
    public void pasarADevuelto(Envio envio) throws TransicionInvalidaException {
        throw new TransicionInvalidaException("El envío ya está Entregado (estado final) y no puede devolverse.");
    }

    @Override
    public void corregirDatos(Envio envio, double nuevoPeso, double nuevoLargo, double nuevoAncho, double nuevoAlto)
            throws TransicionInvalidaException {
        throw new TransicionInvalidaException("No se pueden corregir datos de un envío Entregado.");
    }
}