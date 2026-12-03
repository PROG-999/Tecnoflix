package cl.duoc.tecnofix.dao;

import cl.duoc.tecnofix.conexion.ConexionBD;
import cl.duoc.tecnofix.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO {

    @Override
    public List<Cliente> obtenerTodos() throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT id_cliente, rut, nombre_completo, telefono FROM cliente ORDER BY nombre_completo";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement sentencia = cnx.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                clientes.add(new Cliente(
                        resultado.getInt("id_cliente"),
                        resultado.getString("rut"),
                        resultado.getString("nombre_completo"),
                        resultado.getString("telefono")
                ));
            }
        }
        return clientes;
    }

    @Override
    public boolean insertar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (rut, nombre_completo, telefono) VALUES (?, ?, ?)";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement sentencia = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            sentencia.setString(1, cliente.getRut());
            sentencia.setString(2, cliente.getNombreCompleto());
            sentencia.setString(3, cliente.getTelefono());

            int filasAfectadas = sentencia.executeUpdate();
            if (filasAfectadas > 0) {
                try (ResultSet claves = sentencia.getGeneratedKeys()) {
                    if (claves.next()) {
                        cliente.setId(claves.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    @Override
    public boolean existeRut(String rut) throws SQLException {
        String sql = "SELECT 1 FROM cliente WHERE rut = ?";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement sentencia = cnx.prepareStatement(sql)) {

            sentencia.setString(1, rut);

            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }
}
