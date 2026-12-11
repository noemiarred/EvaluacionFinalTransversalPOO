package cl.duoc.petstyle.dao;

import cl.duoc.petstyle.model.Dueno;
import cl.duoc.petstyle.model.Servicio;

import java.util.List;

public interface ServicioDAO {
    List<Servicio> obtenerTodos() throws PersistenciaException;
    void insertar(Servicio servicio) throws PersistenciaException;
    void actualizar(Servicio servicio) throws PersistenciaException;
    void eliminar (String codigo) throws PersistenciaException;
    void cambiarEstado(Servicio servicio) throws PersistenciaException;
    List<Dueno> obtenerDuenos() throws PersistenciaException;
}
