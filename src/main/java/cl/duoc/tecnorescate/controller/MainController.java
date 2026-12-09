package cl.duoc.tecnorescate.controller;

import cl.duoc.tecnorescate.model.*;
import cl.duoc.tecnorescate.repository.TecnoRescateRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroEstado;
    @FXML private TableView<OrdenRecuperacion> tablaOrdenes;
    @FXML private TableColumn<OrdenRecuperacion, String> colCodigo;
    @FXML private TableColumn<OrdenRecuperacion, String> colTipo;
    @FXML private TableColumn<OrdenRecuperacion, String> colSolicitante;
    @FXML private TableColumn<OrdenRecuperacion, String> colDispositivo;
    @FXML private TableColumn<OrdenRecuperacion, String> colEstado;
    @FXML private TableColumn<OrdenRecuperacion, String> colDetalle;
    @FXML private Label lblTotalRegistros;

    private final TecnoRescateRepository repository = new TecnoRescateRepository();
    private final List<Solicitante> listaSolicitantes = new ArrayList<>();
    private final ObservableList<OrdenRecuperacion> listaOrdenes = FXCollections.observableArrayList();
    private FilteredList<OrdenRecuperacion> ordenesFiltradas;

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarEstiloFilasI2();
        configurarFiltrosTiempoReal();
        cargarDatosDesdeDB();
    }

    private void cargarDatosDesdeDB() {
        try {
            listaSolicitantes.clear();
            listaSolicitantes.addAll(repository.obtenerSolicitantes());

            listaOrdenes.clear();
            listaOrdenes.addAll(repository.obtenerOrdenes());
            actualizarContador();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudieron cargar los datos desde MySQL: " + e.getMessage());
        }
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCodigo()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipo()));
        colSolicitante.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getSolicitante().toString()));
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEstado()));

        colDispositivo.setCellValueFactory(cell -> {
            OrdenRecuperacion o = cell.getValue();
            if (o instanceof RecuperacionDisco d) {
                return new SimpleStringProperty(d.getGigabytes() + " GB (" + d.getPrioridad() + ")");
            } else if (o instanceof RecuperacionMemoria m) {
                return new SimpleStringProperty(m.getMedio() + " - " + m.getEntrega());
            }
            return new SimpleStringProperty("-");
        });

        colDetalle.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDescripcion() + " ($" + cell.getValue().calcularValor() + ")")
        );
    }

    private void configurarEstiloFilasI2() {
        tablaOrdenes.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(OrdenRecuperacion orden, boolean empty) {
                super.updateItem(orden, empty);
                getStyleClass().removeAll("fila-pendiente", "fila-proceso", "fila-finalizada");
                if (orden != null && !empty) {
                    switch (orden.getEstado()) {
                        case "Pendiente" -> getStyleClass().add("fila-pendiente");
                        case "En proceso" -> getStyleClass().add("fila-proceso");
                        case "Finalizada" -> getStyleClass().add("fila-finalizada");
                    }
                }
            }
        });
    }

    private void configurarFiltrosTiempoReal() {
        cmbFiltroEstado.setItems(FXCollections.observableArrayList("Todos", "Pendiente", "En proceso", "Finalizada"));
        cmbFiltroEstado.getSelectionModel().selectFirst();

        ordenesFiltradas = new FilteredList<>(listaOrdenes, p -> true);
        tablaOrdenes.setItems(ordenesFiltradas);

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        cmbFiltroEstado.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().toLowerCase().trim();
        String estadoSeleccionado = cmbFiltroEstado.getValue();

        ordenesFiltradas.setPredicate(orden -> {
            boolean coincideEstado = estadoSeleccionado == null || "Todos".equals(estadoSeleccionado)
                    || orden.getEstado().equals(estadoSeleccionado);

            boolean coincideTexto = texto.isEmpty()
                    || orden.getCodigo().toLowerCase().contains(texto)
                    || orden.getNombreSolicitante().toLowerCase().contains(texto)
                    || orden.getDescripcion().toLowerCase().contains(texto)
                    || orden.getTipo().toLowerCase().contains(texto);

            return coincideEstado && coincideTexto;
        });
        actualizarContador();
    }

    @FXML
    private void onLimpiarFiltros() {
        txtBuscar.clear();
        cmbFiltroEstado.getSelectionModel().selectFirst();
    }

    @FXML
    private void onNuevoSolicitante() {
        abrirFormulario(controller -> controller.configurarModoSolicitante(nuevoSol -> {
            try {
                repository.registrarSolicitante(nuevoSol);
                listaSolicitantes.add(nuevoSol);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Solicitante registrado correctamente en MySQL.");
            } catch (IllegalArgumentException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Duplicado", e.getMessage());
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", "No se pudo guardar el solicitante: " + e.getMessage());
            }
        }));
    }

    @FXML
    private void onNuevaOrden() {
        if (listaSolicitantes.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin solicitantes", "Debe registrar al menos un solicitante primero.");
            return;
        }
        abrirFormulario(controller -> controller.configurarModoOrden(listaSolicitantes, null, nuevaOrden -> {
            try {
                repository.registrarOrden(nuevaOrden);
                listaOrdenes.add(nuevaOrden);
                actualizarContador();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Orden registrada correctamente en MySQL.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Validación", e.getMessage());
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", "No se pudo guardar la orden: " + e.getMessage());
            }
        }));
    }

    @FXML
    private void onEditarOrden() {
        OrdenRecuperacion seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione una orden de la tabla para editar.");
            return;
        }
        abrirFormulario(controller -> controller.configurarModoOrden(listaSolicitantes, seleccionada, ordenEditada -> {
            try {
                repository.actualizarOrden(ordenEditada);
                int idx = listaOrdenes.indexOf(seleccionada);
                if (idx >= 0) {
                    listaOrdenes.set(idx, ordenEditada);
                    tablaOrdenes.refresh();
                }
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Orden actualizada correctamente en MySQL.");
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", "No se pudo actualizar la orden: " + e.getMessage());
            }
        }));
    }

    @FXML
    private void onEliminarOrden() {
        OrdenRecuperacion seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione una orden de la tabla para eliminar.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText("¿Eliminar orden " + seleccionada.getCodigo() + "?");
        confirm.setContentText("Esta acción eliminará el registro de MySQL y no se puede deshacer.");

        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            try {
                repository.eliminarOrden(seleccionada.getCodigo());
                listaOrdenes.remove(seleccionada);
                actualizarContador();
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", "No se pudo eliminar la orden: " + e.getMessage());
            }
        }
    }

    private void abrirFormulario(java.util.function.Consumer<FormController> configurador) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/tecnorescate/view/FormView.fxml"));
            Parent root = loader.load();
            FormController controller = loader.getController();
            configurador.accept(controller);

            Stage modal = new Stage();
            modal.setTitle("TecnoRescate - Formulario");
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(tablaOrdenes.getScene().getWindow());
            modal.setScene(new Scene(root));
            modal.showAndWait();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de interfaz", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void actualizarContador() {
        lblTotalRegistros.setText("Total de órdenes: " + ordenesFiltradas.size());
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}