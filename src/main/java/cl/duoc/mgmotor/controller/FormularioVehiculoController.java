package cl.duoc.mgmotor.controller;,

import cl.duoc.mgmotor.model.AutoSedanHatchback;
import cl.duoc.mgmotor.model.SuvMG;
import cl.duoc.mgmotor.model.VehiculoElectricoMG;
import cl.duoc.mgmotor.model.VehiculoMG;
import cl.duoc.mgmotor.repository.VehiculoRepository;
import cl.duoc.mgmotor.util.Alertas;
import cl.duoc.mgmotor.util.ReglasNegocioMG;
import cl.duoc.mgmotor.util.ValidadorIdentificadores;
import java.time.LocalDate;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class FormularioVehiculoController {

    private static final int TIPO_SEDAN = 0;
    private static final int TIPO_SUV = 1;
    private static final int TIPO_ELECTRICO = 2;

    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtVin;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private TextField txtColor;
    @FXML private TextField txtPrecioBase;

    @FXML private GridPane panelSedan;
    @FXML private ComboBox<String> cmbCarroceria;
    @FXML private ComboBox<String> cmbTransmision;
    @FXML private TextField txtRendimiento;

    @FXML private GridPane panelSuv;
    @FXML private ComboBox<String> cmbTraccion;
    @FXML private TextField txtMaletero;
    @FXML private ComboBox<Integer> cmbFilas;

    @FXML private GridPane panelElectrico;
    @FXML private TextField txtAutonomia;
    @FXML private TextField txtBateria;
    @FXML private ComboBox<String> cmbCargador;

    @FXML private Button btnCancelar;

    private final VehiculoRepository vehiculoRepository = new VehiculoRepository();

    @FXML
    public void initialize() {
        cmbTipo.getItems().addAll("Sedán / Hatchback", "SUV", "Eléctrico (EV)");
        cmbCarroceria.getItems().addAll("Sedán", "Hatchback");
        cmbTransmision.getItems().addAll("MANUAL", "AUTOMATICA");
        cmbTraccion.getItems().addAll("4x2", "AWD");
        cmbFilas.getItems().addAll(2, 3);
        cmbCargador.getItems().addAll("CCS2", "CHAdeMO", "GB/T");
        mostrarPanel(-1);
    }

    @FXML
    private void onTipoCambiado() {
        mostrarPanel(cmbTipo.getSelectionModel().getSelectedIndex());
    }

    @FXML
    private void onGuardar() {
        try {
            VehiculoMG nuevo = construirVehiculo();
            List<VehiculoMG> inventario = vehiculoRepository.obtenerTodoElInventario();

            if (vehiculoRepository.buscarVehiculoPorCodigo(nuevo.getCodigoUnidad()) != null) {
                Alertas.advertencia("Código duplicado",
                        "Ya existe una unidad con el código " + nuevo.getCodigoUnidad() + ".");
                return;
            }
            if (vehiculoRepository.existeVin(nuevo.getVin())) {
                Alertas.advertencia("VIN duplicado", "Ya existe una unidad con el VIN " + nuevo.getVin() + ".");
                return;
            }
            if (!ReglasNegocioMG.hayCapacidadEnSucursal(nuevo.getClass(), inventario)) {
                Alertas.advertencia("Capacidad de sala completa",
                        "Se alcanzó el tope de unidades en sala para esta categoría. "
                        + "Tope Sedán/Hatchback: " + ReglasNegocioMG.LIMITE_STOCK_SEDAN
                        + ", SUV: " + ReglasNegocioMG.LIMITE_STOCK_SUV
                        + ", Eléctricos: " + ReglasNegocioMG.LIMITE_STOCK_EV + ".");
                return;
            }
            if (vehiculoRepository.guardarVehiculo(nuevo)) {
                Alertas.info("Vehículo registrado", "Se registró la unidad " + nuevo.resumenUnidad());
                cerrar();
            } else {
                Alertas.error("Error de persistencia", "No se pudo guardar el vehículo en la base de datos.");
            }
        } catch (IllegalArgumentException ex) {
            Alertas.advertencia("Datos inválidos", ex.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    // ------------------------------------------------------------------

    private VehiculoMG construirVehiculo() {
        int tipo = cmbTipo.getSelectionModel().getSelectedIndex();
        if (tipo < 0) {
            throw new IllegalArgumentException("Seleccione el tipo de vehículo.");
        }

        String codigo = texto(txtCodigo).toUpperCase();
        if (!ValidadorIdentificadores.validarCodigoUnidad(codigo)) {
            throw new IllegalArgumentException("El código interno debe tener el formato MG-### (ej. MG-014).");
        }
        String vin = texto(txtVin).toUpperCase();
        if (!ValidadorIdentificadores.validarVin(vin)) {
            throw new IllegalArgumentException(
                    "El VIN debe tener 17 caracteres alfanuméricos en mayúsculas, sin las letras I, O ni Q (ISO 3779).");
        }
        String modelo = texto(txtModelo);
        if (modelo.isEmpty()) {
            throw new IllegalArgumentException("Ingrese el modelo comercial (ej. MG3, MG ZS, MG4, Marvel R).");
        }
        int anio = parseEntero(txtAnio, "año de fabricación");
        int anioActual = LocalDate.now().getYear();
        if (anio < 2020 || anio > anioActual + 1) {
            throw new IllegalArgumentException("El año de fabricación debe estar entre 2020 y " + (anioActual + 1) + ".");
        }
        String color = texto(txtColor);
        if (color.isEmpty()) {
            throw new IllegalArgumentException("Ingrese el color de carrocería.");
        }
        double precioBase = parseMonto(txtPrecioBase, "precio base");
        if (precioBase <= 0) {
            throw new IllegalArgumentException("El precio base debe ser mayor a cero.");
        }

        switch (tipo) {
            case TIPO_SEDAN: {
                String carroceria = requerido(cmbCarroceria, "carrocería");
                String transmision = requerido(cmbTransmision, "transmisión");
                double rendimiento = parseDecimal(txtRendimiento, "rendimiento");
                if (rendimiento <= 0) {
                    throw new IllegalArgumentException("El rendimiento debe ser mayor a cero.");
                }
                return new AutoSedanHatchback(codigo, vin, modelo, anio, color, precioBase,
                        carroceria, transmision, rendimiento);
            }
            case TIPO_SUV: {
                String traccion = requerido(cmbTraccion, "tracción");
                int maletero = parseEntero(txtMaletero, "volumen del maletero");
                if (maletero <= 0) {
                    throw new IllegalArgumentException("El volumen del maletero debe ser mayor a cero.");
                }
                Integer filas = cmbFilas.getValue();
                if (filas == null) {
                    throw new IllegalArgumentException("Seleccione el número de filas de asientos (2 o 3).");
                }
                return new SuvMG(codigo, vin, modelo, anio, color, precioBase, traccion, maletero, filas);
            }
            case TIPO_ELECTRICO: {
                int autonomia = parseEntero(txtAutonomia, "autonomía WLTP");
                double bateria = parseDecimal(txtBateria, "capacidad de batería");
                if (autonomia <= 0 || bateria <= 0) {
                    throw new IllegalArgumentException("La autonomía y la batería deben ser mayores a cero.");
                }
                String cargador = requerido(cmbCargador, "conector de carga rápida");
                return new VehiculoElectricoMG(codigo, vin, modelo, anio, color, precioBase,
                        autonomia, bateria, cargador);
            }
            default:
                throw new IllegalArgumentException("Tipo de vehículo no reconocido.");
        }
    }

    private void mostrarPanel(int tipo) {
        alternar(panelSedan, tipo == TIPO_SEDAN);
        alternar(panelSuv, tipo == TIPO_SUV);
        alternar(panelElectrico, tipo == TIPO_ELECTRICO);
        if (btnCancelar.getScene() != null && btnCancelar.getScene().getWindow() != null) {
            btnCancelar.getScene().getWindow().sizeToScene();
        }
    }

    private void alternar(GridPane panel, boolean visible) {
        panel.setVisible(visible);
        panel.setManaged(visible);
    }

    private String texto(TextField campo) {
        return campo.getText() == null ? "" : campo.getText().trim();
    }

    private String requerido(ComboBox<String> combo, String nombreCampo) {
        String valor = combo.getValue();
        if (valor == null || valor.isEmpty()) {
            throw new IllegalArgumentException("Seleccione " + nombreCampo + ".");
        }
        return valor;
    }

    private int parseEntero(TextField campo, String nombreCampo) {
        try {
            return Integer.parseInt(texto(campo));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El campo " + nombreCampo + " debe ser un número entero.");
        }
    }

   
    private double parseMonto(TextField campo, String nombreCampo) {
        try {
            return Double.parseDouble(texto(campo).replace(".", "").replace(" ", ""));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El campo " + nombreCampo + " debe ser un monto numérico en CLP.");
        }
    }

  
    private double parseDecimal(TextField campo, String nombreCampo) {
        try {
            return Double.parseDouble(texto(campo).replace(",", "."));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El campo " + nombreCampo + " debe ser numérico (ej. 15.5).");
        }
    }

    private void cerrar() {
        ((Stage) btnCancelar.getScene().getWindow()).close();
    }
}
