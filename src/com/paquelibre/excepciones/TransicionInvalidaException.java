package com.paquelibre.excepciones;

public class TransicionInvalidaException extends Exception {
    public TransicionInvalidaException(String mensaje) {
        super(mensaje);
    }
}