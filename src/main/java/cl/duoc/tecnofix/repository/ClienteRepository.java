package cl.duoc.tecnofix.repository;

import cl.duoc.tecnofix.dao.ClienteDAO;
import cl.duoc.tecnofix.model.Cliente;

import java.sql.SQLException;
import java.util.List;

public class ClienteRepository {

    private final ClienteDAO clienteDAO;

    public ClienteRepository(ClienteDAO clienteDAO) {
        if (clienteDAO == null) {
            throw new IllegalArgumentException("El DAO de cliente no puede ser nulo.");
        }
        this.clienteDAO = clienteDAO;
    }

    public List<Cliente> obtenerTodos() throws SQLException {
        return clienteDAO.obtenerTodos();
    }

    public boolean insertar(Cliente cliente) throws SQLException {
        return clienteDAO.insertar(cliente);
    }

    public boolean existeRut(String rut) throws SQLException {
        return clienteDAO.existeRut(rut);
    }
}
