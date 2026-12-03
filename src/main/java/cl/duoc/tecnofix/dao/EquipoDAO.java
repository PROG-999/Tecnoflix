package cl.duoc.tecnofix.dao;

import cl.duoc.tecnofix.model.Equipo;
import java.sql.SQLException;
import java.util.List;

public interface EquipoDAO {

    List<Equipo> obtenerTodos() throws SQLException;

    boolean insertar(Equipo equipo) throws SQLException;

    boolean actualizar(Equipo equipo) throws SQLException;

    boolean eliminar(int id) throws SQLException;

    boolean existeNumeroSerie(String numeroSerie) throws SQLException;

    int contarPorCliente(int idCliente) throws SQLException;

    int contarSinEntregarPorTipo(int idTipo) throws SQLException;
}
