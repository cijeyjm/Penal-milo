package cl.duoc.penalmilo.repository;

import cl.duoc.penalmilo.dao.PabellonDAO;
import cl.duoc.penalmilo.dao.PabellonDAOImpl;
import cl.duoc.penalmilo.dao.PersistenciaException;
import cl.duoc.penalmilo.dao.ReclusoDAO;
import cl.duoc.penalmilo.dao.ReclusoDAOImpl;
import cl.duoc.penalmilo.model.Pabellon;
import cl.duoc.penalmilo.model.Recluso;

import java.util.List;

public class PabellonRepository {

    private final PabellonDAO pabellonDAO;
    private final ReclusoDAO reclusoDAO;

    public PabellonRepository() {
        this(new PabellonDAOImpl(), new ReclusoDAOImpl());
    }

    public PabellonRepository(PabellonDAO pabellonDAO, ReclusoDAO reclusoDAO) {
        this.pabellonDAO = pabellonDAO;
        this.reclusoDAO = reclusoDAO;
    }

    public List<Pabellon> obtenerTodos() throws PersistenciaException {
        List<Pabellon> pabellones = pabellonDAO.obtenerTodos();
        List<Recluso> reclusos = reclusoDAO.obtenerTodos();

        for (Recluso recluso : reclusos) {
            for (Pabellon pabellon : pabellones) {
                if (pabellon.getCodigo().equals(recluso.getCodigoPabellon())) {
                    pabellon.agregarRecluso(recluso);
                }
            }
        }
        return pabellones;
    }

    public void registrar(Pabellon pabellon) throws PersistenciaException {
        if (pabellonDAO.existe(pabellon.getCodigo())) {
            throw new PersistenciaException("Ya existe un pabellón con el código "
                    + pabellon.getCodigo() + ". Usa un código distinto.");
        }
        pabellonDAO.insertar(pabellon);
    }

    public void actualizar(Pabellon pabellon) throws PersistenciaException {
        if (!pabellonDAO.existe(pabellon.getCodigo())) {
            throw new PersistenciaException("El pabellón " + pabellon.getCodigo() + " ya no existe.");
        }
        pabellonDAO.actualizar(pabellon);
    }

    public void eliminar(String codigo) throws PersistenciaException {
        if (reclusoDAO.contarPorPabellon(codigo) > 0) {
            throw new PersistenciaException("No se puede eliminar el pabellón " + codigo
                    + " porque tiene reclusos asignados. Traslada o elimina primero a sus reclusos.");
        }
        pabellonDAO.eliminar(codigo);
    }
}
