package com.paquelibre.estados;

import com.paquelibre.excepciones.TransicionInvalidaException;
import com.paquelibre.modelo.Envio;

public class EstadoEnRuta implements EstadoEnvio {
    @Override
    public String getNombre() {
        return "EnRuta";
    }

    @Override
    public void pasarAEnRuta(Envio envio) throws TransicionInvalidaException {
        throw new TransicionInvalidaException("El envío ya se encuentra en estado EnRuta.");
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
    public void corregirDatos(Envio envio, double nuevoPeso, double nuevoLargo, double nuevoAncho, double nuevoAlto)
            throws TransicionInvalidaException {
        throw new TransicionInvalidaException("No se pueden corregir peso ni dimensiones cuando el envío está EnRuta.");
    }
}
