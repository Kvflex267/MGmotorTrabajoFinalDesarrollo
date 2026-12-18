package cl.duoc.mgmotor.repository;

import cl.duoc.mgmotor.dao.IVehiculoDAO;
import cl.duoc.mgmotor.dao.VehiculoDAOImpl;
import cl.duoc.mgmotor.model.VehiculoMG;
import java.util.List;

public class VehiculoRepository {

    private final IVehiculoDAO vehiculoDAO;

    public VehiculoRepository() {
        this.vehiculoDAO = new VehiculoDAOImpl();
    }

    public List<VehiculoMG> obtenerTodoElInventario() {
        return vehiculoDAO.listarTodos();
    }

    public boolean guardarVehiculo(VehiculoMG vehiculo) {
        return vehiculoDAO.insertar(vehiculo);
    }

    public boolean actualizarEstadoVehiculo(String codigo, String estado) {
        return vehiculoDAO.actualizarEstado(codigo, estado);
    }

    public VehiculoMG buscarVehiculoPorCodigo(String codigo) {
        return vehiculoDAO.buscarPorCodigo(codigo);
    }

    public boolean eliminarVehiculo(String codigo) {
        return vehiculoDAO.eliminar(codigo);
    }

    public boolean existeVin(String vin) {
        return vehiculoDAO.existeVin(vin);
    }
}
