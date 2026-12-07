package cl.duoc.tecnorescate.controller;

import cl.duoc.tecnorescate.model.*;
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

    // Listas en memoria (tu compañero reemplazará la carga/guardado aquí con el Repository MySQL)
    private final List<Solicitante> listaSolicitantes = new ArrayList<>();
    private final ObservableList<OrdenRecuperacion> listaOrdenes = FXCollections.observableArrayList();
    private FilteredList<OrdenRecuperacion> ordenesFiltradas;

    @FXML
    public void initialize() {
        cargarDatosIniciales();
        configurarColumnas();
        configurarEstiloFilasI2();
        configurarFiltrosTiempoReal();
        actualizarContador();
    }

    private void cargarDatosIniciales() {
        Solicitante s1 = new Solicitante("ENT-0001", "Camila Rojas", "camila.rojas@empresa.cl");
        Solicitante s2 = new Solicitante("ENT-0002", "Estudio Contable Sur", "contacto@contablesur.cl");
        listaSolicitantes.add(s1);
        listaSolicitantes.add(s2);

        listaOrdenes.add(new RecuperacionDisco("REC-0001", "Disco duro con sectores dañados", 2, "En proceso", s1, 250, "urgente"));
        listaOrdenes.add(new RecuperacionMemoria("REC-0002", "Tarjeta SD cámara respaldo", 1, "Pendiente", s2, "SD", "copia física"));
        listaOrdenes.add(new RecuperacionDisco("REC-0003", "Respaldo servidor contabilidad", 1, "Finalizada", s1, 500, "normal"));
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

    // Variante I2: Estilo visual distinto por estado en cada fila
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
            boolean existe = listaSolicitantes.stream().anyMatch(s -> s.getCodigo().equals(nuevoSol.getCodigo()));
            if (existe) {
                mostrarAlerta(Alert.AlertType.ERROR, "Duplicado", "Ya existe un solicitante con código " + nuevoSol.getCodigo());
                return;
            }
            listaSolicitantes.add(nuevoSol);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Solicitante registrado correctamente.");
        }));
    }

    @FXML
    private void onNuevaOrden() {
        if (listaSolicitantes.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin solicitantes", "Debe registrar al menos un solicitante primero.");
            return;
        }
        abrirFormulario(controller -> controller.configurarModoOrden(listaSolicitantes, null, nuevaOrden -> {
            boolean existe = listaOrdenes.stream().anyMatch(o -> o.getCodigo().equals(nuevaOrden.getCodigo()));
            if (existe) {
                mostrarAlerta(Alert.AlertType.ERROR, "Duplicado", "Ya existe una orden con código " + nuevaOrden.getCodigo());
                return;
            }
            long cantidadPorSol = listaOrdenes.stream()
                    .filter(o -> o.getSolicitante().getCodigo().equals(nuevaOrden.getSolicitante().getCodigo()))
                    .count();
            if (cantidadPorSol >= 5) {
                mostrarAlerta(Alert.AlertType.ERROR, "Límite alcanzado", "El solicitante ya tiene el máximo de 5 órdenes.");
                return;
            }
            listaOrdenes.add(nuevaOrden);
            actualizarContador();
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
            int idx = listaOrdenes.indexOf(seleccionada);
            if (idx >= 0) {
                listaOrdenes.set(idx, ordenEditada);
                tablaOrdenes.refresh();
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
        confirm.setContentText("Esta acción no se puede deshacer.");

        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            listaOrdenes.remove(seleccionada);
            actualizarContador();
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