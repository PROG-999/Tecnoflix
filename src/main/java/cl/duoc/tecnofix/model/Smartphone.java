package cl.duoc.tecnofix.model;


public class Smartphone extends Equipo implements Respaldable {

    public static final String TIPO = "Smartphone";
    public static final int ID_TIPO = 1;
    public static final int CAPACIDAD_MAXIMA = 10;
    private static final double COSTO_BASE = 25000;
    private static final double RECARGO_PANTALLA = 30000;

    private int almacenamientoGb;
    private boolean pantallaRota;

    public Smartphone(String numeroSerie, String marca, String modelo, int anioLanzamiento,
                      boolean enciende, Cliente cliente, int almacenamientoGb, boolean pantallaRota) {
        super(numeroSerie, marca, modelo, anioLanzamiento, enciende, cliente);
        setAlmacenamientoGb(almacenamientoGb);
        this.pantallaRota = pantallaRota;
    }

    public Smartphone(int id, String numeroSerie, String marca, String modelo, int anioLanzamiento,
                      boolean enciende, Cliente cliente, int almacenamientoGb, boolean pantallaRota) {
        super(id, numeroSerie, marca, modelo, anioLanzamiento, enciende, cliente);
        setAlmacenamientoGb(almacenamientoGb);
        this.pantallaRota = pantallaRota;
    }

    public int getAlmacenamientoGb() {
        return almacenamientoGb;
    }

    public void setAlmacenamientoGb(int almacenamientoGb) {
        if (almacenamientoGb < 32 || almacenamientoGb > 1024) {
            throw new IllegalArgumentException("El almacenamiento debe estar entre 32 y 1024 GB.");
        }
        this.almacenamientoGb = almacenamientoGb;
    }

    public boolean isPantallaRota() {
        return pantallaRota;
    }

    public void setPantallaRota(boolean pantallaRota) {
        this.pantallaRota = pantallaRota;
    }

    @Override
    public boolean requiereRespaldoDatos() {
        return pantallaRota || !isEnciende();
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
        return "El número de serie de un smartphone debe tener 4 letras y 2 dígitos (ej: SMRT01).";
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
        if (pantallaRota) {
            costo += RECARGO_PANTALLA;
        }
        return costo;
    }
}
