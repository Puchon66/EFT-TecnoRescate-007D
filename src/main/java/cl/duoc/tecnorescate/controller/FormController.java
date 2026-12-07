package cl.duoc.tecnorescate.controller;

import cl.duoc.tecnorescate.model.*;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.List;
import java.util.function.Consumer;

public class FormController {

    @FXML private Label lblTituloFormulario;
    @FXML private TabPane tabPaneFormulario;
    @FXML private Tab tabOrden;
    @FXML private Tab tabSolicitante;

    // Campos Orden
    @FXML private TextField txtCodigoOrden;
    @FXML private ComboBox<String> cmbTipoOrden;
    @FXML private ComboBox<Solicitante> cmbSolicitante;
    @FXML private TextField txtCantidadEquipos;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private TextArea txtDescripcion;

    // Campos Disco
    @FXML private Label lblGigabytes;
    @FXML private TextField txtGigabytes;
    @FXML private Label lblPrioridad;
    @FXML private ComboBox<String> cmbPrioridad;

    // Campos Memoria
    @FXML private Label lblMedio;
    @FXML private ComboBox<String> cmbMedio;
    @FXML private Label lblEntrega;
    @FXML private ComboBox<String> cmbEntrega;

    // Campos Solicitante
    @FXML private TextField txtCodigoSolicitante;
    @FXML private TextField txtNombreSolicitante;
    @FXML private TextField txtCorreoSolicitante;

    private OrdenRecuperacion ordenEnEdicion;
    private Consumer<OrdenRecuperacion> onOrdenGuardada;
    private Consumer<Solicitante> onSolicitanteGuardado;

    @FXML
    public void initialize() {
        cmbTipoOrden.setItems(FXCollections.observableArrayList("RecuperacionDisco", "RecuperacionMemoria"));
        cmbEstado.setItems(FXCollections.observableArrayList("Pendiente", "En proceso", "Finalizada"));
        cmbPrioridad.setItems(FXCollections.observableArrayList("normal", "urgente"));
        cmbMedio.setItems(FXCollections.observableArrayList("USB", "SD"));
        cmbEntrega.setItems(FXCollections.observableArrayList("digital", "copia física"));

        cmbTipoOrden.getSelectionModel().selectFirst();
        cmbEstado.getSelectionModel().selectFirst();
        cmbPrioridad.getSelectionModel().selectFirst();
        cmbMedio.getSelectionModel().selectFirst();
        cmbEntrega.getSelectionModel().selectFirst();

        actualizarVisibilidadCampos();
    }

    public void configurarModoOrden(List<Solicitante> solicitantes, OrdenRecuperacion ordenEditar, Consumer<OrdenRecuperacion> callback) {
        this.cmbSolicitante.setItems(FXCollections.observableArrayList(solicitantes));
        this.ordenEnEdicion = ordenEditar;
        this.onOrdenGuardada = callback;
        tabPaneFormulario.getSelectionModel().select(tabOrden);
        tabSolicitante.setDisable(true);

        if (ordenEditar != null) {
            lblTituloFormulario.setText("Editar Orden " + ordenEditar.getCodigo());
            txtCodigoOrden.setText(ordenEditar.getCodigo());
            txtCodigoOrden.setDisable(true);
            cmbTipoOrden.setValue(ordenEditar.getTipo());
            cmbTipoOrden.setDisable(true);
            cmbSolicitante.setValue(ordenEditar.getSolicitante());
            txtCantidadEquipos.setText(String.valueOf(ordenEditar.getCantidadEquipos()));
            cmbEstado.setValue(ordenEditar.getEstado());
            txtDescripcion.setText(ordenEditar.getDescripcion());

            if (ordenEditar instanceof RecuperacionDisco disco) {
                txtGigabytes.setText(String.valueOf(disco.getGigabytes()));
                cmbPrioridad.setValue(disco.getPrioridad());
            } else if (ordenEditar instanceof RecuperacionMemoria mem) {
                cmbMedio.setValue(mem.getMedio());
                cmbEntrega.setValue(mem.getEntrega());
            }
            actualizarVisibilidadCampos();
        } else {
            lblTituloFormulario.setText("Nueva Orden de Recuperación");
            if (!solicitantes.isEmpty()) {
                cmbSolicitante.getSelectionModel().selectFirst();
            }
        }
    }

    public void configurarModoSolicitante(Consumer<Solicitante> callback) {
        this.onSolicitanteGuardado = callback;
        lblTituloFormulario.setText("Registrar Nuevo Solicitante");
        tabPaneFormulario.getSelectionModel().select(tabSolicitante);
        tabOrden.setDisable(true);
    }

    @FXML
    private void onCambioTipoOrden() {
        actualizarVisibilidadCampos();
    }

    private void actualizarVisibilidadCampos() {
        boolean esDisco = "RecuperacionDisco".equals(cmbTipoOrden.getValue());

        lblGigabytes.setVisible(esDisco);
        lblGigabytes.setManaged(esDisco);
        txtGigabytes.setVisible(esDisco);
        txtGigabytes.setManaged(esDisco);
        lblPrioridad.setVisible(esDisco);
        lblPrioridad.setManaged(esDisco);
        cmbPrioridad.setVisible(esDisco);
        cmbPrioridad.setManaged(esDisco);

        lblMedio.setVisible(!esDisco);
        lblMedio.setManaged(!esDisco);
        cmbMedio.setVisible(!esDisco);
        cmbMedio.setManaged(!esDisco);
        lblEntrega.setVisible(!esDisco);
        lblEntrega.setManaged(!esDisco);
        cmbEntrega.setVisible(!esDisco);
        cmbEntrega.setManaged(!esDisco);
    }

    @FXML
    private void onGuardarOrden() {
        try {
            String codigo = txtCodigoOrden.getText().trim().toUpperCase();
            String tipo = cmbTipoOrden.getValue();
            Solicitante sol = cmbSolicitante.getValue();
            int cantidad = Integer.parseInt(txtCantidadEquipos.getText().trim());
            String estado = cmbEstado.getValue();
            String descripcion = txtDescripcion.getText();

            OrdenRecuperacion orden;
            if ("RecuperacionDisco".equals(tipo)) {
                int gb = Integer.parseInt(txtGigabytes.getText().trim());
                String prioridad = cmbPrioridad.getValue();
                orden = new RecuperacionDisco(codigo, descripcion, cantidad, estado, sol, gb, prioridad);
            } else {
                String medio = cmbMedio.getValue();
                String entrega = cmbEntrega.getValue();
                orden = new RecuperacionMemoria(codigo, descripcion, cantidad, estado, sol, medio, entrega);
            }

            if (onOrdenGuardada != null) {
                onOrdenGuardada.accept(orden);
            }
            cerrarVentana();
        } catch (NumberFormatException e) {
            mostrarAlerta("Error de formato", "Cantidad de equipos y Gigabytes deben ser números enteros.");
        } catch (IllegalArgumentException e) {
            mostrarAlerta("Validación", e.getMessage());
        }
    }

    @FXML
    private void onGuardarSolicitante() {
        try {
            Solicitante nuevo = new Solicitante(
                    txtCodigoSolicitante.getText().trim().toUpperCase(),
                    txtNombreSolicitante.getText(),
                    txtCorreoSolicitante.getText()
            );
            if (onSolicitanteGuardado != null) {
                onSolicitanteGuardado.accept(nuevo);
            }
            cerrarVentana();
        } catch (IllegalArgumentException e) {
            mostrarAlerta("Validación", e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) lblTituloFormulario.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}