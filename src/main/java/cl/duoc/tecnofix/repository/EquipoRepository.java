package cl.duoc.tecnofix.repository;

import cl.duoc.tecnofix.dao.EquipoDAO;
import cl.duoc.tecnofix.model.Cliente;
import cl.duoc.tecnofix.model.Equipo;
import cl.duoc.tecnofix.model.ReglaNegocioException;

import java.sql.SQLException;
import java.util.List;

public class EquipoRepository {

    private final EquipoDAO equipoDAO;

    public EquipoRepository(EquipoDAO equipoDAO) {
        if (equipoDAO == null) {
            throw new IllegalArgumentException("El DAO de equipo no puede ser nulo.");
        }
        this.equipoDAO = equipoDAO;
    }

    public List<Equipo> obtenerTodos() throws SQLException {
        return equipoDAO.obtenerTodos();
    }

    public boolean eliminar(int id) throws SQLException {
        return equipoDAO.eliminar(id);
    }

    //Valida las reglas de negocio de un equipo nuevo, sin guardarlo.
    public void validarRegistro(Equipo equipo) throws SQLException, ReglaNegocioException {
        if (equipoDAO.existeNumeroSerie(equipo.getNumeroSerie())) {
            throw new ReglaNegocioException("El número de serie " + equipo.getNumeroSerie()
                    + " ya está registrado. Ingresa uno distinto.");
        }
        validarMaximoPorCliente(equipo.getCliente());
        if (equipo.getEstado() != Equipo.ESTADO_ENTREGADO) {
            validarCapacidadPorTipo(equipo);
        }
    }

    // Valida las reglas de negocio de la modificación de un equipo existente, sin guardarla.
    public void validarModificacion(Equipo nuevo, Equipo original) throws SQLException, ReglaNegocioException {
        if (nuevo.getCliente().getId() != original.getCliente().getId()) {
            validarMaximoPorCliente(nuevo.getCliente());
        }
        boolean vuelveAOcuparCapacidad = nuevo.getEstado() != Equipo.ESTADO_ENTREGADO
                && original.getEstado() == Equipo.ESTADO_ENTREGADO;
        if (vuelveAOcuparCapacidad) {
            validarCapacidadPorTipo(nuevo);
        }
    }

    public boolean registrar(Equipo equipo) throws SQLException, ReglaNegocioException {
        validarRegistro(equipo);
        return equipoDAO.insertar(equipo);
    }

    public boolean modificar(Equipo nuevo, Equipo original) throws SQLException, ReglaNegocioException {
        validarModificacion(nuevo, original);
        return equipoDAO.actualizar(nuevo);
    }

    // R2: máximo de equipos por cliente.
    private void validarMaximoPorCliente(Cliente cliente) throws SQLException, ReglaNegocioException {
        boolean clienteYaRegistrado = cliente.getId() != 0;
        if (clienteYaRegistrado && equipoDAO.contarPorCliente(cliente.getId()) >= Cliente.MAX_EQUIPOS) {
            throw new ReglaNegocioException("El cliente " + cliente.getNombreCompleto()
                    + " ya tiene " + Cliente.MAX_EQUIPOS
                    + " equipos registrados, que es el máximo permitido por cliente.");
        }
    }

    // R3: capacidad máxima por tipo, sin contar los equipos ya entregados.
    private void validarCapacidadPorTipo(Equipo equipo) throws SQLException, ReglaNegocioException {
        if (equipoDAO.contarSinEntregarPorTipo(equipo.getIdTipo()) >= equipo.getCapacidadMaxima()) {
            throw new ReglaNegocioException("El taller ya tiene " + equipo.getCapacidadMaxima()
                    + " equipos de tipo " + equipo.getTipo()
                    + " sin entregar, que es su capacidad máxima.");
        }
    }
}
