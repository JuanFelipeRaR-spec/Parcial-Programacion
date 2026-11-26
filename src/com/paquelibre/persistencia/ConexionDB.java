package com.paquelibre.persistencia;

import com.paquelibre.excepciones.PersistenciaException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexionDB {
    private static final String URL = "jdbc:sqlite:paquelibre.db";

    public static Connection obtenerConexion() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public static void inicializarBaseDatos() throws PersistenciaException {
        try {
            String scriptSql = Files.readString(Path.of("database", "schema.sql"));
            try (Connection conn = obtenerConexion(); Statement st = conn.createStatement()) {
                for (String sentencia : scriptSql.split(";")) {
                    String limpia = sentencia.trim();
                    if (!limpia.isEmpty()) {
                        st.execute(limpia + ";");
                    }
                }
            }
        } catch (IOException | SQLException e) {
            throw new PersistenciaException("Error al inicializar la base de datos desde database/schema.sql", e);
        }
    }
}
