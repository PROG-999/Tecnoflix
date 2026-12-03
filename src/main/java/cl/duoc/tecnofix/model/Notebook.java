package cl.duoc.tecnofix.model;

import java.util.List;


public class Notebook extends Equipo implements Respaldable {

    public static final String TIPO = "Notebook";
    public static final int ID_TIPO = 2;
    public static final int CAPACIDAD_MAXIMA = 6;
    public static final String HDD = "HDD";
    public static final String SSD = "SSD";
    public static final List<String> TIPOS_DISCO = List.of(HDD, SSD);
    private static final double COSTO_BASE = 35000;
    private static final double DESCUENTO_SSD = 5000;

    private int ramGb;
    private String tipoDisco;

    public Notebook(String numeroSerie, String marca, String modelo, int anioLanzamiento,
                    boolean enciende, Cliente cliente, int ramGb, String tipoDisco) {
        super(numeroSerie, marca, modelo, anioLanzamiento, enciende, cliente);
        setRamGb(ramGb);
        setTipoDisco(tipoDisco);
    }

    public Notebook(int id, String numeroSerie, String marca, String modelo, int anioLanzamiento,
                    boolean enciende, Cliente cliente, int ramGb, String tipoDisco) {
        super(id, numeroSerie, marca, modelo, anioLanzamiento, enciende, cliente);
        setRamGb(ramGb);
        setTipoDisco(tipoDisco);
    }

    public int getRamGb() {
        return ramGb;
    }

    public void setRamGb(int ramGb) {
        if (ramGb < 4 || ramGb > 64) {
            throw new IllegalArgumentException("La memoria RAM debe estar entre 4 y 64 GB.");
        }
        this.ramGb = ramGb;
    }

    public String getTipoDisco() {
        return tipoDisco;
    }

    public void setTipoDisco(String tipoDisco) {
        if (!HDD.equals(tipoDisco) && !SSD.equals(tipoDisco)) {
            throw new IllegalArgumentException("Selecciona el tipo de disco (HDD o SSD).");
        }
        this.tipoDisco = tipoDisco;
    }

    @Override
    public boolean requiereRespaldoDatos() {
        return true;
    }

    @Override
    protected int getCantidadLetrasSerie() {
        return 2;
    }

    @Override
    protected int getCantidadDigitosSerie() {
        return 4;
    }

    @Override
    protected String getMensajeFormatoSerie() {
        return "El número de serie de un notebook debe tener 2 letras y 4 dígitos (ej: NB9876).";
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
        if (SSD.equals(tipoDisco)) {
            costo -= DESCUENTO_SSD;
        }
        return costo;
    }
}
