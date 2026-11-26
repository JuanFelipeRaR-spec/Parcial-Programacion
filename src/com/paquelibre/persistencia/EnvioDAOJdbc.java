package com.paquelibre.persistencia;

import com.paquelibre.estados.EstadoEnvio;
import com.paquelibre.estados.EstadoFactory;
import com.paquelibre.excepciones.GuiaInvalidaException;
import com.paquelibre.excepciones.PersistenciaException;
import com.paquelibre.excepciones.PesoInvalidoException;
import com.paquelibre.modelo.CambioEstado;
import com.paquelibre.modelo.Envio;
import com.paquelibre.modelo.EnvioEstandar;
import com.paquelibre.modelo.EnvioExpress;
import com.paquelibre.modelo.EnvioInternacional;
import com.paquelibre.modelo.ResumenEstado;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EnvioDAOJdbc implements EnvioDAO {
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String ahora() {
        return LocalDateTime.now().format(FORMATO_FECHA);
    }

    private Envio reconstruirEnvio(ResultSet rs) throws SQLException, GuiaInvalidaException, PesoInvalidoException {
        String guia = rs.getString("numero_guia");
        String tipo = rs.getString("tipo_servicio");
        String remitente = rs.getString("remitente");
        String destinatario = rs.getString("destinatario");
        String destino = rs.getString("destino");
        double pesoReal = rs.getDouble("peso_real");
        double largo = rs.getDouble("largo");
        double ancho = rs.getDouble("ancho");
        double alto = rs.getDouble("alto");
        double valorDeclarado = rs.getDouble("valor_declarado");
        EstadoEnvio estado = EstadoFactory.desdeNombre(rs.getString("estado_actual"));

        return switch (tipo) {
            case "EXPRESS" -> new EnvioExpress(guia, remitente, destinatario, destino, pesoReal, largo, ancho, alto, valorDeclarado, estado);
            case "INTERNACIONAL" -> new EnvioInternacional(guia, remitente, destinatario, destino, pesoReal, largo, ancho, alto, valorDeclarado, estado);
            default -> new EnvioEstandar(guia, remitente, destinatario, destino, pesoReal, largo, ancho, alto, valorDeclarado, estado);
        };
    }

    @Override
    public void guardar(Envio envio) throws PersistenciaException {
        String sqlEnvio = """
                INSERT INTO envios (numero_guia, tipo_servicio, remitente, destinatario, destino,
                                    peso_real, largo, ancho, alto, valor_declarado, estado_actual)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        String sqlHistorial = "INSERT INTO historial_estados (numero_guia, estado, fecha_hora) VALUES (?, ?, ?)";

        try (Connection conn = ConexionDB.obtenerConexion()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psEnvio = conn.prepareStatement(sqlEnvio);
                 PreparedStatement psHist = conn.prepareStatement(sqlHistorial)) {

                psEnvio.setString(1, envio.getNumeroGuia());
                psEnvio.setString(2, envio.getTipoServicio());
                psEnvio.setString(3, envio.getRemitente());
                psEnvio.setString(4, envio.getDestinatario());
                psEnvio.setString(5, envio.getDestino());
                psEnvio.setDouble(6, envio.getPesoReal());
                psEnvio.setDouble(7, envio.getLargo());
                psEnvio.setDouble(8, envio.getAncho());
                psEnvio.setDouble(9, envio.getAlto());
                psEnvio.setDouble(10, envio.getValorDeclarado());
                psEnvio.setString(11, envio.getNombreEstado());
                psEnvio.executeUpdate();

                psHist.setString(1, envio.getNumeroGuia());
                psHist.setString(2, envio.getNombreEstado());
                psHist.setString(3, ahora());
                psHist.executeUpdate();

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar el envío (verifica que la guía no esté repetida).", e);
        }
    }

    @Override
    public List<Envio> listarTodos() throws PersistenciaException {
        List<Envio> lista = new ArrayList<>();
        String sql = "SELECT * FROM envios ORDER BY numero_guia ASC";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(reconstruirEnvio(rs));
            }
            return lista;
        } catch (SQLException | GuiaInvalidaException | PesoInvalidoException e) {
            throw new PersistenciaException("Error al consultar los envíos en la base de datos.", e);
        }
    }

    @Override
    public void actualizarDatos(Envio envio) throws PersistenciaException {
        String sql = """
                UPDATE envios
                SET remitente = ?, destinatario = ?, destino = ?,
                    peso_real = ?, largo = ?, ancho = ?, alto = ?, valor_declarado = ?
                WHERE numero_guia = ?
                """;
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, envio.getRemitente());
            ps.setString(2, envio.getDestinatario());
            ps.setString(3, envio.getDestino());
            ps.setDouble(4, envio.getPesoReal());
            ps.setDouble(5, envio.getLargo());
            ps.setDouble(6, envio.getAncho());
            ps.setDouble(7, envio.getAlto());
            ps.setDouble(8, envio.getValorDeclarado());
            ps.setString(9, envio.getNumeroGuia());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar los datos del envío.", e);
        }
    }

    @Override
    public void actualizarEstado(Envio envio) throws PersistenciaException {
        String sqlUpdate = "UPDATE envios SET estado_actual = ? WHERE numero_guia = ?";
        String sqlHist = "INSERT INTO historial_estados (numero_guia, estado, fecha_hora) VALUES (?, ?, ?)";

        try (Connection conn = ConexionDB.obtenerConexion()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psUpd = conn.prepareStatement(sqlUpdate);
                 PreparedStatement psHist = conn.prepareStatement(sqlHist)) {

                psUpd.setString(1, envio.getNombreEstado());
                psUpd.setString(2, envio.getNumeroGuia());
                psUpd.executeUpdate();

                psHist.setString(1, envio.getNumeroGuia());
                psHist.setString(2, envio.getNombreEstado());
                psHist.setString(3, ahora());
                psHist.executeUpdate();

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar el cambio de estado.", e);
        }
    }

    @Override
    public void eliminar(String numeroGuia) throws PersistenciaException {
        String sql = "DELETE FROM envios WHERE numero_guia = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, numeroGuia);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el envío.", e);
        }
    }

    @Override
    public List<ResumenEstado> consultarResumenPorEstado() throws PersistenciaException {
        Map<String, Integer> conteos = new LinkedHashMap<>();
        Map<String, Double> totales = new LinkedHashMap<>();
        for (String est : List.of("Registrado", "EnRuta", "Entregado", "Devuelto")) {
            conteos.put(est, 0);
            totales.put(est, 0.0);
        }

        for (Envio e : listarTodos()) {
            String est = e.getNombreEstado();
            conteos.put(est, conteos.getOrDefault(est, 0) + 1);
            totales.put(est, totales.getOrDefault(est, 0.0) + e.calcularTotal());
        }

        List<ResumenEstado> resumen = new ArrayList<>();
        for (String est : conteos.keySet()) {
            resumen.add(new ResumenEstado(est, conteos.get(est), totales.get(est)));
        }
        return resumen;
    }

    @Override
    public List<CambioEstado> consultarHistorialPorGuia(String numeroGuia) throws PersistenciaException {
        List<CambioEstado> historial = new ArrayList<>();
        String sql = "SELECT numero_guia, estado, fecha_hora FROM historial_estados WHERE numero_guia = ? ORDER BY id ASC";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, numeroGuia.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    historial.add(new CambioEstado(
                            rs.getString("numero_guia"),
                            rs.getString("estado"),
                            rs.getString("fecha_hora")
                    ));
                }
            }
            return historial;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar el historial de la guía.", e);
        }
    }
}
