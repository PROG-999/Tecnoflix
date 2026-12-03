package cl.duoc.tecnofix.controller;

import cl.duoc.tecnofix.model.Cliente;
import cl.duoc.tecnofix.model.Consola;
import cl.duoc.tecnofix.model.Equipo;
import cl.duoc.tecnofix.model.Notebook;
import cl.duoc.tecnofix.model.ReglaNegocioException;
import cl.duoc.tecnofix.model.Smartphone;
import cl.duoc.tecnofix.repository.ClienteRepository;
import cl.duoc.tecnofix.repository.EquipoRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.SQLException;

public class FormularioController {

    private final EquipoRepository equipoRepository;
    private final ClienteRepository clienteRepository;

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtNumeroSerie;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private CheckBox chkEnciende;
    @FXML private ComboBox<String> cbEstado;
    @FXML private TextField txtAlmacenamiento;
    @FXML private CheckBox chkPantallaRota;
    @FXML private TextField txtRam;
    @FXML private ComboBox<String> cbTipoDisco;
    @FXML private ComboBox<String> cbGeneracion;
    @FXML private CheckBox chkControles;
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private CheckBox chkClienteNuevo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefono;
    @FXML private Button btnGuardar;
    @FXML private Label lblMensaje;

    private Equipo enEdicion;
    private Equipo equipoGuardado;

    public FormularioController(EquipoRepository equipoRepository, ClienteRepository clienteRepository) {
        this.equipoRepository = equipoRepository;
        this.clienteRepository = clienteRepository;
    }

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Smartphone.TIPO, Notebook.TIPO, Consola.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        cbEstado.setItems(FXCollections.observableArrayList(Equipo.ESTADOS));
        cbTipoDisco.setItems(FXCollections.observableArrayList(Notebook.TIPOS_DISCO));
        cbGeneracion.setItems(FXCollections.observableArrayList(Consola.GENERACIONES));
        chkClienteNuevo.selectedProperty().addListener((obs, anterior, actual) -> actualizarCamposCliente());
        cbEstado.setValue(Equipo.nombreEstado(Equipo.ESTADO_INGRESADO));
        cbEstado.setDisable(true);

        cargarClientes();
        actualizarCamposPorTipo();
        actualizarCamposCliente();
        mostrarInfo("Completa los datos y presiona Guardar.");
    }

    public void setEquipo(Equipo equipo) {
        if (equipo == null) {
            return;
        }
        enEdicion = equipo;
        lblTitulo.setText("Editar equipo " + equipo.getNumeroSerie());

        cbTipo.setValue(equipo.getTipo());
        cbTipo.setDisable(true);
        txtNumeroSerie.setText(equipo.getNumeroSerie());
        txtNumeroSerie.setDisable(true);
        txtMarca.setText(equipo.getMarca());
        txtModelo.setText(equipo.getModelo());
        txtAnio.setText(String.valueOf(equipo.getAnioLanzamiento()));
        chkEnciende.setSelected(equipo.isEnciende());
        cbEstado.setValue(equipo.getNombreEstado());
        cbEstado.setDisable(false);

        chkClienteNuevo.setSelected(false);
        actualizarCamposCliente();
        for (Cliente cliente : cbCliente.getItems()) {
            if (cliente.getId() == equipo.getCliente().getId()) {
                cbCliente.setValue(cliente);
            }
        }

        if (equipo instanceof Smartphone smartphone) {
            txtAlmacenamiento.setText(String.valueOf(smartphone.getAlmacenamientoGb()));
            chkPantallaRota.setSelected(smartphone.isPantallaRota());
        } else if (equipo instanceof Notebook notebook) {
            txtRam.setText(String.valueOf(notebook.getRamGb()));
            cbTipoDisco.setValue(notebook.getTipoDisco());
        } else if (equipo instanceof Consola consola) {
            cbGeneracion.setValue(consola.getGeneracion());
            chkControles.setSelected(consola.isIncluyeControles());
        }

        btnGuardar.setText("Guardar cambios");
        mostrarInfo("Modifica los datos y presiona Guardar cambios.");
    }

    public Equipo getEquipoGuardado() {
        return equipoGuardado;
    }

    @FXML
    private void onGuardar() {
        try {
            Cliente cliente = obtenerCliente();
            Equipo equipo = crearDesdeFormulario(cliente);

            // Se validan las reglas de negocio antes de registrar un cliente nuevo,
            // para no dejar un cliente huérfano si el equipo es rechazado.
            if (enEdicion == null) {
                equipoRepository.validarRegistro(equipo);
            } else {
                equipo.setId(enEdicion.getId());
                equipoRepository.validarModificacion(equipo, enEdicion);
            }

            if (cliente.getId() == 0 && !clienteRepository.insertar(cliente)) {
                mostrarError("No se pudo registrar al cliente. Intenta nuevamente.");
                return;
            }

            boolean guardado = (enEdicion == null)
                    ? equipoRepository.registrar(equipo)
                    : equipoRepository.modificar(equipo, enEdicion);
            if (!guardado) {
                mostrarError("No se guardó ningún cambio en la base de datos. Intenta nuevamente.");
                return;
            }

            equipoGuardado = equipo;
            cerrar();

        } catch (ReglaNegocioException e) {
            mostrarError(e.getMessage());
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error en la base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        equipoGuardado = null;
        cerrar();
    }

    private Cliente obtenerCliente() throws SQLException, ReglaNegocioException {
        if (chkClienteNuevo.isSelected()) {
            Cliente nuevo = new Cliente(txtRut.getText(), txtNombreCliente.getText(), txtTelefono.getText());
            if (clienteRepository.existeRut(nuevo.getRut())) {
                throw new ReglaNegocioException(
                        "Ya existe un cliente con ese RUT. Selecciónalo en la lista de clientes registrados.");
            }
            return nuevo;
        }
        Cliente existente = cbCliente.getValue();
        if (existente == null) {
            throw new IllegalArgumentException("Selecciona un cliente registrado o registra uno nuevo.");
        }
        return existente;
    }

    private Equipo crearDesdeFormulario(Cliente cliente) {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de equipo.");
        }
        String numeroSerie = (enEdicion == null) ? txtNumeroSerie.getText() : enEdicion.getNumeroSerie();
        String marca = txtMarca.getText();
        String modelo = txtModelo.getText();
        int anio = leerEntero(txtAnio.getText(), "Año de lanzamiento: debe ser un número entero.");
        boolean enciende = chkEnciende.isSelected();

        Equipo equipo;
        if (Smartphone.TIPO.equals(tipo)) {
            equipo = new Smartphone(numeroSerie, marca, modelo, anio, enciende, cliente,
                    leerEntero(txtAlmacenamiento.getText(), "Almacenamiento: debe ser un número entero."),
                    chkPantallaRota.isSelected());
        } else if (Notebook.TIPO.equals(tipo)) {
            equipo = new Notebook(numeroSerie, marca, modelo, anio, enciende, cliente,
                    leerEntero(txtRam.getText(), "Memoria RAM: debe ser un número entero."),
                    cbTipoDisco.getValue());
        } else {
            equipo = new Consola(numeroSerie, marca, modelo, anio, enciende, cliente,
                    cbGeneracion.getValue(), chkControles.isSelected());
        }
        equipo.setEstado(enEdicion == null ? Equipo.ESTADO_INGRESADO : Equipo.idEstado(cbEstado.getValue()));
        return equipo;
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void cargarClientes() {
        try {
            cbCliente.setItems(FXCollections.observableArrayList(clienteRepository.obtenerTodos()));
        } catch (SQLException e) {
            mostrarError("Error al leer los clientes: " + e.getMessage());
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esSmartphone = Smartphone.TIPO.equals(cbTipo.getValue());
        boolean esNotebook = Notebook.TIPO.equals(cbTipo.getValue());
        boolean esConsola = Consola.TIPO.equals(cbTipo.getValue());

        txtAlmacenamiento.setDisable(!esSmartphone);
        chkPantallaRota.setDisable(!esSmartphone);
        txtRam.setDisable(!esNotebook);
        cbTipoDisco.setDisable(!esNotebook);
        cbGeneracion.setDisable(!esConsola);
        chkControles.setDisable(!esConsola);

        if (!esSmartphone) {
            txtAlmacenamiento.clear();
            chkPantallaRota.setSelected(false);
        }
        if (!esNotebook) {
            txtRam.clear();
            cbTipoDisco.setValue(null);
        }
        if (!esConsola) {
            cbGeneracion.setValue(null);
            chkControles.setSelected(false);
        }
    }

    private void actualizarCamposCliente() {
        boolean nuevo = chkClienteNuevo.isSelected();
        cbCliente.setDisable(nuevo);
        txtRut.setDisable(!nuevo);
        txtNombreCliente.setDisable(!nuevo);
        txtTelefono.setDisable(!nuevo);
    }

    private void cerrar() {
        ((Stage) btnGuardar.getScene().getWindow()).close();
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
