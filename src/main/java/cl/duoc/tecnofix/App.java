package cl.duoc.tecnofix;

import cl.duoc.tecnofix.conexion.ConexionBD;
import cl.duoc.tecnofix.controller.MainController;
import cl.duoc.tecnofix.dao.ClienteDAOImpl;
import cl.duoc.tecnofix.dao.EquipoDAOImpl;
import cl.duoc.tecnofix.repository.ClienteRepository;
import cl.duoc.tecnofix.repository.EquipoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // Única clase que conoce las implementaciones concretas del DAO: las inyecta a los repositorios.
        EquipoRepository equipoRepository = new EquipoRepository(new EquipoDAOImpl());
        ClienteRepository clienteRepository = new ClienteRepository(new ClienteDAOImpl());

        if (!ConexionBD.probarConexion()) {
            Alert aviso = new Alert(Alert.AlertType.ERROR);
            aviso.setTitle("Base de datos");
            aviso.setHeaderText("No se pudo conectar a la base de datos");
            aviso.setContentText("Verifica que MySQL esté activo, que el script scripts/tecnofix_mysql.sql "
                    + "esté ejecutado y que el usuario y la clave de ConexionBD sean correctos.");
            aviso.showAndWait();
        }

        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        loader.setControllerFactory(tipo -> new MainController(equipoRepository, clienteRepository));
        Scene scene = new Scene(loader.load());
        stage.setTitle("TecnoFix — Servicio técnico");
        stage.setScene(scene);
        stage.show();
    }
}
