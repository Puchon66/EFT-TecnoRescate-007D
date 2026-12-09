package cl.duoc.tecnorescate.dao;

import cl.duoc.tecnorescate.model.Solicitante;
import cl.duoc.tecnorescate.util.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SolicitanteDAO implements ISolicitanteDAO {

    @Override
    public void insertar(Solicitante solicitante) throws SQLException {
        String sql = "INSERT INTO solicitantes (codigo, nombre, correo) VALUES (?, ?, ?)";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, solicitante.getCodigo());
            ps.setString(2, solicitante.getNombre());
            ps.setString(3, solicitante.getCorreo());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Solicitante> listarTodos() throws SQLException {
        List<Solicitante> lista = new ArrayList<>();
        String sql = "SELECT codigo, nombre, correo FROM solicitantes ORDER BY codigo";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Solicitante(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("correo")
                ));
            }
        }
        return lista;
    }

    @Override
    public boolean existeCodigo(String codigo) throws SQLException {
        String sql = "SELECT 1 FROM solicitantes WHERE codigo = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}