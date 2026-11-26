package com.paquelibre.persistencia;

import com.paquelibre.excepciones.PersistenciaException;
import com.paquelibre.modelo.CambioEstado;
import com.paquelibre.modelo.Envio;
import com.paquelibre.modelo.ResumenEstado;
import java.util.List;

public interface EnvioDAO {
    void guardar(Envio envio) throws PersistenciaException;
    List<Envio> listarTodos() throws PersistenciaException;
    void actualizarDatos(Envio envio) throws PersistenciaException;
    void actualizarEstado(Envio envio) throws PersistenciaException;
    void eliminar(String numeroGuia) throws PersistenciaException;
    List<ResumenEstado> consultarResumenPorEstado() throws PersistenciaException;
    List<CambioEstado> consultarHistorialPorGuia(String numeroGuia) throws PersistenciaException;
}
