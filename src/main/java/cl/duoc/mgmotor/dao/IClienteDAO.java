package cl.duoc.mgmotor.dao;

import cl.duoc.mgmotor.model.ClienteMG;
import java.util.List;

public interface IClienteDAO {
    boolean insertar(ClienteMG c);
    ClienteMG buscarPorRut(String rut);
    List<ClienteMG> listarTodos();
}
