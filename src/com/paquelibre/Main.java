package com.paquelibre;

import com.paquelibre.excepciones.PersistenciaException;
import com.paquelibre.persistencia.ConexionDB;
import com.paquelibre.persistencia.EnvioDAO;
import com.paquelibre.persistencia.EnvioDAOJdbc;
import com.paquelibre.ui.MainFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                ConexionDB.inicializarBaseDatos();
                EnvioDAO dao = new EnvioDAOJdbc();
                new MainFrame(dao).setVisible(true);
            } catch (PersistenciaException ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage(), "Error al iniciar PaqueLibre", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
