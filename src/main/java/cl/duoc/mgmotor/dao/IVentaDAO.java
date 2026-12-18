package cl.duoc.mgmotor.dao;

import cl.duoc.mgmotor.model.VentaMG;
import java.util.List;

public interface IVentaDAO {
    
    boolean registrarVenta(VentaMG venta);
    List<VentaMG> listarTodas();
}
