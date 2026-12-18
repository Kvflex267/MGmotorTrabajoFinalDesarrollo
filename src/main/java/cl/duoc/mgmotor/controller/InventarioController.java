package cl.duoc.mgmotor.controller;

import cl.duoc.mgmotor.exception.VehiculoNoDisponibleException;
import cl.duoc.mgmotor.model.AutoSedanHatchback;
import cl.duoc.mgmotor.model.EstadoVehiculo;
import cl.duoc.mgmotor.model.SuvMG;
import cl.duoc.mgmotor.model.VehiculoElectricoMG;
import cl.duoc.mgmotor.model.VehiculoMG;
import cl.duoc.mgmotor.repository.VehiculoRepository;
import cl.duoc.mgmotor.util.Alertas;
import cl.duoc.mgmotor.util.Formato;
import cl.duoc.mgmotor.util.ReglasNegocioMG;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class InventarioController {

    private static final String RUTA_VISTAS = "/cl/duoc/mgmotor/view/";

    @FXML private TextField txtFiltroGlobal;
    @FXML private TableView<VehiculoMG> tablaVehiculos;
    @FXML private TableColumn<VehiculoMG, String> colCodigo;
    @FXML private TableColumn<VehiculoMG, String> colVin;
    @FXML private TableColumn<VehiculoMG, String> colModelo;
    @FXML private TableColumn<VehiculoMG, String> colTipo;
    @FXML private TableColumn<VehiculoMG, Integer> colAnio;
    @FXML private TableColumn<VehiculoMG, Double> colPrecioBase;
    @FXML private TableColumn<VehiculoMG, Double> colPrecioFinal;
    @FXML private TableColumn<VehiculoMG, EstadoVehiculo> colEstado;
    @FXML private Label lblStock;

    private final VehiculoRepository vehiculoRepository = new VehiculoRepository();
    private final ObservableList<VehiculoMG> masterData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigoUnidad"));
        colVin.setCellValueFactory(new PropertyValueFactory<>("vin"));
        colModelo.setCellValueFactory(new PropertyValueFactory<>("modelo"));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(nombreTipo(cell.getValue())));
        colAnio.setCellValueFactory(new PropertyValueFactory<>("anio"));
        colPrecioBase.setCellValueFactory(new PropertyValueFactory<>("precioBase"));
        colPrecioFinal.setCellValueFactory(cell ->
                new SimpleDoubleProperty(cell.getValue().calcularPrecioFinal()).asObject());
        colEstado.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getEstado()));

        colPrecioBase.setCellFactory(col -> crearCeldaMoneda());
        colPrecioFinal.setCellFactory(col -> crearCeldaMoneda());
        colEstado.setCellFactory(col -> crearCeldaEstado());

        recargarDatosDesdeBD();
        configurarFiltroDinamico();
    }

    private void recargarDatosDesdeBD() {
        masterData.clear();
        masterData.addAll(vehiculoRepository.obtenerTodoElInventario());
        actualizarResumenStock();
    }

    private void configurarFiltroDinamico() {
        FilteredList<VehiculoMG> filteredData = new FilteredList<>(masterData, p -> true);

        txtFiltroGlobal.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(vehiculo -> {
                if (newValue == null || newValue.trim().isEmpty()) {
                    return true;
                }
                String lowerCaseFilter = newValue.toLowerCase().trim();
                return vehiculo.getModelo().toLowerCase().contains(lowerCaseFilter)
                        || vehiculo.getCodigoUnidad().toLowerCase().contains(lowerCaseFilter)
                        || vehiculo.getVin().toLowerCase().contains(lowerCaseFilter);
            });
        });

        SortedList<VehiculoMG> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(tablaVehiculos.comparatorProperty());
        tablaVehiculos.setItems(sortedData);
    }

    @FXML
    private void onRecargar() {
        recargarDatosDesdeBD();
    }

    @FXML
    private void onNuevoVehiculo() {
        abrirModal("FormularioVehiculoView.fxml", "Registrar vehículo 0 km", null);
        recargarDatosDesdeBD();
    }

    @FXML
    private void onCotizar() {
        VehiculoMG v = obtenerSeleccion();
        if (v == null) return;
        abrirModal("CotizacionView.fxml", "Cotización - " + v.getCodigoUnidad(),
                (CotizacionController c) -> c.setVehiculo(v));
    }

    @FXML
    private void onReservar() {
        VehiculoMG v = obtenerSeleccion();
        if (v == null) return;

        if (!v.esOperableParaVenta()) {
            Alertas.advertencia("Reserva no disponible",
                    "Solo se pueden reservar unidades en estado DISPONIBLE. Estado actual de "
                    + v.getCodigoUnidad() + ": " + v.getEstado() + ".");
            return;
        }
        try {
            v.avanzarEstado();
            if (vehiculoRepository.actualizarEstadoVehiculo(v.getCodigoUnidad(), v.getEstado().name())) {
                Alertas.info("Reserva registrada", "La unidad " + v.getCodigoUnidad() + " quedó RESERVADA.");
            } else {
                Alertas.error("Error de persistencia", "No se pudo guardar la reserva en la base de datos.");
            }
        } catch (VehiculoNoDisponibleException ex) {
            Alertas.advertencia("Unidad no disponible", ex.getMessage());
        }
        recargarDatosDesdeBD();
    }

    @FXML
    private void onFormalizarVenta() {
        VehiculoMG v = obtenerSeleccion();
        if (v == null) return;

        if (v.getEstado() == EstadoVehiculo.VENDIDO) {
            Alertas.advertencia("Unidad no disponible",
                    "El vehículo " + v.getCodigoUnidad() + " ya se encuentra vendido.");
            return;
        }
        abrirModal("FormularioVentaView.fxml", "Formalizar venta - " + v.getCodigoUnidad(),
                (FormularioVentaController c) -> c.setVehiculo(v));
        recargarDatosDesdeBD();
    }

    @FXML
    private void onEliminar() {
        VehiculoMG v = obtenerSeleccion();
        if (v == null) return;

        if (v.getEstado() == EstadoVehiculo.VENDIDO) {
            Alertas.advertencia("No se puede eliminar",
                    "La unidad " + v.getCodigoUnidad() + " está vendida y tiene una venta asociada.");
            return;
        }
        if (!Alertas.confirmar("Eliminar vehículo",
                "¿Eliminar definitivamente la unidad " + v.resumenUnidad() + "?")) {
            return;
        }
        if (vehiculoRepository.eliminarVehiculo(v.getCodigoUnidad())) {
            recargarDatosDesdeBD();
        } else {
            Alertas.error("Error de persistencia", "No se pudo eliminar la unidad " + v.getCodigoUnidad() + ".");
        }
    }

    // ------------------------------------------------------------------
    // Utilidades internas
    // ------------------------------------------------------------------

    private VehiculoMG obtenerSeleccion() {
        VehiculoMG v = tablaVehiculos.getSelectionModel().getSelectedItem();
        if (v == null) {
            Alertas.advertencia("Selección requerida", "Seleccione un vehículo de la tabla.");
        }
        return v;
    }

    private <T> void abrirModal(String archivoFxml, String titulo, Consumer<T> configurador) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(RUTA_VISTAS + archivoFxml));
            Parent root = loader.load();
            T controlador = loader.getController();
            if (configurador != null) {
                configurador.accept(controlador);
            }
            Stage stage = new Stage();
            stage.setTitle(titulo);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaVehiculos.getScene().getWindow());
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.showAndWait();
        } catch (IOException ex) {
            Alertas.error("Error de interfaz", "No se pudo abrir la ventana " + archivoFxml + ": " + ex.getMessage());
        }
    }

    private void actualizarResumenStock() {
        List<VehiculoMG> inventario = new ArrayList<>(masterData);
        lblStock.setText(String.format(
                "Stock en sala  |  Sedán/Hatchback: %d/%d   SUV: %d/%d   Eléctricos: %d/%d",
                contarEnSala(inventario, AutoSedanHatchback.class), ReglasNegocioMG.LIMITE_STOCK_SEDAN,
                contarEnSala(inventario, SuvMG.class), ReglasNegocioMG.LIMITE_STOCK_SUV,
                contarEnSala(inventario, VehiculoElectricoMG.class), ReglasNegocioMG.LIMITE_STOCK_EV));
    }

    private long contarEnSala(List<VehiculoMG> inventario, Class<? extends VehiculoMG> tipo) {
        return inventario.stream()
                .filter(tipo::isInstance)
                .filter(v -> v.getEstado() != EstadoVehiculo.VENDIDO)
                .count();
    }

    private String nombreTipo(VehiculoMG v) {
        if (v instanceof AutoSedanHatchback) return "Sedán/Hatchback";
        if (v instanceof SuvMG) return "SUV";
        if (v instanceof VehiculoElectricoMG) return "Eléctrico";
        return "-";
    }

    private TableCell<VehiculoMG, Double> crearCeldaMoneda() {
        return new TableCell<VehiculoMG, Double>() {
            @Override
            protected void updateItem(Double valor, boolean vacio) {
                super.updateItem(valor, vacio);
                setText(vacio || valor == null ? null : Formato.clp(valor));
            }
        };
    }

    private TableCell<VehiculoMG, EstadoVehiculo> crearCeldaEstado() {
        return new TableCell<VehiculoMG, EstadoVehiculo>() {
            @Override
            protected void updateItem(EstadoVehiculo estado, boolean vacio) {
                super.updateItem(estado, vacio);
                if (vacio || estado == null) {
                    setText(null);
                    setStyle("");
                } else {
                    String color = switch (estado) {
                        case DISPONIBLE -> "#1e8e3e";
                        case RESERVADO -> "#e37400";
                        case VENDIDO -> "#c5221f";
                    };
                    setText(estado.name());
                    setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold;");
                }
            }
        };
    }
}
