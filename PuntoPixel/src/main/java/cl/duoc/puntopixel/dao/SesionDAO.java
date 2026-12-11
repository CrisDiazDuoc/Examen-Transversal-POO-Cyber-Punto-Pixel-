package cl.duoc.puntopixel.dao;

import cl.duoc.puntopixel.model.Sesion;
import java.util.List;

public interface SesionDAO {
    List<Sesion> obtenerTodos() throws PersistenciaException;
    void insertar(Sesion sesion) throws PersistenciaException;
    void actualizar(Sesion sesion) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;
}
