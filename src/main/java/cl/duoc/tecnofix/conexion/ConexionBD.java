package cl.duoc.tecnofix.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


 // Clase centralizada para la gestión de la conexión a MySQL: concentra los parámetros
  //de configuración y expone los métodos para obtener y cerrar la conexión.
public class ConexionBD {
// Clase centralizada de conexion JDBC a MySQL: gestiona parametros, apertura y cierre seguro de recursos
    private static final String URL = "jdbc:mysql://localhost:3306/tecnofix";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }


      //Cierra la conexión recibida. Acepta null para poder usarse desde un bloque finally.
    public static void cerrar(Connection conexion) {
        if (conexion == null) {
            return;
        }
        try {
            conexion.close();
        } catch (SQLException e) {
            System.err.println("No se pudo cerrar la conexión: " + e.getMessage());
        }
    }


     //Verifica que la base de datos responda, liberando siempre la conexión de prueba.

    public static boolean probarConexion() {
        Connection conexion = null;
        try {
            conexion = getConnection();
            return conexion.isValid(3);
        } catch (SQLException e) {
            return false;
        } finally {
            cerrar(conexion);
        }
    }
}
