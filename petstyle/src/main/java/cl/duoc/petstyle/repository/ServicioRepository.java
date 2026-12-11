package cl.duoc.petstyle.repository;

import cl.duoc.petstyle.dao.PersistenciaException;
import cl.duoc.petstyle.dao.ServicioDAO;
import cl.duoc.petstyle.model.Dueno;
import cl.duoc.petstyle.model.Servicio;

import java.util.List;

public class ServicioRepository {
    private ServicioDAO dao;

    public ServicioRepository(ServicioDAO dao) {
        this.dao = dao;
    }

    public List<Servicio> obtenerTodos() throws PersistenciaException {
        return dao.obtenerTodos();
    }

    public void insertar(Servicio servicio) throws PersistenciaException {
        dao.insertar(servicio);
    }

    public void actualizar (Servicio servicio) throws PersistenciaException {
        dao.actualizar(servicio);
    }

    public void eliminar(String codigo) throws PersistenciaException {
        dao.eliminar(codigo);
    }

    public void cambiarEstado(Servicio servicio) throws PersistenciaException {
        dao.cambiarEstado(servicio);
    }

    public List<Dueno> obtenerDuenos() throws PersistenciaException {
        return dao.obtenerDuenos();
    }
}
