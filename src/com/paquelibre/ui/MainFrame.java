package com.paquelibre.ui;

import com.paquelibre.excepciones.GuiaInvalidaException;
import com.paquelibre.excepciones.PersistenciaException;
import com.paquelibre.excepciones.PesoInvalidoException;
import com.paquelibre.excepciones.TransicionInvalidaException;
import com.paquelibre.modelo.CambioEstado;
import com.paquelibre.modelo.Envio;
import com.paquelibre.modelo.EnvioEstandar;
import com.paquelibre.modelo.EnvioExpress;
import com.paquelibre.modelo.EnvioInternacional;
import com.paquelibre.modelo.ResumenEstado;
import com.paquelibre.persistencia.EnvioDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class MainFrame extends JFrame {
    private final EnvioDAO dao;
    private final DefaultTableModel modeloTabla;
    private final JTable tabla;
    private List<Envio> enviosCargados = new ArrayList<>();

    private final JComboBox<String> cmbTipo;
    private final JTextField txtGuia;
    private final JTextField txtRemitente;
    private final JTextField txtDestinatario;
    private final JTextField txtDestino;
    private final JTextField txtPeso;
    private final JTextField txtLargo;
    private final JTextField txtAncho;
    private final JTextField txtAlto;
    private final JTextField txtValorDeclarado;
    private final JTextField txtGuiaHistorial;

    public MainFrame(EnvioDAO dao) {
        this.dao = dao;
        setTitle("PaqueLibre — Gestión de Envíos (Patrón State + JDBC)");
        setSize(1120, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JPanel panelForm = new JPanel(new GridLayout(3, 6, 8, 6));
        panelForm.setBorder(BorderFactory.createTitledBorder("Datos del Envío"));

        cmbTipo = new JComboBox<>(new String[]{"ESTANDAR", "EXPRESS", "INTERNACIONAL"});
        txtGuia = new JTextField();
        txtRemitente = new JTextField();
        txtDestinatario = new JTextField();
        txtDestino = new JTextField();
        txtPeso = new JTextField();
        txtLargo = new JTextField();
        txtAncho = new JTextField();
        txtAlto = new JTextField();
        txtValorDeclarado = new JTextField("0");

        cmbTipo.addActionListener(e -> actualizarCamposSegunTipo());

        panelForm.add(new JLabel("Tipo Servicio:"));
        panelForm.add(cmbTipo);
        panelForm.add(new JLabel("Número Guía (PL-000000):"));
        panelForm.add(txtGuia);
        panelForm.add(new JLabel("Remitente:"));
        panelForm.add(txtRemitente);

        panelForm.add(new JLabel("Destinatario:"));
        panelForm.add(txtDestinatario);
        panelForm.add(new JLabel("Ciudad / País Destino:"));
        panelForm.add(txtDestino);
        panelForm.add(new JLabel("Peso Real (kg):"));
        panelForm.add(txtPeso);

        panelForm.add(new JLabel("Dimensiones L × A × H (cm):"));
        JPanel panelDims = new JPanel(new GridLayout(1, 3, 4, 0));
        panelDims.add(txtLargo);
        panelDims.add(txtAncho);
        panelDims.add(txtAlto);
        panelForm.add(panelDims);

        panelForm.add(new JLabel("Valor Declarado ($):"));
        panelForm.add(txtValorDeclarado);
        panelForm.add(new JLabel(""));
        panelForm.add(new JLabel(""));

        add(panelForm, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(new Object[]{
            "Guía", "Tipo", "Remitente", "Destinatario", "Destino",
            "Peso Real", "Peso Fact.", "Flete ($)", "Seguro ($)", "Total ($)", "Estado"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla = new JTable(modeloTabla);
        tabla.getSelectionModel().addListSelectionListener(e -> cargarFilaEnFormulario());
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel panelSur = new JPanel(new GridLayout(3, 1, 4, 4));

        JPanel panelCrud = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
        JButton btnGuardar = new JButton("Guardar Nuevo");
        JButton btnEditar = new JButton("Guardar Edición");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnLimpiar = new JButton("Limpiar Formulario");

        btnGuardar.addActionListener(e -> guardarNuevo());
        btnEditar.addActionListener(e -> editarSeleccionado());
        btnEliminar.addActionListener(e -> eliminarSeleccionado());
        btnLimpiar.addActionListener(e -> limpiarFormulario());

        panelCrud.add(btnGuardar);
        panelCrud.add(btnEditar);
        panelCrud.add(btnEliminar);
        panelCrud.add(btnLimpiar);

        JPanel panelState = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
        panelState.setBorder(BorderFactory.createTitledBorder("Cambio de Estado (Patrón State)"));
        JButton btnEnRuta = new JButton("Pasar a EnRuta");
        JButton btnEntregado = new JButton("Pasar a Entregado");
        JButton btnDevuelto = new JButton("Pasar a Devuelto");

        btnEnRuta.addActionListener(e -> cambiarEstado("EN_RUTA"));
        btnEntregado.addActionListener(e -> cambiarEstado("ENTREGADO"));
        btnDevuelto.addActionListener(e -> cambiarEstado("DEVUELTO"));

        panelState.add(btnEnRuta);
        panelState.add(btnEntregado);
        panelState.add(btnDevuelto);

        JPanel panelConsultas = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
        panelConsultas.setBorder(BorderFactory.createTitledBorder("Consultas de Negocio"));
        JButton btnResumenEstado = new JButton("Consulta A: Envíos y Total por Estado");
        txtGuiaHistorial = new JTextField(10);
        JButton btnHistorialGuia = new JButton("Consulta B: Historial de Guía");

        btnResumenEstado.addActionListener(e -> mostrarResumenPorEstado());
        btnHistorialGuia.addActionListener(e -> mostrarHistorialPorGuia());

        panelConsultas.add(btnResumenEstado);
        panelConsultas.add(new JLabel("Guía:"));
        panelConsultas.add(txtGuiaHistorial);
        panelConsultas.add(btnHistorialGuia);

        panelSur.add(panelCrud);
        panelSur.add(panelState);
        panelSur.add(panelConsultas);
        add(panelSur, BorderLayout.SOUTH);

        actualizarCamposSegunTipo();
        refrescarTabla();
    }

    private void actualizarCamposSegunTipo() {
        String tipo = (String) cmbTipo.getSelectedItem();
        boolean asegurable = "EXPRESS".equals(tipo) || "INTERNACIONAL".equals(tipo);
        txtValorDeclarado.setEnabled(asegurable);
        if (!asegurable && txtValorDeclarado.getText().trim().isEmpty()) {
            txtValorDeclarado.setText("0");
        }
    }

    private Envio obtenerEnvioSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila >= 0 && fila < enviosCargados.size()) {
            return enviosCargados.get(fila);
        }
        return null;
    }

    private void cargarFilaEnFormulario() {
        Envio seleccionado = obtenerEnvioSeleccionado();
        if (seleccionado != null) {
            cmbTipo.setSelectedItem(seleccionado.getTipoServicio());
            cmbTipo.setEnabled(false);
            txtGuia.setText(seleccionado.getNumeroGuia());
            txtGuia.setEnabled(false);
            txtRemitente.setText(seleccionado.getRemitente());
            txtDestinatario.setText(seleccionado.getDestinatario());
            txtDestino.setText(seleccionado.getDestino());
            txtPeso.setText(String.valueOf(seleccionado.getPesoReal()));
            txtLargo.setText(String.valueOf(seleccionado.getLargo()));
            txtAncho.setText(String.valueOf(seleccionado.getAncho()));
            txtAlto.setText(String.valueOf(seleccionado.getAlto()));
            txtValorDeclarado.setText(String.valueOf(seleccionado.getValorDeclarado()));
            txtValorDeclarado.setEnabled(true);
            txtGuiaHistorial.setText(seleccionado.getNumeroGuia());
        }
    }

    private double parsearNumero(String texto, String campo) {
        try {
            return Double.parseDouble(texto.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo '" + campo + "' debe ser un número válido.");
        }
    }

    private void guardarNuevo() {
        try {
            String tipo = (String) cmbTipo.getSelectedItem();
            String guia = txtGuia.getText();
            String remitente = txtRemitente.getText();
            String destinatario = txtDestinatario.getText();
            String destino = txtDestino.getText();
            double peso = parsearNumero(txtPeso.getText(), "Peso real");
            double largo = parsearNumero(txtLargo.getText(), "Largo");
            double ancho = parsearNumero(txtAncho.getText(), "Ancho");
            double alto = parsearNumero(txtAlto.getText(), "Alto");
            double valor = txtValorDeclarado.getText().trim().isEmpty()
                    ? 0.0
                    : parsearNumero(txtValorDeclarado.getText(), "Valor declarado");

            Envio nuevo = switch (tipo) {
                case "EXPRESS" -> new EnvioExpress(guia, remitente, destinatario, destino, peso, largo, ancho, alto, valor, null);
                case "INTERNACIONAL" -> new EnvioInternacional(guia, remitente, destinatario, destino, peso, largo, ancho, alto, valor, null);
                default -> new EnvioEstandar(guia, remitente, destinatario, destino, peso, largo, ancho, alto, valor, null);
            };

            dao.guardar(nuevo);
            refrescarTabla();
            limpiarFormulario();
            JOptionPane.showMessageDialog(this, "Envío guardado correctamente.");
        } catch (GuiaInvalidaException | PesoInvalidoException | PersistenciaException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de Validación", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void editarSeleccionado() {
        try {
            Envio seleccionado = obtenerEnvioSeleccionado();
            if (seleccionado == null) {
                throw new IllegalArgumentException("Selecciona un envío de la tabla para editar.");
            }
            double nuevoPeso = parsearNumero(txtPeso.getText(), "Peso real");
            double nuevoLargo = parsearNumero(txtLargo.getText(), "Largo");
            double nuevoAncho = parsearNumero(txtAncho.getText(), "Ancho");
            double nuevoAlto = parsearNumero(txtAlto.getText(), "Alto");
            double nuevoValor = parsearNumero(txtValorDeclarado.getText(), "Valor declarado");

            seleccionado.corregirPesoYDimensiones(nuevoPeso, nuevoLargo, nuevoAncho, nuevoAlto);
            seleccionado.setRemitente(txtRemitente.getText());
            seleccionado.setDestinatario(txtDestinatario.getText());
            seleccionado.setDestino(txtDestino.getText());
            seleccionado.setValorDeclarado(nuevoValor);

            dao.actualizarDatos(seleccionado);
            refrescarTabla();
            limpiarFormulario();
            JOptionPane.showMessageDialog(this, "Envío actualizado correctamente.");
        } catch (TransicionInvalidaException | PesoInvalidoException | PersistenciaException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo editar", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void eliminarSeleccionado() {
        try {
            Envio seleccionado = obtenerEnvioSeleccionado();
            if (seleccionado == null) {
                throw new IllegalArgumentException("Selecciona un envío de la tabla para eliminar.");
            }
            int confirmacion = JOptionPane.showConfirmDialog(
                    this,
                    "¿Seguro que deseas eliminar el envío " + seleccionado.getNumeroGuia() + "?",
                    "Confirmar eliminación",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirmacion == JOptionPane.YES_OPTION) {
                dao.eliminar(seleccionado.getNumeroGuia());
                refrescarTabla();
                limpiarFormulario();
            }
        } catch (PersistenciaException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void cambiarEstado(String destinoEstado) {
        try {
            Envio seleccionado = obtenerEnvioSeleccionado();
            if (seleccionado == null) {
                throw new IllegalArgumentException("Selecciona un envío de la tabla para cambiar su estado.");
            }
            String guiaActual = seleccionado.getNumeroGuia();
            switch (destinoEstado) {
                case "EN_RUTA" -> seleccionado.pasarAEnRuta();
                case "ENTREGADO" -> seleccionado.pasarAEntregado();
                case "DEVUELTO" -> seleccionado.pasarADevuelto();
            }
            dao.actualizarEstado(seleccionado);
            refrescarTabla();
            reseleccionarGuia(guiaActual);
            JOptionPane.showMessageDialog(this, "Estado cambiado a: " + seleccionado.getNombreEstado());
        } catch (TransicionInvalidaException | PersistenciaException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Transición no permitida", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void reseleccionarGuia(String guia) {
        for (int i = 0; i < enviosCargados.size(); i++) {
            if (enviosCargados.get(i).getNumeroGuia().equals(guia)) {
                tabla.setRowSelectionInterval(i, i);
                break;
            }
        }
    }

    private void mostrarResumenPorEstado() {
        try {
            List<ResumenEstado> resumen = dao.consultarResumenPorEstado();
            StringBuilder sb = new StringBuilder("=== ENVÍOS Y TOTAL FACTURADO POR ESTADO ===\n\n");
            for (ResumenEstado r : resumen) {
                sb.append(String.format("%-12s -> Cantidad: %d | Total facturado: $%,.0f%n",
                        r.getEstado(), r.getCantidadEnvios(), r.getTotalFacturado()));
            }
            JOptionPane.showMessageDialog(this, sb.toString(), "Consulta A: Resumen por Estado", JOptionPane.INFORMATION_MESSAGE);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de consulta", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarHistorialPorGuia() {
        try {
            String guia = txtGuiaHistorial.getText().trim();
            if (guia.isEmpty()) {
                throw new IllegalArgumentException("Escribe una guía para consultar su historial.");
            }
            List<CambioEstado> historial = dao.consultarHistorialPorGuia(guia);
            if (historial.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No se encontró historial para la guía " + guia);
                return;
            }
            StringBuilder sb = new StringBuilder("=== HISTORIAL DE ESTADOS: " + guia + " ===\n\n");
            for (CambioEstado c : historial) {
                sb.append("• ").append(c.getFechaHora()).append("  ->  ").append(c.getEstado()).append("\n");
            }
            JOptionPane.showMessageDialog(this, sb.toString(), "Consulta B: Historial de Guía", JOptionPane.INFORMATION_MESSAGE);
        } catch (PersistenciaException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de consulta", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void refrescarTabla() {
        try {
            modeloTabla.setRowCount(0);
            enviosCargados = dao.listarTodos();
            for (Envio e : enviosCargados) {
                modeloTabla.addRow(new Object[]{
                    e.getNumeroGuia(),
                    e.getTipoServicio(),
                    e.getRemitente(),
                    e.getDestinatario(),
                    e.getDestino(),
                    e.getPesoReal() + " kg",
                    e.calcularPesoFacturable() + " kg",
                    String.format("$%,.0f", e.calcularFlete()),
                    String.format("$%,.0f", e.obtenerSeguro()),
                    String.format("$%,.0f", e.calcularTotal()),
                    e.getNombreEstado()
                });
            }
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de base de datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarFormulario() {
        tabla.clearSelection();
        cmbTipo.setEnabled(true);
        txtGuia.setEnabled(true);
        txtGuia.setText("");
        txtRemitente.setText("");
        txtDestinatario.setText("");
        txtDestino.setText("");
        txtPeso.setText("");
        txtLargo.setText("");
        txtAncho.setText("");
        txtAlto.setText("");
        txtValorDeclarado.setText("0");
        actualizarCamposSegunTipo();
    }
}
