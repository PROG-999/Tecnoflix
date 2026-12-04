package cl.duoc.tecnofix.controller;

import cl.duoc.tecnofix.model.Cliente;
import cl.duoc.tecnofix.model.Equipo;
import cl.duoc.tecnofix.model.Consola;
import cl.duoc.tecnofix.model.Notebook;
import cl.duoc.tecnofix.model.Respaldable;
import cl.duoc.tecnofix.model.Smartphone;
import cl.duoc.tecnofix.repository.ClienteRepository;
import cl.duoc.tecnofix.repository.EquipoRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class MainController {
// Controlador de la vista principal MVC: gestiona tabla observable, filtro por tipo y busqueda en tiempo real
    private final EquipoRepository repositorio;
    private final ClienteRepository clienteRepositorio;

    private static final String OPCION_TODOS = "Todos";
    private static final List<String> ESTILOS_ESTADO =
            List.of("fila-ingresado", "fila-diagnostico", "fila-reparado", "fila-entregado");
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final String RUTA_FORMULARIO = "/cl/duoc/tecnofix/view/equipo-form-view.fxml";
    private static final String RUTA_ESTILOS = "/cl/duoc/tecnofix/view/estilos.css";

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private Label lblCantidad;
    @FXML private Label lblTotal;
    @FXML private Label lblMostrando;
    @FXML private TableView<Equipo> tabla;
    @FXML private TableColumn<Equipo, String> colNumeroSerie;
    @FXML private TableColumn<Equipo, String> colTipo;
    @FXML private TableColumn<Equipo, String> colCliente;
    @FXML private TableColumn<Equipo, String> colEstado;
    @FXML private TableColumn<Equipo, String> colRespaldo;
    @FXML private TableColumn<Equipo, Double> colCosto;

    @FXML private TextField txtDescuento;
    @FXML private Label lblCotizacion;
    @FXML private Label lblMensaje;

    private final ObservableList<Equipo> equipos = FXCollections.observableArrayList();
    private FilteredList<Equipo> filtrados;

    public MainController(EquipoRepository repositorio, ClienteRepository clienteRepositorio) {
        this.repositorio = repositorio;
        this.clienteRepositorio = clienteRepositorio;
    }

    @FXML
    private void initialize() {
        colNumeroSerie.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNumeroSerie()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().toString()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreEstado()));
        colRespaldo.setCellValueFactory(c -> new SimpleStringProperty(textoRespaldo(c.getValue())));
        colCosto.setCellValueFactory(c ->
                new SimpleObjectProperty<>(c.getValue().calcularCostoReparacion()));
        colCosto.setCellFactory(columna -> new TableCell<Equipo, Double>() {
            @Override
            protected void updateItem(Double costo, boolean vacia) {
                super.updateItem(costo, vacia);
                setText(vacia || costo == null ? null : formatearCosto(costo));
            }
        });
        tabla.setPlaceholder(new Label("No hay equipos para mostrar."));

        // I2: cada fila se distingue visualmente según el estado del equipo.
        tabla.setRowFactory(t -> new TableRow<Equipo>() {
            @Override
            protected void updateItem(Equipo equipo, boolean vacia) {
                super.updateItem(equipo, vacia);
                getStyleClass().removeAll(ESTILOS_ESTADO);
                if (!vacia && equipo != null) {
                    getStyleClass().add(estiloDeEstado(equipo.getEstado()));
                }
            }
        });

        // La tabla muestra los equipos filtrados y ordenables por columna.
        filtrados = new FilteredList<>(equipos, e -> true);
        SortedList<Equipo> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenados);

        // RF3 + I3: la búsqueda en tiempo real se combina con el filtro por tipo.
        cbFiltroTipo.setItems(FXCollections.observableArrayList(
                OPCION_TODOS, Smartphone.TIPO, Notebook.TIPO, Consola.TIPO));
        cbFiltroTipo.setValue(OPCION_TODOS);
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltros());
        cbFiltroTipo.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltros());

        // Al seleccionar un equipo se muestra el detalle de su cliente y la cotización.
        lblCotizacion.getStyleClass().setAll("label", "mensaje", "mensaje-info");
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            if (actual != null) {
                mostrarInfo(detalleSeleccion(actual));
            }
            actualizarCotizacion();
        });
        txtDescuento.textProperty().addListener((obs, anterior, actual) -> actualizarCotizacion());
        actualizarCotizacion();

        cargarTabla();
        mostrarInfo("Registra un equipo o selecciona uno de la tabla para editarlo o eliminarlo.");
    }

    @FXML
    private void onRegistrar() {
        try {
            Equipo guardado = abrirFormulario(null);
            if (guardado != null) {
                cargarTabla();
                mostrarExito(describir(guardado) + " registrado correctamente.");
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Equipo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un equipo de la tabla para editar.");
            return;
        }
        try {
            Equipo guardado = abrirFormulario(seleccionado);
            if (guardado != null) {
                cargarTabla();
                mostrarExito(describir(guardado) + " actualizado correctamente.");
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Equipo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un equipo de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar " + describir(seleccionado) + "?");
        confirmacion.setContentText("Esta acción no se puede deshacer.");
        confirmacion.getDialogPane().getStylesheets()
                .add(MainController.class.getResource(RUTA_ESTILOS).toExternalForm());
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            mostrarInfo("Eliminación cancelada.");
            return;
        }

        try {
            boolean eliminado = repositorio.eliminar(seleccionado.getId());
            if (!eliminado) {
                cargarTabla();
                mostrarError("No se eliminó ningún registro: el equipo ya no existe en la base de datos.");
                return;
            }
            seleccionado.getCliente().eliminarEquipo(seleccionado);
            equipos.remove(seleccionado);
            actualizarIndicadores();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (SQLException e) {
            mostrarError("No se pudo eliminar el equipo: " + e.getMessage());
        }
    }

    private Equipo abrirFormulario(Equipo equipo) throws IOException {
        FXMLLoader loader = new FXMLLoader(MainController.class.getResource(RUTA_FORMULARIO));
        loader.setControllerFactory(tipo -> new FormularioController(repositorio, clienteRepositorio));
        Parent raiz = loader.load();
        FormularioController formulario = loader.getController();
        formulario.setEquipo(equipo);

        Stage ventana = new Stage();
        ventana.initOwner(tabla.getScene().getWindow());
        ventana.initModality(Modality.WINDOW_MODAL);
        ventana.setTitle(equipo == null ? "Registrar equipo" : "Editar equipo");
        ventana.setScene(new Scene(raiz));
        ventana.showAndWait();

        return formulario.getEquipoGuardado();
    }

    private void cargarTabla() {
        try {
            equipos.setAll(repositorio.obtenerTodos());
        } catch (SQLException | IllegalArgumentException e) {
            equipos.clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
        actualizarIndicadores();
    }

    private void aplicarFiltros() {
        String buscado = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipo = cbFiltroTipo.getValue();
        boolean todosLosTipos = tipo == null || OPCION_TODOS.equals(tipo);

        filtrados.setPredicate(equipo -> (todosLosTipos || equipo.getTipo().equals(tipo))
                && (buscado.isEmpty()
                || equipo.getNumeroSerie().toLowerCase().contains(buscado)
                || equipo.getCliente().getRut().toLowerCase().contains(buscado)
                || equipo.getCliente().getNombreCompleto().toLowerCase().contains(buscado)));
        actualizarIndicadores();
    }

    /**
     * I4: cantidad de equipos registrados y suma de su costo estimado. Cada equipo aplica
     * su propia regla de cálculo (polimorfismo). Se actualiza después de cada operación.
     */
    private void actualizarIndicadores() {
        double total = 0;
        for (Equipo equipo : equipos) {
            total += equipo.calcularCostoReparacion();
        }
        lblCantidad.setText("Equipos registrados: " + equipos.size());
        lblTotal.setText("Costo total estimado: " + formatearCosto(total));
        lblMostrando.setText("Mostrando en la tabla: " + filtrados.size());
    }

    private String estiloDeEstado(int estado) {
        return switch (estado) {
            case Equipo.ESTADO_INGRESADO -> "fila-ingresado";
            case Equipo.ESTADO_EN_DIAGNOSTICO -> "fila-diagnostico";
            case Equipo.ESTADO_REPARADO -> "fila-reparado";
            default -> "fila-entregado";
        };
    }

    /**
     * Cotiza el equipo seleccionado usando la sobrecarga con porcentaje de descuento.
     */
    private void actualizarCotizacion() {
        Equipo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblCotizacion.setText("Selecciona un equipo para cotizar.");
            return;
        }
        String texto = txtDescuento.getText() == null ? "" : txtDescuento.getText().trim();
        if (texto.isEmpty()) {
            lblCotizacion.setText("Costo estimado: " + formatearCosto(seleccionado.calcularCostoReparacion()));
            return;
        }
        try {
            double descuento = Double.parseDouble(texto.replace(',', '.'));
            double costo = seleccionado.calcularCostoReparacion(descuento);
            double ahorro = seleccionado.calcularCostoReparacion() - costo;
            lblCotizacion.setText("Costo con " + texto + "% de descuento: " + formatearCosto(costo)
                    + " (ahorro de " + formatearCosto(ahorro) + ")");
        } catch (NumberFormatException e) {
            lblCotizacion.setText("El descuento debe ser un número entre 0 y 100.");
        } catch (IllegalArgumentException e) {
            lblCotizacion.setText(e.getMessage());
        }
    }

    private String detalleSeleccion(Equipo equipo) {
        Cliente cliente = equipo.getCliente();
        String detalle = describir(equipo) + " — " + cliente.getNombreCompleto() + " tiene "
                + cliente.cantidadEquipos() + " de " + Cliente.MAX_EQUIPOS + " equipos en el taller"
                + " (costo total estimado: " + formatearCosto(cliente.calcularCostoTotalEquipos()) + ").";
        if (equipo instanceof Respaldable respaldable && respaldable.requiereRespaldoDatos()) {
            detalle += " Este equipo requiere respaldo de datos.";
        }
        if (equipo.estaEnDiagnostico()) {
            detalle += " El equipo está en diagnóstico: aún se está evaluando la falla.";
        }
        if (equipo.estaReparado()) {
            detalle += " El equipo ya está reparado y puede ser retirado por el cliente.";
        }
        return detalle;
    }

    private String textoRespaldo(Equipo equipo) {
        if (equipo instanceof Respaldable respaldable) {
            return respaldable.requiereRespaldoDatos() ? "Sí" : "No";
        }
        return "No aplica";
    }

    private String describir(Equipo equipo) {
        return equipo.getNumeroSerie() + " (" + equipo.getTipo() + ")";
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-exito");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-info");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-error");
    }

    private void mostrarMensaje(String mensaje, String estilo) {
        lblMensaje.getStyleClass().setAll("label", "mensaje", estilo);
        lblMensaje.setText(mensaje);
    }
}
