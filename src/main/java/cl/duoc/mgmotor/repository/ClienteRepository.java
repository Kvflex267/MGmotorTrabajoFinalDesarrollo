package cl.duoc.mgmotor.repository;

import cl.duoc.mgmotor.dao.ClienteDAOImpl;
import cl.duoc.mgmotor.dao.IClienteDAO;
import cl.duoc.mgmotor.model.ClienteMG;
import java.util.List;

public class ClienteRepository {

    private final IClienteDAO clienteDAO;

    public ClienteRepository() {
        this.clienteDAO = new ClienteDAOImpl();
    }

    public ClienteMG buscarClientePorRut(String rut) {
        return clienteDAO.buscarPorRut(rut);
    }

    public List<ClienteMG> listarClientes() {
        return clienteDAO.listarTodos();
    }

    public boolean guardarCliente(ClienteMG cliente) {
        return clienteDAO.insertar(cliente);
    }
}
