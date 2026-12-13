package cl.duoc.puntopixel.dao;

import cl.duoc.puntopixel.conexion.ConexionBD;
import cl.duoc.puntopixel.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MySqlSesionDAO implements SesionDAO {
    @Override
    public List<Sesion> obtenerTodos() throws PersistenciaException {
        List<Sesion> lista = new ArrayList<>();
        String sql = "SELECT * FROM sesion ORDER BY id DESC";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(leerSesion(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw error("listar", e);
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("Datos inválidos en la base. " + e.getMessage(), e);
        }
    }

    // Reconstruimos el subtipo para que Java aplique su tarifa y su cupón.
    private Sesion leerSesion(ResultSet rs) throws SQLException {
        String codigo = rs.getString("codigo");
        int horas = rs.getInt("horas");
        boolean cupon = rs.getBoolean("cupon");
        Sesion sesion = switch (rs.getString("tipo")) {
            case "GAMER" -> new SesionGamer(codigo, horas, cupon,
                    SesionGamer.Gama.valueOf(rs.getString("gama")), rs.getBoolean("audifonos"));
            case "OFICINA" -> new SesionOficina(codigo, horas, cupon,
                    rs.getInt("paginas_bn"), rs.getInt("paginas_color"));
            case "CONSOLA" -> new SesionConsola(codigo, horas, cupon,
                    SesionConsola.Consola.valueOf(rs.getString("consola")), rs.getInt("controles"));
            default -> throw new IllegalArgumentException("Tipo desconocido para " + codigo);
        };
        sesion.setId(rs.getInt("id"));
        sesion.setEstado(Sesion.Estado.valueOf(rs.getString("estado")));
        return sesion;
    }

    // Al cambiar de tipo, las columnas que ya no corresponden se dejan en NULL.
    private void completar(PreparedStatement ps, Sesion s) throws SQLException {
        ps.setString(1, s.getCodigo());
        ps.setInt(3, s.getHoras());
        ps.setBoolean(4, s.isUsaCupon());
        ps.setString(5, s.getEstado().name());
        for (int i = 6; i <= 11; i++) {
            ps.setObject(i, null);
        }
        if (s instanceof SesionGamer g) {
            ps.setString(2, "GAMER");
            ps.setString(6, g.getGama().name());
            ps.setBoolean(7, g.isArriendaAudifonos());
        } else if (s instanceof SesionOficina o) {
            ps.setString(2, "OFICINA");
            ps.setInt(8, o.getPaginasBlancoNegro());
            ps.setInt(9, o.getPaginasColor());
        } else if (s instanceof SesionConsola c) {
            ps.setString(2, "CONSOLA");
            ps.setString(10, c.getConsola().name());
            ps.setInt(11, c.getCantidadControles());
        } else {
            throw new SQLException("Tipo de sesión no válido");
        }
    }

    @Override
    public void insertar(Sesion s) throws PersistenciaException {
        String sql = """
                INSERT INTO sesion (codigo, tipo, horas, cupon, estado, gama, audifonos,
                                    paginas_bn, paginas_color, consola, controles)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            completar(ps, s);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) s.setId(claves.getInt(1));
            }
        } catch (SQLException e) {
            throw error("registrar", e);
        }
    }

    @Override
    public void actualizar(Sesion s) throws PersistenciaException {
        String sql = """
                UPDATE sesion SET codigo=?, tipo=?, horas=?, cupon=?, estado=?, gama=?,
                       audifonos=?, paginas_bn=?, paginas_color=?, consola=?, controles=?
                WHERE id=?
                """;
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            completar(ps, s);
            ps.setInt(12, s.getId());
            if (ps.executeUpdate() == 0) throw new PersistenciaException("La sesión no existe. Actualize la lista.");
        } catch (SQLException e) {
            throw error("actualizar", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM sesion WHERE id=?")) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) throw new PersistenciaException("La sesión no existe. Actualize la lista.");
        } catch (SQLException e) {
            throw error("eliminar", e);
        }
    }

    private PersistenciaException error(String accion, SQLException e) {
        String motivo = switch (e.getErrorCode()) {
            case 1062 -> "El código ingresado ya está registrado.";
            case 1045, 1044 -> "Revisar el usuario, la clave y los permisos de MySQL.";
            case 1049, 1146 -> "Ejecutar scripts/puntopixel_mysql.sql en MySQL.";
            default -> "Revisar MySQL y ConexionBD.java. Código SQL " + e.getSQLState();
        };
        return new PersistenciaException("Error al " + accion + ". " + motivo, e);
    }
}
