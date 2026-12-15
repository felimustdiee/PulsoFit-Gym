package cl.duoc.pulsofit.dao;

import cl.duoc.pulsofit.conexion.ConexionBD;
import cl.duoc.pulsofit.model.Membresia;
import cl.duoc.pulsofit.model.MembresiaBasica;
import cl.duoc.pulsofit.model.MembresiaFamiliar;
import cl.duoc.pulsofit.model.MembresiaPremium;
import cl.duoc.pulsofit.model.Socio;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MembresiaDAOImpl implements MembresiaDAO {

    @Override
    public List<Membresia> listarTodas() throws PersistenciaException {
        List<Membresia> lista = new ArrayList<>();
        String sql = "SELECT m.*, s.nombre_completo, s.telefono, s.correo "
                + "FROM membresias m "
                + "INNER JOIN socios s ON m.rut_socio = s.rut "
                + "ORDER BY m.codigo";

        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    Socio socio = new Socio(
                            rs.getString("rut_socio"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono"),
                            rs.getString("correo")
                    );

                    String codigo = rs.getString("codigo");
                    String tipo = rs.getString("tipo");
                    String sede = rs.getString("sede");
                    LocalDate fechaInicio = rs.getDate("fecha_inicio").toLocalDate();
                    int duracion = rs.getInt("duracion_meses");
                    String estado = rs.getString("estado");

                    Membresia m = switch (tipo) {
                        case MembresiaBasica.TIPO -> new MembresiaBasica(
                                codigo, sede, fechaInicio, duracion, estado, socio,
                                rs.getString("horario_acceso"), rs.getInt("clases_grupales")
                        );
                        case MembresiaPremium.TIPO -> new MembresiaPremium(
                                codigo, sede, fechaInicio, duracion, estado, socio,
                                rs.getInt("sesiones_entrenador"), rs.getBoolean("casillero_personal")
                        );
                        case MembresiaFamiliar.TIPO -> new MembresiaFamiliar(
                                codigo, sede, fechaInicio, duracion, estado, socio,
                                rs.getInt("cantidad_integrantes"), rs.getBoolean("sala_juegos")
                        );
                        default -> throw new PersistenciaException("Tipo de membresía desconocido: " + tipo);
                    };
                    lista.add(m);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar membresías: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
        return lista;
    }

    @Override
    public boolean guardar(Membresia m) throws PersistenciaException {
        String sql = "INSERT INTO membresias ("
                + "codigo, tipo, sede, fecha_inicio, duracion_meses, estado, rut_socio, "
                + "horario_acceso, clases_grupales, sesiones_entrenador, casillero_personal, "
                + "cantidad_integrantes, sala_juegos"
                + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, m.getCodigo());
                ps.setString(2, m.getTipo());
                ps.setString(3, m.getSede());
                ps.setDate(4, Date.valueOf(m.getFechaInicio()));
                ps.setInt(5, m.getDuracionMeses());
                ps.setString(6, m.getEstado());
                ps.setString(7, m.getSocio().getRut());
                asignarCamposEspecificos(ps, m, 8);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar membresía: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public boolean actualizar(Membresia m) throws PersistenciaException {
        String sql = "UPDATE membresias SET "
                + "tipo = ?, sede = ?, fecha_inicio = ?, duracion_meses = ?, estado = ?, rut_socio = ?, "
                + "horario_acceso = ?, clases_grupales = ?, sesiones_entrenador = ?, casillero_personal = ?, "
                + "cantidad_integrantes = ?, sala_juegos = ? "
                + "WHERE codigo = ?";

        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, m.getTipo());
                ps.setString(2, m.getSede());
                ps.setDate(3, Date.valueOf(m.getFechaInicio()));
                ps.setInt(4, m.getDuracionMeses());
                ps.setString(5, m.getEstado());
                ps.setString(6, m.getSocio().getRut());
                asignarCamposEspecificos(ps, m, 7);
                ps.setString(13, m.getCodigo());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar membresía: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public boolean eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM membresias WHERE codigo = ?";

        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, codigo);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar membresía: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT 1 FROM membresias WHERE codigo = ?";

        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, codigo);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al verificar existencia del código: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    private void asignarCamposEspecificos(PreparedStatement ps, Membresia m, int startIndex) throws SQLException {
        ps.setNull(startIndex, Types.VARCHAR);
        ps.setNull(startIndex + 1, Types.INTEGER);
        ps.setNull(startIndex + 2, Types.INTEGER);
        ps.setNull(startIndex + 3, Types.BOOLEAN);
        ps.setNull(startIndex + 4, Types.INTEGER);
        ps.setNull(startIndex + 5, Types.BOOLEAN);

        if (m instanceof MembresiaBasica b) {
            ps.setString(startIndex, b.getHorarioAcceso());
            ps.setInt(startIndex + 1, b.getClasesGrupales());
        } else if (m instanceof MembresiaPremium p) {
            ps.setInt(startIndex + 2, p.getSesionesEntrenador());
            ps.setBoolean(startIndex + 3, p.isCasilleroPersonal());
        } else if (m instanceof MembresiaFamiliar f) {
            ps.setInt(startIndex + 4, f.getCantidadIntegrantes());
            ps.setBoolean(startIndex + 5, f.isSalaJuegos());
        }
    }
}
