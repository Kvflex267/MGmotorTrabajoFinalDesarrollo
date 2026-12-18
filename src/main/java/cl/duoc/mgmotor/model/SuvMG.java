package cl.duoc.mgmotor.model;

public class SuvMG extends VehiculoMG {

    private String traccion;
    private int capacidadMaleteroLitros;
    private int filasAsientos;

    public SuvMG(String codigoUnidad, String vin, String modelo, int anio, String color,
                 double precioBase, String traccion, int capacidadMaleteroLitros, int filasAsientos) {
        super(codigoUnidad, vin, modelo, anio, color, precioBase);
        this.traccion = traccion;
        this.capacidadMaleteroLitros = capacidadMaleteroLitros;
        this.filasAsientos = filasAsientos;
    }

    @Override
    public double calcularPrecioFinal() {
        double tasaImpuestoVerde = traccion.equalsIgnoreCase("AWD") ? 0.04 : 0.025;
        double impuestoVerde = getPrecioBase() * tasaImpuestoVerde;
        double bonoPromocional = 300000.0;
        return Math.max(0, (getPrecioBase() + impuestoVerde) - bonoPromocional);
    }

    public String getTraccion() { return traccion; }
    public int getCapacidadMaleteroLitros() { return capacidadMaleteroLitros; }
    public int getFilasAsientos() { return filasAsientos; }
}
