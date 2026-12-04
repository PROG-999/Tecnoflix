package cl.duoc.tecnofix.model;

import java.time.Year;
import java.util.List;
//Clase base abstracta de equipos con polimorfismo y sobrecarga de costos.
public abstract class Equipo {

    public static final int ANIO_MINIMO = 2010;
    public static final int ESTADO_INGRESADO = 1;
    public static final int ESTADO_EN_DIAGNOSTICO = 2;
    public static final int ESTADO_REPARADO = 3;
    public static final int ESTADO_ENTREGADO = 4;
    public static final List<String> ESTADOS = List.of("Ingresado", "En diagnóstico", "Reparado", "Entregado");

    private int id;
    private final String numeroSerie;
    private String marca;
    private String modelo;
    private int anioLanzamiento;
    private boolean enciende;
    private int estado = ESTADO_INGRESADO;
    private Cliente cliente;

    protected Equipo(String numeroSerie, String marca, String modelo, int anioLanzamiento,
                     boolean enciende, Cliente cliente) {
        this.numeroSerie = validarNumeroSerie(numeroSerie);
        setMarca(marca);
        setModelo(modelo);
        setAnioLanzamiento(anioLanzamiento);
        this.enciende = enciende;
        setCliente(cliente);
    }

    protected Equipo(int id, String numeroSerie, String marca, String modelo, int anioLanzamiento,
                     boolean enciende, Cliente cliente) {
        this(numeroSerie, marca, modelo, anioLanzamiento, enciende, cliente);
        setId(id);
    }

    protected abstract int getCantidadLetrasSerie();

    protected abstract int getCantidadDigitosSerie();

    protected abstract String getMensajeFormatoSerie();

    private String validarNumeroSerie(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El número de serie no puede estar vacío.");
        }
        String serie = valor.trim().toUpperCase();
        if (!serieValida(serie)) {
            throw new IllegalArgumentException(getMensajeFormatoSerie());
        }
        return serie;
    }

    private boolean serieValida(String serie) {
        int letras = getCantidadLetrasSerie();
        int digitos = getCantidadDigitosSerie();

        if (serie.length() != letras + digitos) {
            return false;
        }

        for (int i = 0; i < letras; i++) {
            char c = serie.charAt(i);
            if (c < 'A' || c > 'Z') {
                return false;
            }
        }

        for (int i = letras; i < serie.length(); i++) {
            char c = serie.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getNumeroSerie() {
        return numeroSerie;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca no puede estar vacía.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("El modelo no puede estar vacío.");
        }
        this.modelo = modelo.trim();
    }

    public int getAnioLanzamiento() {
        return anioLanzamiento;
    }

    public void setAnioLanzamiento(int anioLanzamiento) {
        int anioActual = Year.now().getValue();
        if (anioLanzamiento < ANIO_MINIMO || anioLanzamiento > anioActual) {
            throw new IllegalArgumentException(
                    "El año de lanzamiento debe estar entre " + ANIO_MINIMO + " y " + anioActual + ".");
        }
        this.anioLanzamiento = anioLanzamiento;
    }

    public boolean isEnciende() {
        return enciende;
    }

    public void setEnciende(boolean enciende) {
        this.enciende = enciende;
    }

    public int getEstado() {
        return estado;
    }

    public void setEstado(int estado) {
        if (estado < ESTADO_INGRESADO || estado > ESTADO_ENTREGADO) {
            throw new IllegalArgumentException("Selecciona un estado.");
        }
        this.estado = estado;
    }

    public String getNombreEstado() {
        return nombreEstado(estado);
    }

    public boolean estaEnDiagnostico() {
        return estado == ESTADO_EN_DIAGNOSTICO;
    }

    public boolean estaReparado() {
        return estado == ESTADO_REPARADO;
    }

    public static String nombreEstado(int numero) {
        return ESTADOS.get(numero - 1);
    }

    public static int idEstado(String nombre) {
        int posicion = ESTADOS.indexOf(nombre);
        if (posicion >= 0) {
            return posicion + 1;
        }
        throw new IllegalArgumentException("Selecciona un estado.");
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Selecciona un cliente o registra uno nuevo.");
        }
        this.cliente = cliente;
    }

    public abstract String getTipo();

    public abstract int getIdTipo();

    public abstract int getCapacidadMaxima();

    public abstract double calcularCostoReparacion();

    public double calcularCostoReparacion(double porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 100) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 100%.");
        }
        double base = calcularCostoReparacion();
        return base - (base * (porcentajeDescuento / 100.0));
    }
}
