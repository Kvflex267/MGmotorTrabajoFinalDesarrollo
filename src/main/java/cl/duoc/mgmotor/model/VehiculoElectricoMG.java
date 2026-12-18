package cl.duoc.mgmotor.model;

public class VehiculoElectricoMG extends VehiculoMG {

    private int autonomiaKm;
    private double capacidadBateriaKwh;
    private String tipoCargador;

    public VehiculoElectricoMG(String codigoUnidad, String vin, String modelo, int anio, String color,
                               double precioBase, int autonomiaKm, double capacidadBateriaKwh,
                               String tipoCargador) {
        super(codigoUnidad, vin, modelo, anio, color, precioBase);
        this.autonomiaKm = autonomiaKm;
        this.capacidadBateriaKwh = capacidadBateriaKwh;
        this.tipoCargador = tipoCargador.
    }

    @Override
    public double calcularPrecioFinal() {
        double bonoElectromovilidad = (this.capacidadBateriaKwh >= 60.0) ? 1500000.0 : 1000000.0;
        return Math.max(0, getPrecioBase() - bonoElectromovilidad);
    }

    public int getAutonomiaKm() { return autonomiaKm; }
    public double getCapacidadBateriaKwh() { return capacidadBateriaKwh; }
    public String getTipoCargador() { return tipoCargador; }
}
