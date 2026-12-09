package cl.duoc.tecnorescate.dao;

import cl.duoc.tecnorescate.model.*;
import cl.duoc.tecnorescate.util.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrdenRecuperacionDAO implements IOrdenRecuperacionDAO  {

    public void insertar(OrdenRecuperacion orden) throws SQLException {
        String sql = """
                INSERT INTO ordenes_recuperacion
                (codigo, descripcion, cantidad_equipos, estado, tipo, codigo_solicitante, gigabytes, prioridad, medio, entrega)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orden.getCodigo());
            ps.setString(2, orden.getDescripcion());
            ps.setInt(3, orden.getCantidadEquipos());
            ps.setString(4, orden.getEstado());
            ps.setString(5, orden.getTipo());
            ps.setString(6, orden.getSolicitante().getCodigo());

            if (orden instanceof RecuperacionDisco disco) {
                ps.setInt(7, disco.getGigabytes());
                ps.setString(8, disco.getPrioridad());
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.VARCHAR);
            } else if (orden instanceof RecuperacionMemoria memoria) {
                ps.setNull(7, Types.INTEGER);
                ps.setNull(8, Types.VARCHAR);
                ps.setString(9, memoria.getMedio());
                ps.setString(10, memoria.getEntrega());
            }

            ps.executeUpdate();
        }
    }

    public List<OrdenRecuperacion> listarTodas() throws SQLException {
        List<OrdenRecuperacion> lista = new ArrayList<>();
        String sql = """
                SELECT o.codigo, o.descripcion, o.cantidad_equipos, o.estado, o.tipo,
                       o.gigabytes, o.prioridad, o.medio, o.entrega,
                       s.codigo AS sol_codigo, s.nombre AS sol_nombre, s.correo AS sol_correo
                FROM ordenes_recuperacion o
                INNER JOIN solicitantes s ON o.codigo_solicitante = s.codigo
                ORDER BY o.codigo
                """;
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Solicitante sol = new Solicitante(
                        rs.getString("sol_codigo"),
                        rs.getString("sol_nombre"),
                        rs.getString("sol_correo")
                );
                String tipo = rs.getString("tipo");
                if ("RecuperacionDisco".equals(tipo)) {
                    lista.add(new RecuperacionDisco(
                            rs.getString("codigo"),
                            rs.getString("descripcion"),
                            rs.getInt("cantidad_equipos"),
                            rs.getString("estado"),
                            sol,
                            rs.getInt("gigabytes"),
                            rs.getString("prioridad")
                    ));
                } else if ("RecuperacionMemoria".equals(tipo)) {
                    lista.add(new RecuperacionMemoria(
                            rs.getString("codigo"),
                            rs.getString("descripcion"),
                            rs.getInt("cantidad_equipos"),
                            rs.getString("estado"),
                            sol,
                            rs.getString("medio"),
                            rs.getString("entrega")
                    ));
                }
            }
        }
        return lista;
    }

    public void actualizar(OrdenRecuperacion orden) throws SQLException {
        String sql = """
                UPDATE ordenes_recuperacion
                SET descripcion = ?, cantidad_equipos = ?, estado = ?, tipo = ?, codigo_solicitante = ?,
                    gigabytes = ?, prioridad = ?, medio = ?, entrega = ?
                WHERE codigo = ?
                """;
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orden.getDescripcion());
            ps.setInt(2, orden.getCantidadEquipos());
            ps.setString(3, orden.getEstado());
            ps.setString(4, orden.getTipo());
            ps.setString(5, orden.getSolicitante().getCodigo());

            if (orden instanceof RecuperacionDisco disco) {
                ps.setInt(6, disco.getGigabytes());
                ps.setString(7, disco.getPrioridad());
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.VARCHAR);
            } else if (orden instanceof RecuperacionMemoria memoria) {
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7, Types.VARCHAR);
                ps.setString(8, memoria.getMedio());
                ps.setString(9, memoria.getEntrega());
            }

            ps.setString(10, orden.getCodigo());
            ps.executeUpdate();
        }
    }

    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM ordenes_recuperacion WHERE codigo = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        }
    }

    public boolean existeCodigo(String codigo) throws SQLException {
        String sql = "SELECT 1 FROM ordenes_recuperacion WHERE codigo = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int contarPorSolicitante(String codigoSolicitante) throws SQLException {
        String sql = "SELECT COUNT(*) FROM ordenes_recuperacion WHERE codigo_solicitante = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoSolicitante);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }
}