package cl.duoc.petstyle.dao;

import cl.duoc.petstyle.model.Servicio;

import java.util.List;

public interface ServicioDAO {
    List<Servicio> obtenerTodos() throws PersistenciaException;
    void insertar(Servicio servicio) throws PersistenciaException;
    void actualizar(Servicio servicio) throws PersistenciaException;
}
