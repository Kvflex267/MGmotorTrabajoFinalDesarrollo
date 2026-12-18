package cl.duoc.mgmotor.model;

public enum EstadoVehiculo {
    DISPONIBLE(1, "Disponible para venta"),
    RESERVADO(2, "Con reserva comercial vigente"),
    VENDIDO(3, "Facturado y transferido");

    private final int orden;
    private final String glosa;

    EstadoVehiculo(int orden, String glosa) {
        this.orden = orden;
        this.glosa = glosa;
    }

    public int getOrden() { return orden; }
    public String getGlosa() { return glosa; }
}
