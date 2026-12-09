package cl.duoc.tecnorescate.repository;

import cl.duoc.tecnorescate.dao.IOrdenRecuperacionDAO;
import cl.duoc.tecnorescate.dao.ISolicitanteDAO;
import cl.duoc.tecnorescate.dao.OrdenRecuperacionDAO;
import cl.duoc.tecnorescate.dao.SolicitanteDAO;
import cl.duoc.tecnorescate.model.OrdenRecuperacion;
import cl.duoc.tecnorescate.model.Solicitante;

import java.sql.SQLException;
import java.util.List;

public class TecnoRescateRepository {
    private final ISolicitanteDAO solicitanteDAO;
    private final IOrdenRecuperacionDAO ordenDAO;

    public TecnoRescateRepository() {
        this.solicitanteDAO = new SolicitanteDAO();
        this.ordenDAO = new OrdenRecuperacionDAO();
    }

    public void registrarSolicitante(Solicitante solicitante) throws SQLException {
        if (solicitanteDAO.existeCodigo(solicitante.getCodigo())) {
            throw new IllegalArgumentException("Ya existe un solicitante con código " + solicitante.getCodigo());
        }
        solicitanteDAO.insertar(solicitante);
    }

    public List<Solicitante> obtenerSolicitantes() throws SQLException {
        return solicitanteDAO.listarTodos();
    }

    public void registrarOrden(OrdenRecuperacion orden) throws SQLException {
        if (ordenDAO.existeCodigo(orden.getCodigo())) {
            throw new IllegalArgumentException("Ya existe una orden con código " + orden.getCodigo());
        }
        String codigoSol = orden.getSolicitante().getCodigo();
        if (ordenDAO.contarPorSolicitante(codigoSol) >= 5) {
            throw new IllegalStateException("El solicitante " + codigoSol + " ya alcanzó el máximo de 5 órdenes permitidas.");
        }
        ordenDAO.insertar(orden);
    }

    public List<OrdenRecuperacion> obtenerOrdenes() throws SQLException {
        return ordenDAO.listarTodas();
    }

    public void actualizarOrden(OrdenRecuperacion orden) throws SQLException {
        ordenDAO.actualizar(orden);
    }

    public void eliminarOrden(String codigoOrden) throws SQLException {
        ordenDAO.eliminar(codigoOrden);
    }
}