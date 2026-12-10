package cl.duoc.penalmilo.dao;

import cl.duoc.penalmilo.model.Recluso;

import java.util.List;

public interface ReclusoDAO {

    List<Recluso> obtenerTodos() throws PersistenciaException;

    boolean existe(String codigo) throws PersistenciaException;

    int contarPorPabellon(String codigoPabellon) throws PersistenciaException;

    void insertar(Recluso recluso) throws PersistenciaException;

    void actualizar(Recluso recluso) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;
}
