package com.paquelibre.estados;

import com.paquelibre.excepciones.PesoInvalidoException;
import com.paquelibre.excepciones.TransicionInvalidaException;
import com.paquelibre.modelo.Envio;

public interface EstadoEnvio {
    String getNombre();
    void pasarAEnRuta(Envio envio) throws TransicionInvalidaException;
    void pasarAEntregado(Envio envio) throws TransicionInvalidaException;
    void pasarADevuelto(Envio envio) throws TransicionInvalidaException;
    void corregirPesoYDimensiones(Envio envio, double pesoReal, double largo, double ancho, double alto)
            throws TransicionInvalidaException, PesoInvalidoException;
}