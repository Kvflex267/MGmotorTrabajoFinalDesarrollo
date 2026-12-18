package cl.duoc.mgmotor.util;

import cl.duoc.mgmotor.model.*;
import java.util.List;

public class ReglasNegocioMG {

    public static final int LIMITE_VEHICULOS_POR_CLIENTE = 3; // R2
    public static final int LIMITE_STOCK_SEDAN = 15;          // R3
    public static final int LIMITE_STOCK_SUV = 12;            // R3
    public static final int LIMITE_STOCK_EV = 8;              // R3

    public static boolean puedeClienteOperar(ClienteMG cliente, List<VentaMG> historicoVentas) {
        long comprasActivas = historicoVentas.stream()
                .filter(v -> v.getCliente().getRut().equalsIgnoreCase(cliente.getRut()))
                .filter(v -> v.getVehiculo().getEstado() != EstadoVehiculo.DISPONIBLE)
                .count();
        return comprasActivas < LIMITE_VEHICULOS_POR_CLIENTE;
    }

    public static boolean hayCapacidadEnSucursal(Class<? extends VehiculoMG> tipo,
                                                 List<VehiculoMG> inventario) {
        long unidadesActuales = inventario.stream()
                .filter(tipo::isInstance)
                .filter(v -> v.getEstado() != EstadoVehiculo.VENDIDO)
                .count();

        if (tipo.equals(AutoSedanHatchback.class)) return unidadesActuales < LIMITE_STOCK_SEDAN;
        if (tipo.equals(SuvMG.class)) return unidadesActuales < LIMITE_STOCK_SUV;
        if (tipo.equals(VehiculoElectricoMG.class)) return unidadesActuales < LIMITE_STOCK_EV;
        return false;
    }
}
