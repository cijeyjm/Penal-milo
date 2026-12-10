package cl.duoc.penalmilo.dao;

import cl.duoc.penalmilo.conexion.ConexionBD;
import cl.duoc.penalmilo.model.Pabellon;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PabellonDAOImpl implements PabellonDAO {

    @Override
    public List<Pabellon> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT codigo, nombre, nivel_seguridad FROM pabellon ORDER BY codigo";
        List<Pabellon> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Pabellon(rs.getString("codigo"), rs.getString("nombre"),
                        rs.getString("nivel_seguridad")));
            }
            return lista;

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de pabellones.", e);
        }
    }

    @Override
    public boolean existe(String codigo) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM pabellon WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible verificar el código del pabellón.", e);
        }
    }

    @Override
    public void insertar(Pabellon pabellon) throws PersistenciaException {
        String sql = "INSERT INTO pabellon (codigo, nombre, nivel_seguridad) VALUES (?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pabellon.getCodigo());
            ps.setString(2, pabellon.getNombre());
            ps.setString(3, pabellon.getNivelSeguridad());
            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se registró el pabellón " + pabellon.getCodigo()
                        + ": la base de datos no reportó filas afectadas.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el pabellón.", e);
        }
    }

    @Override
    public void actualizar(Pabellon pabellon) throws PersistenciaException {
        String sql = "UPDATE pabellon SET nombre = ?, nivel_seguridad = ? WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pabellon.getNombre());
            ps.setString(2, pabellon.getNivelSeguridad());
            ps.setString(3, pabellon.getCodigo());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se actualizó ningún dato: el pabellón "
                        + pabellon.getCodigo() + " no existe.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar el pabellón.", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM pabellon WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se eliminó ningún pabellón: el código "
                        + codigo + " no existe.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el pabellón.", e);
        }
    }
}
