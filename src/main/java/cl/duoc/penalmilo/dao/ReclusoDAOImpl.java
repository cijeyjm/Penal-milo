package cl.duoc.penalmilo.dao;

import cl.duoc.penalmilo.conexion.ConexionBD;
import cl.duoc.penalmilo.model.Condenado;
import cl.duoc.penalmilo.model.Preventivo;
import cl.duoc.penalmilo.model.Recluso;
import cl.duoc.penalmilo.model.Reincidente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;


public class ReclusoDAOImpl implements ReclusoDAO {

    private static final int ID_PREVENTIVO = 1;
    private static final int ID_CONDENADO = 2;
    private static final int ID_REINCIDENTE = 3;

    @Override
    public List<Recluso> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT codigo, id_tipo, nombre, edad, delito, estado, codigo_pabellon,
                       dias_audiencia, nivel_custodia, anios_condena, conducta,
                       ingresos_previos, peligrosidad
                FROM recluso
                ORDER BY codigo
                """;
        List<Recluso> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(crearReclusoDesdeFila(rs));
            }
            return lista;

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de reclusos.", e);
        }
    }

    @Override
    public boolean existe(String codigo) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM recluso WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible verificar el código del recluso.", e);
        }
    }

    @Override
    public int contarPorPabellon(String codigoPabellon) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM recluso WHERE codigo_pabellon = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigoPabellon);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible contar los reclusos del pabellón.", e);
        }
    }

    @Override
    public void insertar(Recluso recluso) throws PersistenciaException {
        String sql = """
                INSERT INTO recluso (codigo, id_tipo, nombre, edad, delito, estado, codigo_pabellon,
                                     dias_audiencia, nivel_custodia, anios_condena, conducta,
                                     ingresos_previos, peligrosidad)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, recluso.getCodigo());
            asignarDatos(ps, recluso, 2);
            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se registró al recluso " + recluso.getCodigo()
                        + ": la base de datos no reportó filas afectadas.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar al recluso.", e);
        }
    }

    @Override
    public void actualizar(Recluso recluso) throws PersistenciaException {
        String sql = """
                UPDATE recluso
                SET id_tipo = ?, nombre = ?, edad = ?, delito = ?, estado = ?, codigo_pabellon = ?,
                    dias_audiencia = ?, nivel_custodia = ?, anios_condena = ?, conducta = ?,
                    ingresos_previos = ?, peligrosidad = ?
                WHERE codigo = ?
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            asignarDatos(ps, recluso, 1);
            ps.setString(13, recluso.getCodigo());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se actualizó ningún dato: el recluso "
                        + recluso.getCodigo() + " no existe.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar los datos del recluso.", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM recluso WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se eliminó ningún recluso: el código "
                        + codigo + " no existe.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar al recluso.", e);
        }
    }

    private void asignarDatos(PreparedStatement ps, Recluso recluso, int inicio) throws SQLException {
        int p = inicio;
        Integer dias = null;
        String custodia = null;
        Integer anios = null;
        String conducta = null;
        Integer ingresos = null;
        String peligrosidad = null;
        int idTipo;

        if (recluso.getTipo().equals(Preventivo.TIPO)) {
            Preventivo preventivo = (Preventivo) recluso;
            idTipo = ID_PREVENTIVO;
            dias = preventivo.getDiasAudiencia();
            custodia = preventivo.getNivelCustodia();
        } else if (recluso.getTipo().equals(Condenado.TIPO)) {
            Condenado condenado = (Condenado) recluso;
            idTipo = ID_CONDENADO;
            anios = condenado.getAniosCondena();
            conducta = condenado.getConducta();
        } else {
            Reincidente reincidente = (Reincidente) recluso;
            idTipo = ID_REINCIDENTE;
            ingresos = reincidente.getIngresosPrevios();
            peligrosidad = reincidente.getPeligrosidad();
        }

        ps.setInt(p++, idTipo);
        ps.setString(p++, recluso.getNombre());
        ps.setInt(p++, recluso.getEdad());
        ps.setString(p++, recluso.getDelito());
        ps.setString(p++, recluso.getEstado());
        ps.setString(p++, recluso.getCodigoPabellon());
        asignarEnteroONulo(ps, p++, dias);
        asignarTextoONulo(ps, p++, custodia);
        asignarEnteroONulo(ps, p++, anios);
        asignarTextoONulo(ps, p++, conducta);
        asignarEnteroONulo(ps, p++, ingresos);
        asignarTextoONulo(ps, p, peligrosidad);
    }

    private void asignarEnteroONulo(PreparedStatement ps, int posicion, Integer valor) throws SQLException {
        if (valor == null) {
            ps.setNull(posicion, Types.INTEGER);
        } else {
            ps.setInt(posicion, valor);
        }
    }

    private void asignarTextoONulo(PreparedStatement ps, int posicion, String valor) throws SQLException {
        if (valor == null) {
            ps.setNull(posicion, Types.VARCHAR);
        } else {
            ps.setString(posicion, valor);
        }
    }

    private Recluso crearReclusoDesdeFila(ResultSet rs) throws SQLException {
        int idTipo = rs.getInt("id_tipo");
        String codigo = rs.getString("codigo");
        String nombre = rs.getString("nombre");
        int edad = rs.getInt("edad");
        String delito = rs.getString("delito");
        String estado = rs.getString("estado");
        String pabellon = rs.getString("codigo_pabellon");

        if (idTipo == ID_PREVENTIVO) {
            return new Preventivo(codigo, nombre, edad, delito, pabellon,
                    rs.getInt("dias_audiencia"), rs.getString("nivel_custodia"), estado);
        } else if (idTipo == ID_CONDENADO) {
            return new Condenado(codigo, nombre, edad, delito, pabellon,
                    rs.getInt("anios_condena"), rs.getString("conducta"), estado);
        } else {
            return new Reincidente(codigo, nombre, edad, delito, pabellon,
                    rs.getInt("ingresos_previos"), rs.getString("peligrosidad"), estado);
        }
    }
}
