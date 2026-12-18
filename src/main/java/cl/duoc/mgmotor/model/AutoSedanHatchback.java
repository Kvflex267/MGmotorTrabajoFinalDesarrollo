package cl.duoc.mgmotor.model;

public class AutoSedanHatchback extends VehiculoMG {

    private String tipoCarroceria;
    private String transmision;
    private double rendimientoKmKwh;

    public AutoSedanHatchback(String codigoUnidad, String vin, String modelo, int anio, String color,
                              double precioBase, String tipoCarroceria, String transmision,
                              double rendimientoKmKwh) {
        super(codigoUnidad, vin, modelo, anio, color, precioBase);
        this.tipoCarroceria = tipoCarroceria;
        this.transmision = transmision;
        this.rendimientoKmKwh = rendimientoKmKwh;
    }

    @Override
    public double calcularPrecioFinal() {
        double bonoFinanciamiento = transmision.equalsIgnoreCase("AUTOMATICA") ? 600000.0 : 400000.0;
        return Math.max(0, getPrecioBase() - bonoFinanciamiento);
    }

    public String getTipoCarroceria() { return tipoCarroceria; }
    public String getTransmision() { return transmision; }
    public double getRendimientoKmKwh() { return rendimientoKmKwh; }
}
