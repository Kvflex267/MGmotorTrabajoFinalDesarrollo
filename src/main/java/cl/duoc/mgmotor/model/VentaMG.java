package cl.duoc.mgmotor.model;

import java.time.LocalDate;

public class VentaMG {

    private String codigoVenta;
    private LocalDate fechaVenta;
    private String medioPago;
    private double montoFinal;
    private ClienteMG cliente;
    private VehiculoMG vehiculo;

    public VentaMG(String codigoVenta, LocalDate fechaVenta, String medioPago,
                   ClienteMG cliente, VehiculoMG vehiculo) {
        this.codigoVenta = codigoVenta;
        this.fechaVenta = fechaVenta;
        this.medioPago = medioPago;
        this.cliente = cliente;
        this.vehiculo = vehiculo;
        this.montoFinal = vehiculo.calcularPrecioFinal();
    }

    public VentaMG(String codigoVenta, LocalDate fechaVenta, String medioPago,
                   double montoFinal, ClienteMG cliente, VehiculoMG vehiculo) {
        this.codigoVenta = codigoVenta;
        this.fechaVenta = fechaVenta;
        this.medioPago = medioPago;
        this.montoFinal = montoFinal;
        this.cliente = cliente;
        this.vehiculo = vehiculo;
    }

    public String getCodigoVenta() { return codigoVenta; }
    public LocalDate getFechaVenta() { return fechaVenta; }
    public String getMedioPago() { return medioPago; }
    public double getMontoFinal() { return montoFinal; }
    public ClienteMG getCliente() { return cliente; }
    public VehiculoMG getVehiculo() { return vehiculo; }
}
