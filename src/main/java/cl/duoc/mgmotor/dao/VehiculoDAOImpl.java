package cl.duoc.mgmotor.dao;

import cl.duoc.mgmotor.database.DatabaseConnection;
import cl.duoc.mgmotor.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehiculoDAOImpl implements IVehiculoDAO {

    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getConnection();
    }

    @Override
    public boolean insertar(VehiculoMG v) {
        String sql = "INSERT INTO VEHICULO (codigo_unidad, vin, modelo, anio, color, precio_base, estado, id_tipo, " +
                     "carroceria, transmision, rendimiento, traccion, maletero_litros, filas_asientos, " +
                     "autonomia_km, bateria_kwh, tipo_cargador) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getCodigoUnidad());
            ps.setString(2, v.getVin());
            ps.setString(3, v.getModelo());
            ps.setInt(4, v.getAnio());
            ps.setString(5, v.getColor());
            ps.setDouble(6, v.getPrecioBase());
            ps.setString(7, v.getEstado().name());

            if (v instanceof AutoSedanHatchback) {
                AutoSedanHatchback a = (AutoSedanHatchback) v;
                ps.setInt(8, 1);
                ps.setString(9, a.getTipoCarroceria());
                ps.setString(10, a.getTransmision());
                ps.setDouble(11, a.getRendimientoKmKwh());
                ps.setNull(12, Types.VARCHAR);
                ps.setNull(13, Types.INTEGER);
                ps.setNull(14, Types.INTEGER);
                ps.setNull(15, Types.INTEGER);
                ps.setNull(16, Types.DECIMAL);
                ps.setNull(17, Types.VARCHAR);
            } else if (v instanceof SuvMG) {
                SuvMG s = (SuvMG) v;
                ps.setInt(8, 2);
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.VARCHAR);
                ps.setNull(11, Types.DECIMAL);
                ps.setString(12, s.getTraccion());
                ps.setInt(13, s.getCapacidadMaleteroLitros());
                ps.setInt(14, s.getFilasAsientos());
                ps.setNull(15, Types.INTEGER);
                ps.setNull(16, Types.DECIMAL);
                ps.setNull(17, Types.VARCHAR);
            } else if (v instanceof VehiculoElectricoMG) {
                VehiculoElectricoMG e = (VehiculoElectricoMG) v;
                ps.setInt(8, 3);
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.VARCHAR);
                ps.setNull(11, Types.DECIMAL);
                ps.setNull(12, Types.VARCHAR);
                ps.setNull(13, Types.INTEGER);
                ps.setNull(14, Types.INTEGER);
                ps.setInt(15, e.getAutonomiaKm());
                ps.setDouble(16, e.getCapacidadBateriaKwh());
                ps.setString(17, e.getTipoCargador());
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Error al insertar vehiculo: " + ex.getMessage());
            return false;
        }
    }

    @Override
    public VehiculoMG buscarPorCodigo(String codigoUnidad) {
        String sql = "SELECT * FROM VEHICULO WHERE codigo_unidad = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoUnidad);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapearVehiculo(rs);
            }
        } catch (SQLException ex) {
            System.err.println("Error en consulta: " + ex.getMessage());
        }
        return null;
    }

    @Override
    public List<VehiculoMG> listarTodos() {
        List<VehiculoMG> lista = new ArrayList<>();
        String sql = "SELECT * FROM VEHICULO ORDER BY codigo_unidad";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearVehiculo(rs));
            }
        } catch (SQLException ex) {
            System.err.println("Error al listar vehiculos: " + ex.getMessage());
        }
        return lista;
    }

    @Override
    public boolean actualizarEstado(String codigoUnidad, String nuevoEstado) {
        String sql = "UPDATE VEHICULO SET estado = ? WHERE codigo_unidad = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setString(2, codigoUnidad);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Error al actualizar estado: " + ex.getMessage());
            return false;
        }
    }

    @Override
    public boolean eliminar(String codigoUnidad) {
        String sql = "DELETE FROM VEHICULO WHERE codigo_unidad = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoUnidad);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Error al eliminar vehiculo: " + ex.getMessage());
            return false;
        }
    }

    @Override
    public boolean existeVin(String vin) {
        String sql = "SELECT 1 FROM VEHICULO WHERE vin = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vin);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            System.err.println("Error al verificar VIN: " + ex.getMessage());
            return false;
        }
    }

    private VehiculoMG mapearVehiculo(ResultSet rs) throws SQLException {
        int tipo = rs.getInt("id_tipo");
        VehiculoMG v;
        if (tipo == 1) {
            v = new AutoSedanHatchback(
                    rs.getString("codigo_unidad"), rs.getString("vin"), rs.getString("modelo"),
                    rs.getInt("anio"), rs.getString("color"), rs.getDouble("precio_base"),
                    rs.getString("carroceria"), rs.getString("transmision"), rs.getDouble("rendimiento")
            );
        } else if (tipo == 2) {
            v = new SuvMG(
                    rs.getString("codigo_unidad"), rs.getString("vin"), rs.getString("modelo"),
                    rs.getInt("anio"), rs.getString("color"), rs.getDouble("precio_base"),
                    rs.getString("traccion"), rs.getInt("maletero_litros"), rs.getInt("filas_asientos")
            );
        } else {
            v = new VehiculoElectricoMG(
                    rs.getString("codigo_unidad"), rs.getString("vin"), rs.getString("modelo"),
                    rs.getInt("anio"), rs.getString("color"), rs.getDouble("precio_base"),
                    rs.getInt("autonomia_km"), rs.getDouble("bateria_kwh"), rs.getString("tipo_cargador")
            );
        }
        v.setEstado(EstadoVehiculo.valueOf(rs.getString("estado")));
        return v;
    }
}
