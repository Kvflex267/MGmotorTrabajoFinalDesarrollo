package cl.duoc.mgmotor.model;

import cl.duoc.mgmotor.exception.VehiculoNoDisponibleException;

public abstract class VehiculoMG implements Cotizable {

    private String codigoUnidad;
    private String vin;
    private String modelo;
    private int anio;
    private String color;
    private double precioBase;
    private EstadoVehiculo estado;

    public VehiculoMG(String codigoUnidad, String vin, String modelo, int anio,
                      String color, double precioBase) {
        this.codigoUnidad = codigoUnidad;
        this.vin = vin;
        this.modelo = modelo;
        this.anio = anio;
        this.color = color;
        this.precioBase = precioBase;
        this.estado = EstadoVehiculo.DISPONIBLE;
    }

    public boolean esOperableParaVenta() {
        return this.estado == EstadoVehiculo.DISPONIBLE;
    }

    public void avanzarEstado() throws VehiculoNoDisponibleException {
        if (this.estado == EstadoVehiculo.DISPONIBLE) {
            this.estado = EstadoVehiculo.RESERVADO;
        } else if (this.estado == EstadoVehiculo.RESERVADO) {
            this.estado = EstadoVehiculo.VENDIDO;
        } else {
            throw new VehiculoNoDisponibleException("El vehículo " + codigoUnidad
                    + " ya se encuentra vendido.");
        }
    }

    public String resumenUnidad() {
        return String.format("[%s] %s %d (%s) - Estado: %s", codigoUnidad, modelo,
                anio, color, estado);
    }

    @Override
    public double calcularCuotaEstimada(int meses) {
        return this.calcularCuotaEstimada(meses, 0.20);
    }

    @Override
    public double calcularCuotaEstimada(int meses, double porcentajePie) {
        if (meses <= 0 || porcentajePie < 0 || porcentajePie > 1) return 0;
        double saldoAFinanciar = calcularPrecioFinal() * (1.0 - porcentajePie);
        double interesMensual = 0.0125;
        return (saldoAFinanciar * interesMensual) / (1 - Math.pow(1 + interesMensual, -meses));
    }

    @Override
    public abstract double calcularPrecioFinal();

    public String getCodigoUnidad() { return codigoUnidad; }
    public String getVin() { return vin; }
    public String getModelo() { return modelo; }
    public int getAnio() { return anio; }
    public String getColor() { return color; }
    public double getPrecioBase() { return precioBase; }
    public EstadoVehiculo getEstado() { return estado; }
    public void setEstado(EstadoVehiculo estado) { this.estado = estado; }
}
