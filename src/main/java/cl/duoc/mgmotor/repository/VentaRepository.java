package cl.duoc.mgmotor.repository;

import cl.duoc.mgmotor.dao.IVentaDAO;
import cl.duoc.mgmotor.dao.VentaDAOImpl;
import cl.duoc.mgmotor.model.VentaMG;
import java.util.List;

public class VentaRepository {

    private final IVentaDAO ventaDAO;

    public VentaRepository() {
        this.ventaDAO = new VentaDAOImpl();
    }

    public boolean registrarVenta(VentaMG venta) {
        return ventaDAO.registrarVenta(venta);
    }

    public List<VentaMG> listarVentas() {
        return ventaDAO.listarTodas();
    }
}
