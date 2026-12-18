package cl.duoc.mgmotor.controller;

import cl.duoc.mgmotor.exception.RutInvalidoException;
import cl.duoc.mgmotor.exception.VehiculoNoDisponibleException;
import cl.duoc.mgmotor.model.ClienteMG;
import cl.duoc.mgmotor.model.EstadoVehiculo;
import cl.duoc.mgmotor.model.VehiculoMG;
import cl.duoc.mgmotor.model.VentaMG;
import cl.duoc.mgmotor.repository.ClienteRepository;
import cl.duoc.mgmotor.repository.VehiculoRepository;
import cl.duoc.mgmotor.repository.VentaRepository;
import cl.duoc.mgmotor.util.Alertas;
import cl.duoc.mgmotor.util.Formato;
import cl.duoc.mgmotor.util.ReglasNegocioMG;
import java.time.LocalDate;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class FormularioVentaController {

    @FXML private Label lblVehiculo;
    @FXML private Label lblPrecioFinal;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtTelefono;
    @FXML private ComboBox<String> cmbMedioPago;
    @FXML private DatePicker dpFecha;
    @FXML private Button btnCancelar;

    private final VehiculoRepository vehiculoRepository = new VehiculoRepository();
    private final ClienteRepository clienteRepository = new ClienteRepository();
    private final VentaRepository ventaRepository = new VentaRepository();

    private VehiculoMG vehiculo;

    @FXML
    public void initialize() {
        cmbMedioPago.getItems().addAll("Efectivo", "Transferencia", "Tarjeta de débito",
                "Tarjeta de crédito", "Crédito automotriz");
        cmbMedioPago.getSelectionModel().selectFirst();
        dpFecha.setValue(LocalDate.now());
    }

    /** Lo invoca InventarioController antes de mostrar el diálogo. */
    public void setVehiculo(VehiculoMG vehiculo) {
        this.vehiculo = vehiculo;
        lblVehiculo.setText(vehiculo.resumenUnidad());
        lblPrecioFinal.setText("Precio final: " + Formato.clp(vehiculo.calcularPrecioFinal()));
    }

    @FXML
    private void onBuscarCliente() {
        String rut = normalizarRut(txtRut.getText());
        if (rut.isEmpty()) {
            Alertas.advertencia("RUT requerido", "Ingrese el RUT del cliente (formato 12345678-9).");
            return;
        }
        ClienteMG existente = clienteRepository.buscarClientePorRut(rut);
        if (existente == null) {
            Alertas.info("Cliente nuevo", "El RUT no está registrado. Complete los datos para registrarlo con la venta.");
            return;
        }
        txtRut.setText(existente.getRut());
        txtNombre.setText(existente.getNombre());
        txtCorreo.setText(existente.getCorreo());
        txtTelefono.setText(existente.getTelefono());
    }

    @FXML
    private void onConfirmar() {
        if (vehiculo == null) return;

        String nombre = texto(txtNombre);
        String correo = texto(txtCorreo);
        String telefono = texto(txtTelefono);
        if (nombre.isEmpty() || correo.isEmpty() || telefono.isEmpty()) {
            Alertas.advertencia("Datos incompletos", "Complete nombre, correo y teléfono del cliente.");
            return;
        }
        if (!correo.contains("@") || !correo.contains(".")) {
            Alertas.advertencia("Correo inválido", "Ingrese un correo electrónico válido.");
            return;
        }
        if (cmbMedioPago.getValue() == null || dpFecha.getValue() == null) {
            Alertas.advertencia("Datos incompletos", "Seleccione el medio de pago y la fecha de venta.");
            return;
        }

        try {
            ClienteMG cliente = new ClienteMG(normalizarRut(txtRut.getText()), nombre, correo, telefono);

            // R2: límite de vehículos por cliente
            List<VentaMG> historico = ventaRepository.listarVentas();
            if (!ReglasNegocioMG.puedeClienteOperar(cliente, historico)) {
                Alertas.advertencia("Límite de compra alcanzado",
                        "El cliente ya alcanzó el máximo de " + ReglasNegocioMG.LIMITE_VEHICULOS_POR_CLIENTE
                        + " vehículos por cliente.");
                return;
            }

            // Se trabaja sobre el estado más reciente de la BD
            VehiculoMG actual = vehiculoRepository.buscarVehiculoPorCodigo(vehiculo.getCodigoUnidad());
            if (actual == null) {
                Alertas.error("Unidad inexistente", "La unidad " + vehiculo.getCodigoUnidad() + " ya no existe.");
                return;
            }

            // Secuencia obligatoria DISPONIBLE -> RESERVADO -> VENDIDO.
            // Si ya estaba VENDIDO, avanzarEstado() lanza VehiculoNoDisponibleException.
            do {
                actual.avanzarEstado();
            } while (actual.getEstado() != EstadoVehiculo.VENDIDO);

            VentaMG venta = new VentaMG(generarCodigoVenta(), dpFecha.getValue(),
                    cmbMedioPago.getValue(), cliente, actual);

            if (ventaRepository.registrarVenta(venta)) {
                Alertas.info("Venta formalizada",
                        "Venta " + venta.getCodigoVenta() + " registrada por " + Formato.clp(venta.getMontoFinal()) + ".");
                cerrar();
            } else {
                Alertas.error("Error de persistencia",
                        "No se pudo registrar la venta. No se realizaron cambios en la base de datos.");
            }
        } catch (RutInvalidoException | VehiculoNoDisponibleException ex) {
            Alertas.advertencia("No se pudo formalizar la venta", ex.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    // ------------------------------------------------------------------

    private String generarCodigoVenta() {
        return "VTA-" + System.currentTimeMillis();
    }

    /** Quita puntos y espacios: 12.345.678-9 -> 12345678-9 */
    private String normalizarRut(String rut) {
        return rut == null ? "" : rut.replace(".", "").replace(" ", "").trim();
    }

    private String texto(TextField campo) {
        return campo.getText() == null ? "" : campo.getText().trim();
    }

    private void cerrar() {
        ((Stage) btnCancelar.getScene().getWindow()).close();
    }
}
