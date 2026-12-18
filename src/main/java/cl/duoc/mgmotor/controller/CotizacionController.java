package cl.duoc.mgmotor.controller;

import cl.duoc.mgmotor.model.VehiculoMG;
import cl.duoc.mgmotor.util.Alertas;
import cl.duoc.mgmotor.util.Formato;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class CotizacionController {

    private static final int[] PLAZOS_MESES = {12, 24, 36, 48, 60};

    public static class FilaCuota {
        final int meses;
        final double cuotaSinPie;
        final double cuotaConPie;
        final double totalConPie;

        FilaCuota(int meses, double cuotaSinPie, double cuotaConPie, double totalConPie) {
            this.meses = meses;
            this.cuotaSinPie = cuotaSinPie;
            this.cuotaConPie = cuotaConPie;
            this.totalConPie = totalConPie;
        }
    }

    @FXML private Label lblVehiculo;
    @FXML private Label lblPrecioFinal;
    @FXML private Label lblPieMonto;
    @FXML private TextField txtPie;
    @FXML private TableView<FilaCuota> tablaCuotas;
    @FXML private TableColumn<FilaCuota, Integer> colMeses;
    @FXML private TableColumn<FilaCuota, String> colCuotaSinPie;
    @FXML private TableColumn<FilaCuota, String> colCuotaConPie;
    @FXML private TableColumn<FilaCuota, String> colTotalConPie;
    @FXML private Button btnCerrar;

    private VehiculoMG vehiculo;

    @FXML
    public void initialize() {
        colMeses.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().meses).asObject());
        colCuotaSinPie.setCellValueFactory(c -> new SimpleStringProperty(Formato.clp(c.getValue().cuotaSinPie)));
        colCuotaConPie.setCellValueFactory(c -> new SimpleStringProperty(Formato.clp(c.getValue().cuotaConPie)));
        colTotalConPie.setCellValueFactory(c -> new SimpleStringProperty(Formato.clp(c.getValue().totalConPie)));
        txtPie.setText("20");
    }

    public void setVehiculo(VehiculoMG vehiculo) {
        this.vehiculo = vehiculo;
        lblVehiculo.setText(vehiculo.resumenUnidad());
        lblPrecioFinal.setText("Precio final: " + Formato.clp(vehiculo.calcularPrecioFinal()));
        onCalcular();
    }

    @FXML
    private void onCalcular() {
        if (vehiculo == null) return;

        double porcentaje;
        try {
            porcentaje = Double.parseDouble(txtPie.getText().trim().replace(",", "."));
        } catch (NumberFormatException | NullPointerException ex) {
            Alertas.advertencia("Pie inválido", "Ingrese el pie como porcentaje numérico (ej. 20).");
            return;
        }
        if (porcentaje < 0 || porcentaje > 90) {
            Alertas.advertencia("Pie inválido", "El pie inicial debe estar entre 0% y 90%.");
            return;
        }

        double fraccion = porcentaje / 100.0;
        double precioFinal = vehiculo.calcularPrecioFinal();
        double pieMonto = precioFinal * fraccion;
        lblPieMonto.setText("Pie inicial: " + Formato.clp(pieMonto)
                + "   |   Saldo a financiar: " + Formato.clp(precioFinal - pieMonto));

        tablaCuotas.setItems(FXCollections.observableArrayList());
        for (int meses : PLAZOS_MESES) {
            double sinPie = vehiculo.calcularCuotaEstimada(meses, 0.0);
            double conPie = vehiculo.calcularCuotaEstimada(meses, fraccion);
            tablaCuotas.getItems().add(new FilaCuota(meses, sinPie, conPie, pieMonto + conPie * meses));
        }
    }

    @FXML
    private void onCerrar() {
        ((Stage) btnCerrar.getScene().getWindow()).close();
    }
}
