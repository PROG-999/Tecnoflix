package cl.duoc.tecnofix.model;

import java.util.List;

public class Consola extends Equipo {

    public static final String TIPO = "Consola";
    public static final int ID_TIPO = 3;
    public static final int CAPACIDAD_MAXIMA = 5;
    public static final String GENERACION_ANTERIOR = "Anterior";
    public static final String GENERACION_ACTUAL = "Actual";
    public static final List<String> GENERACIONES = List.of(GENERACION_ANTERIOR, GENERACION_ACTUAL);
    private static final double COSTO_BASE = 30000;
    private static final double RECARGO_ACTUAL = 8000;

    private String generacion;
    private boolean incluyeControles;

    public Consola(String numeroSerie, String marca, String modelo, int anioLanzamiento,
                   boolean enciende, Cliente cliente, String generacion, boolean incluyeControles) {
        super(numeroSerie, marca, modelo, anioLanzamiento, enciende, cliente);
        setGeneracion(generacion);
        this.incluyeControles = incluyeControles;
    }

    public Consola(int id, String numeroSerie, String marca, String modelo, int anioLanzamiento,
                   boolean enciende, Cliente cliente, String generacion, boolean incluyeControles) {
        super(id, numeroSerie, marca, modelo, anioLanzamiento, enciende, cliente);
        setGeneracion(generacion);
        this.incluyeControles = incluyeControles;
    }

    public String getGeneracion() {
        return generacion;
    }

    public void setGeneracion(String generacion) {
        if (!GENERACION_ANTERIOR.equals(generacion) && !GENERACION_ACTUAL.equals(generacion)) {
            throw new IllegalArgumentException("Selecciona la generación (anterior o actual).");
        }
        this.generacion = generacion;
    }

    public boolean isIncluyeControles() {
        return incluyeControles;
    }

    public void setIncluyeControles(boolean incluyeControles) {
        this.incluyeControles = incluyeControles;
    }

    @Override
    protected int getCantidadLetrasSerie() {
        return 4;
    }

    @Override
    protected int getCantidadDigitosSerie() {
        return 2;
    }

    @Override
    protected String getMensajeFormatoSerie() {
        return "El número de serie de una consola debe tener 4 letras y 2 dígitos (ej: CONS07).";
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int getIdTipo() {
        return ID_TIPO;
    }

    @Override
    public int getCapacidadMaxima() {
        return CAPACIDAD_MAXIMA;
    }

    @Override
    public double calcularCostoReparacion() {
        double costo = COSTO_BASE;
        if (GENERACION_ACTUAL.equals(generacion)) {
            costo += RECARGO_ACTUAL;
        }
        return costo;
    }
}
