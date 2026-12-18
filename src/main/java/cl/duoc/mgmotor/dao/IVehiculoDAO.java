package cl.duoc.mgmotor.dao;

import cl.duoc.mgmotor.model.VehiculoMG;
import java.util.List;

public interface IVehiculoDAO {
    boolean insertar(VehiculoMG v);
    VehiculoMG buscarPorCodigo(String codigoUnidad);
    List<VehiculoMG> listarTodos();
    boolean actualizarEstado(String codigoUnidad, String nuevoEstado);
    boolean eliminar(String codigoUnidad);
    boolean existeVin(String vin);
}
