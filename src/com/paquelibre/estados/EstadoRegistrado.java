package com.paquelibre.estados;

import com.paquelibre.excepciones.PesoInvalidoException;
import com.paquelibre.excepciones.TransicionInvalidaException;
import com.paquelibre.modelo.Envio;

public class EstadoRegistrado implements EstadoEnvio {
    @Override
    public String getNombre() {
        return "REGISTRADO";
    }

    @Override
    public void pasarAEnRuta(Envio envio) {
        envio.asignarEstadoInterno(new EstadoEnRuta());
    }

    @Override
    public void pasarAEntregado(Envio envio) throws TransicionInvalidaException {
        throw new TransicionInvalidaException("Un envío REGISTRADO no puede pasar directo a ENTREGADO sin pasar por EN_RUTA.");
    }

    @Override
    public void pasarADevuelto(Envio envio) throws TransicionInvalidaException {
        throw new TransicionInvalidaException("Un envío REGISTRADO no puede pasar directo a DEVUELTO.");
    }

    @Override
    public void corregirPesoYDimensiones(Envio envio, double pesoReal, double largo, double ancho, double alto)
            throws PesoInvalidoException {
        envio.aplicarPesoYDimensionesInterno(pesoReal, largo, ancho, alto);
    }
}