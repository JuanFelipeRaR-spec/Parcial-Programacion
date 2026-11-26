package com.paquelibre.estados;

import com.paquelibre.excepciones.PesoInvalidoException;
import com.paquelibre.excepciones.TransicionInvalidaException;
import com.paquelibre.modelo.Envio;

public class EstadoRegistrado implements EstadoEnvio {
    @Override
    public String getNombre() {
        return "Registrado";
    }

    @Override
    public void pasarAEnRuta(Envio envio) {
        envio.asignarEstadoInterno(new EstadoEnRuta());
    }

    @Override
    public void pasarAEntregado(Envio envio) throws TransicionInvalidaException {
        throw new TransicionInvalidaException("Un envío en estado Registrado no puede pasar directamente a Entregado.");
    }

    @Override
    public void pasarADevuelto(Envio envio) throws TransicionInvalidaException {
        throw new TransicionInvalidaException("Un envío en estado Registrado no puede pasar directamente a Devuelto.");
    }

    @Override
    public void corregirDatos(Envio envio, double nuevoPeso, double nuevoLargo, double nuevoAncho, double nuevoAlto)
            throws PesoInvalidoException {
        envio.aplicarCorreccionFisica(nuevoPeso, nuevoLargo, nuevoAncho, nuevoAlto);
    }
}
