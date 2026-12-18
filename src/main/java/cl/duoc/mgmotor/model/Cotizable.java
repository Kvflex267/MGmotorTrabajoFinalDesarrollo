package cl.duoc.mgmotor.model;

public interface Cotizable {
    double calcularPrecioFinal();
    double calcularCuotaEstimada(int meses);
    double calcularCuotaEstimada(int meses, double porcentajePie);
}
