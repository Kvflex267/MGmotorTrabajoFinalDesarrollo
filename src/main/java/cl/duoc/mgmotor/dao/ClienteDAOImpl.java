package cl.duoc.mgmotor.dao;

import cl.duoc.mgmotor.database.DatabaseConnection;
import cl.duoc.mgmotor.exception.RutInvalidoException;
import cl.duoc.mgmotor.model.ClienteMG;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements IClienteDAO {

    @Override
    public boolean insertar(ClienteMG c) {
        String sql = "INSERT INTO CLIENTE (rut, nombre, correo, telefono) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getRut());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getCorreo());
            ps.setString(4, c.getTelefono());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Error al insertar cliente: " + ex.getMessage());
            return false;
        }
    }

    @Override
    public ClienteMG buscarPorRut(String rut) {
        String sql = "SELECT rut, nombre, correo, telefono FROM CLIENTE WHERE rut = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapearCliente(rs);
            }
        } catch (SQLException ex) {
            System.err.println("Error al buscar cliente: " + ex.getMessage());
        }
        return null;
    }

    @Override
    public List<ClienteMG> listarTodos() {
        List<ClienteMG> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre, correo, telefono FROM CLIENTE ORDER BY nombre";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ClienteMG c = mapearCliente(rs);
                if (c != null) lista.add(c);
            }
        } catch (SQLException ex) {
            System.err.println("Error al listar clientes: " + ex.getMessage());
        }
        return lista;
    }

    private ClienteMG mapearCliente(ResultSet rs) throws SQLException {
        try {
            return new ClienteMG(rs.getString("rut"), rs.getString("nombre"),
                    rs.getString("correo"), rs.getString("telefono"));
        } catch (RutInvalidoException ex) {
            System.err.println("Cliente con RUT inválido en BD, se omite: " + ex.getMessage());
            return null;
        }
    }
}
