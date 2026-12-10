package cl.duoc.penalmilo.dao;

import cl.duoc.penalmilo.model.Pabellon;

import java.util.List;

public interface PabellonDAO {

    List<Pabellon> obtenerTodos() throws PersistenciaException;

    boolean existe(String codigo) throws PersistenciaException;

    void insertar(Pabellon pabellon) throws PersistenciaException;

    void actualizar(Pabellon pabellon) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;
}
