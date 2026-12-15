package cl.duoc.pulsofit.dao;

import cl.duoc.pulsofit.conexion.ConexionBD;
import cl.duoc.pulsofit.model.Socio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SocioDAOImpl implements SocioDAO {

    @Override
    public List<Socio> listarTodos() throws PersistenciaException {
        List<Socio> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, telefono, correo FROM socios ORDER BY nombre_completo";

        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Socio(
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono"),
                            rs.getString("correo")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar socios: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
        return lista;
    }

    @Override
    public Socio buscarPorRut(String rut) throws PersistenciaException {
        String sql = "SELECT rut, nombre_completo, telefono, correo FROM socios WHERE rut = ?";

        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, rut);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new Socio(
                                rs.getString("rut"),
                                rs.getString("nombre_completo"),
                                rs.getString("telefono"),
                                rs.getString("correo")
                        );
                    }
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar socio: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
        return null;
    }

    @Override
    public boolean guardar(Socio socio) throws PersistenciaException {
        String sql = "INSERT INTO socios (rut, nombre_completo, telefono, correo) VALUES (?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, socio.getRut());
                ps.setString(2, socio.getNombreCompleto());
                ps.setString(3, socio.getTelefono());
                ps.setString(4, socio.getCorreo());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar socio: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }
}
