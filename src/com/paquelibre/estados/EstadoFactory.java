package com.paquelibre.estados;

public class EstadoFactory {
    private EstadoFactory() {
    }

    public static EstadoEnvio desdeNombre(String nombre) {
        if (nombre == null) {
            return new EstadoRegistrado();
        }
        return switch (nombre.trim()) {
            case "EnRuta" -> new EstadoEnRuta();
            case "Entregado" -> new EstadoEntregado();
            case "Devuelto" -> new EstadoDevuelto();
            default -> new EstadoRegistrado();
        };
    }
}
