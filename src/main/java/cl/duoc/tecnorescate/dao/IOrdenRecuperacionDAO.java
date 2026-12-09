package cl.duoc.tecnorescate.dao;

import cl.duoc.tecnorescate.model.OrdenRecuperacion;
import java.sql.SQLException;
import java.util.List;

public interface IOrdenRecuperacionDAO {
    void insertar(OrdenRecuperacion orden) throws SQLException;
    List<OrdenRecuperacion> listarTodas() throws SQLException;
    void actualizar(OrdenRecuperacion orden) throws SQLException;
    void eliminar(String codigo) throws SQLException;
    boolean existeCodigo(String codigo) throws SQLException;
    int contarPorSolicitante(String codigoSolicitante) throws SQLException;
}