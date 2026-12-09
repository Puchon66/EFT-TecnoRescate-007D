package cl.duoc.tecnorescate.dao;

import cl.duoc.tecnorescate.model.Solicitante;
import java.sql.SQLException;
import java.util.List;

public interface ISolicitanteDAO {
    void insertar(Solicitante solicitante) throws SQLException;
    List<Solicitante> listarTodos() throws SQLException;
    boolean existeCodigo(String codigo) throws SQLException;
}