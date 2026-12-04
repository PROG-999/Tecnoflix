package cl.duoc.tecnofix.dao;

import cl.duoc.tecnofix.conexion.ConexionBD;
import cl.duoc.tecnofix.model.Cliente;
import cl.duoc.tecnofix.model.Consola;
import cl.duoc.tecnofix.model.Equipo;
import cl.duoc.tecnofix.model.Notebook;
import cl.duoc.tecnofix.model.Smartphone;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EquipoDAOImpl implements EquipoDAO {
// Implementacion JDBC del contrato EquipoDAO usando PreparedStatement y verificacion de filas afectadas
    @Override
    public List<Equipo> obtenerTodos() throws SQLException {
        List<Equipo> equipos = new ArrayList<>();
        Map<Integer, Cliente> clientes = new HashMap<>();

        String sql = "SELECT e.id, e.id_tipo, e.numero_serie, e.marca, e.modelo, e.anio_lanzamiento, " +
                "e.enciende, e.id_estado, e.almacenamiento_gb, e.pantalla_rota, e.ram_gb, " +
                "e.tipo_disco, e.generacion, e.incluye_controles, " +
                "c.id_cliente, c.rut, c.nombre_completo, c.telefono " +
                "FROM equipo e JOIN cliente c ON c.id_cliente = e.id_cliente " +
                "ORDER BY e.id";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement sentencia = cnx.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                int idCliente = resultado.getInt("id_cliente");
                Cliente cliente = clientes.get(idCliente);
                if (cliente == null) {
                    cliente = new Cliente(
                            idCliente,
                            resultado.getString("rut"),
                            resultado.getString("nombre_completo"),
                            resultado.getString("telefono")
                    );
                    clientes.put(idCliente, cliente);
                }

                int id = resultado.getInt("id");
                String numeroSerie = resultado.getString("numero_serie");
                String marca = resultado.getString("marca");
                String modelo = resultado.getString("modelo");
                int anio = resultado.getInt("anio_lanzamiento");
                boolean enciende = resultado.getBoolean("enciende");

                Equipo equipo;
                int idTipo = resultado.getInt("id_tipo");

                if (idTipo == Smartphone.ID_TIPO) {
                    equipo = new Smartphone(
                            id, numeroSerie, marca, modelo, anio, enciende, cliente,
                            resultado.getInt("almacenamiento_gb"),
                            resultado.getBoolean("pantalla_rota")
                    );
                } else if (idTipo == Notebook.ID_TIPO) {
                    equipo = new Notebook(
                            id, numeroSerie, marca, modelo, anio, enciende, cliente,
                            resultado.getInt("ram_gb"),
                            resultado.getString("tipo_disco")
                    );
                } else if (idTipo == Consola.ID_TIPO) {
                    equipo = new Consola(
                            id, numeroSerie, marca, modelo, anio, enciende, cliente,
                            resultado.getString("generacion"),
                            resultado.getBoolean("incluye_controles")
                    );
                } else {
                    continue;
                }

                equipo.setEstado(resultado.getInt("id_estado"));
                try {
                    cliente.agregarEquipo(equipo);
                }catch (IllegalArgumentException e){

                }
                equipos.add(equipo);
            }
        }

        return equipos;
    }

    @Override
    public boolean insertar(Equipo equipo) throws SQLException {
        String sql = "INSERT INTO equipo " +
                "(id_tipo, numero_serie, marca, modelo, anio_lanzamiento, enciende, id_estado, id_cliente, " +
                "almacenamiento_gb, pantalla_rota, ram_gb, tipo_disco, generacion, incluye_controles) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement sentencia = cnx.prepareStatement(sql)) {

            sentencia.setInt(1, equipo.getIdTipo());
            sentencia.setString(2, equipo.getNumeroSerie());
            sentencia.setString(3, equipo.getMarca());
            sentencia.setString(4, equipo.getModelo());
            sentencia.setInt(5, equipo.getAnioLanzamiento());
            sentencia.setBoolean(6, equipo.isEnciende());
            sentencia.setInt(7, equipo.getEstado());
            sentencia.setInt(8, equipo.getCliente().getId());

            asignarDatosPropios(sentencia, 9, equipo);

            return sentencia.executeUpdate() > 0;
        }
    }

    @Override
    public boolean actualizar(Equipo equipo) throws SQLException {
        String sql = "UPDATE equipo SET " +
                "marca = ?, modelo = ?, anio_lanzamiento = ?, enciende = ?, " +
                "id_estado = ?, id_cliente = ?, " +
                "almacenamiento_gb = ?, pantalla_rota = ?, ram_gb = ?, " +
                "tipo_disco = ?, generacion = ?, incluye_controles = ? " +
                "WHERE id = ?";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement sentencia = cnx.prepareStatement(sql)) {

            sentencia.setString(1, equipo.getMarca());
            sentencia.setString(2, equipo.getModelo());
            sentencia.setInt(3, equipo.getAnioLanzamiento());
            sentencia.setBoolean(4, equipo.isEnciende());
            sentencia.setInt(5, equipo.getEstado());
            sentencia.setInt(6, equipo.getCliente().getId());

            asignarDatosPropios(sentencia, 7, equipo);

            sentencia.setInt(13, equipo.getId());

            return sentencia.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM equipo WHERE id = ?";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement sentencia = cnx.prepareStatement(sql)) {

            sentencia.setInt(1, id);
            return sentencia.executeUpdate() > 0;
        }
    }

    @Override
    public boolean existeNumeroSerie(String numeroSerie) throws SQLException {
        String sql = "SELECT 1 FROM equipo WHERE numero_serie = ?";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement sentencia = cnx.prepareStatement(sql)) {

            sentencia.setString(1, numeroSerie);

            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }

    @Override
    public int contarPorCliente(int idCliente) throws SQLException {
        return contar("SELECT COUNT(*) FROM equipo WHERE id_cliente = ?", idCliente);
    }

    @Override
    public int contarSinEntregarPorTipo(int idTipo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM equipo WHERE id_tipo = ? AND id_estado <> ?";
        return contar(sql, idTipo, Equipo.ESTADO_ENTREGADO);
    }

    private int contar(String sql, int... parametros) throws SQLException {
        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement sentencia = cnx.prepareStatement(sql)) {

            for (int i = 0; i < parametros.length; i++) {
                sentencia.setInt(i + 1, parametros[i]);
            }

            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? resultado.getInt(1) : 0;
            }
        }
    }

    private void asignarDatosPropios(PreparedStatement sentencia, int inicio, Equipo equipo)
            throws SQLException {

        sentencia.setNull(inicio, Types.INTEGER);
        sentencia.setNull(inicio + 1, Types.BOOLEAN);
        sentencia.setNull(inicio + 2, Types.INTEGER);
        sentencia.setNull(inicio + 3, Types.VARCHAR);
        sentencia.setNull(inicio + 4, Types.VARCHAR);
        sentencia.setNull(inicio + 5, Types.BOOLEAN);

        if (equipo instanceof Smartphone s) {
            sentencia.setInt(inicio, s.getAlmacenamientoGb());
            sentencia.setBoolean(inicio + 1, s.isPantallaRota());
        } else if (equipo instanceof Notebook n) {
            sentencia.setInt(inicio + 2, n.getRamGb());
            sentencia.setString(inicio + 3, n.getTipoDisco());
        } else if (equipo instanceof Consola c) {
            sentencia.setString(inicio + 4, c.getGeneracion());
            sentencia.setBoolean(inicio + 5, c.isIncluyeControles());
        } else {
            throw new IllegalArgumentException("Tipo de equipo no válido.");
        }
    }
}
