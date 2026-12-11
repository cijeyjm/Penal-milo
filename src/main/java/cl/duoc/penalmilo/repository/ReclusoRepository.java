package cl.duoc.penalmilo.repository;

import cl.duoc.penalmilo.dao.PersistenciaException;
import cl.duoc.penalmilo.dao.ReclusoDAO;
import cl.duoc.penalmilo.dao.ReclusoDAOImpl;
import cl.duoc.penalmilo.model.Recluso;

import java.util.ArrayList;
import java.util.List;

public class ReclusoRepository {

    private static final String TODOS = "Todos";

    private final ReclusoDAO dao;

    public ReclusoRepository() {
        this(new ReclusoDAOImpl());
    }

    public ReclusoRepository(ReclusoDAO dao) {
        this.dao = dao;
    }

    public List<Recluso> obtenerTodos() throws PersistenciaException {
        return dao.obtenerTodos();
    }

    public void registrar(Recluso recluso) throws PersistenciaException {
        if (dao.existe(recluso.getCodigo())) {
            throw new PersistenciaException("Ya existe un recluso con el código "
                    + recluso.getCodigo() + ". Usa un código distinto.");
        }
        dao.insertar(recluso);
    }

    public void actualizar(Recluso recluso) throws PersistenciaException {
        if (!dao.existe(recluso.getCodigo())) {
            throw new PersistenciaException("El recluso " + recluso.getCodigo() + " ya no existe.");
        }
        dao.actualizar(recluso);
    }

    public void eliminar(String codigo) throws PersistenciaException {
        dao.eliminar(codigo);
    }

    public List<Recluso> buscar(String texto) throws PersistenciaException {
        return buscar(texto, TODOS);
    }

    public List<Recluso> buscar(String texto, String tipo) throws PersistenciaException {
        String buscado = (texto == null) ? "" : texto.trim().toLowerCase();
        boolean todosLosTipos = (tipo == null) || tipo.equals(TODOS);
        List<Recluso> resultado = new ArrayList<>();

        for (Recluso recluso : dao.obtenerTodos()) {
            boolean coincideTexto = recluso.getCodigo().toLowerCase().contains(buscado)
                    || recluso.getNombre().toLowerCase().contains(buscado);
            boolean coincideTipo = todosLosTipos || recluso.getTipo().equals(tipo);
            if (coincideTexto && coincideTipo) {
                resultado.add(recluso);
            }
        }
        return resultado;
    }
}
