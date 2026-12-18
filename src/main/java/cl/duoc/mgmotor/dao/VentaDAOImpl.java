package cl.duoc.mgmotor.dao;

import cl.duoc.mgmotor.database.DatabaseConnection;
import cl.duoc.mgmotor.model.ClienteMG;
import cl.duoc.mgmotor.model.VehiculoMG;
import cl.duoc.mgmotor.model.VentaMG;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class VentaDAOImpl implements IVentaDAO {

    private final IClienteDAO clienteDAO = new ClienteDAOImpl();
    private final IVehiculoDAO vehiculoDAO = new VehiculoDAOImpl();

    @Override
    public boolean registrarVenta(VentaMG venta) {
        String sqlExisteCliente = "SELECT 1 FROM CLIENTE WHERE rut = ?";
        String sqlInsertCliente = "INSERT INTO CLIENTE (rut, nombre, correo, telefono) VALUES (?, ?, ?, ?)";
        String sqlInsertVenta = "INSERT INTO VENTA (codigo_venta, fecha_venta, medio_pago, monto_final, "
                + "rut_cliente, codigo_unidad) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlEstado = "UPDATE VEHICULO SET estado = ? WHERE codigo_unidad = ? AND estado <> 'VENDIDO'";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                ClienteMG c = venta.getCliente();

                boolean clienteExiste;
                try (PreparedStatement ps = conn.prepareStatement(sqlExisteCliente)) {
                    ps.setString(1, c.getRut());
                    try (ResultSet rs = ps.executeQuery()) {
                        clienteExiste = rs.next();
                    }
                }
                if (!clienteExiste) {
                    try (PreparedStatement ps = conn.prepareStatement(sqlInsertCliente)) {
                        ps.setString(1, c.getRut());
                        ps.setString(2, c.getNombre());
                        ps.setString(3, c.getCorreo());
                        ps.setString(4, c.getTelefono());
                        ps.executeUpdate();
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlInsertVenta)) {
                    ps.setString(1, venta.getCodigoVenta());
                    ps.setDate(2, Date.valueOf(venta.getFechaVenta()));
                    ps.setString(3, venta.getMedioPago());
                    ps.setDouble(4, venta.getMontoFinal());
                    ps.setString(5, c.getRut());
                    ps.setString(6, venta.getVehiculo().getCodigoUnidad());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlEstado)) {
                    ps.setString(1, venta.getVehiculo().getEstado().name());
                    ps.setString(2, venta.getVehiculo().getCodigoUnidad());
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("No se encontró el vehículo a actualizar.");
                    }
                }

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                System.err.println("Error al registrar venta (rollback aplicado): " + ex.getMessage());
                return false;
            }
        } catch (SQLException ex) {
            System.err.println("Error de conexión al registrar venta: " + ex.getMessage());
            return false;
        }
    }

    @Override
    public List<VentaMG> listarTodas() {
        List<String[]> filas = new ArrayList<>();
        String sql = "SELECT codigo_venta, fecha_venta, medio_pago, monto_final, rut_cliente, codigo_unidad "
                + "FROM VENTA ORDER BY fecha_venta DESC, codigo_venta DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                filas.add(new String[]{
                    rs.getString("codigo_venta"),
                    rs.getDate("fecha_venta").toLocalDate().toString(),
                    rs.getString("medio_pago"),
                    rs.getBigDecimal("monto_final").toPlainString(),
                    rs.getString("rut_cliente"),
                    rs.getString("codigo_unidad")
                });
            }
        } catch (SQLException ex) {
            System.err.println("Error al listar ventas: " + ex.getMessage());
            return new ArrayList<>();
        }

        List<VentaMG> ventas = new ArrayList<>();
        for (String[] f : filas) {
            ClienteMG cliente = clienteDAO.buscarPorRut(f[4]);
            VehiculoMG vehiculo = vehiculoDAO.buscarPorCodigo(f[5]);
            if (cliente != null && vehiculo != null) {
                ventas.add(new VentaMG(f[0], LocalDate.parse(f[1]), f[2],
                        Double.parseDouble(f[3]), cliente, vehiculo));
            }
        }
        return ventas;
    }
}
