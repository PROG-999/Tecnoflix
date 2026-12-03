package cl.duoc.tecnofix.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Cliente {

    public static final int MAX_EQUIPOS = 2;
    private int id;
    private String rut;
    private String nombreCompleto;
    private String telefono;
    private final List<Equipo> equipos = new ArrayList<>();

    public Cliente(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public Cliente(int id, String rut, String nombreCompleto, String telefono) {
        setId(id);
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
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

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT no puede estar vacío.");
        }
        String normalizado = rut.trim().toUpperCase();
        if (!rutValido(normalizado)) {
            throw new IllegalArgumentException(
                    "El RUT no es válido. Usa el formato 12345678-5 (sin puntos, con guion y dígito verificador).");
        }
        this.rut = normalizado;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }
        String tel = telefono.trim();
        if (!tel.matches("[0-9]{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }
        this.telefono = tel;
    }

    public List<Equipo> getEquipos() {
        return Collections.unmodifiableList(equipos);
    }

    public void agregarEquipo(Equipo equipo) {
        if (equipo == null) {
            throw new IllegalArgumentException("El equipo no puede ser nulo.");
        }
        if (equipos.size() >= MAX_EQUIPOS) {
            throw new IllegalArgumentException("Un cliente no puede tener más de " + MAX_EQUIPOS + " equipos.");
        }
        if (!equipos.contains(equipo)) {
            equipos.add(equipo);
        }
    }

    public boolean eliminarEquipo(Equipo equipo) {
        return equipos.remove(equipo);
    }

    public int cantidadEquipos() {
        return equipos.size();
    }

    /**
     * Recorre la colección de equipos del cliente y suma el costo estimado de cada uno.
     * Cada equipo aplica su propia regla (polimorfismo sobre subtipos distintos).
     */
    public double calcularCostoTotalEquipos() {
        double total = 0;
        for (Equipo equipo : equipos) {
            total += equipo.calcularCostoReparacion();
        }
        return total;
    }

    private static boolean rutValido(String rut) {

        String[] partes = rut.split("-");
        if (partes.length != 2) {
            return false;
        }
        String cuerpoTexto = partes[0];
        String dv = partes[1];

        if (cuerpoTexto.length() < 7 || cuerpoTexto.length() > 8 || dv.length() != 1
                || cuerpoTexto.length() + 1 + dv.length() != rut.length()) {
            return false;
        }

        int cuerpo;
        try {
            cuerpo = Integer.parseInt(cuerpoTexto);
        } catch (NumberFormatException e) {
            return false;
        }

        if (String.valueOf(cuerpo).length() != cuerpoTexto.length()) {
            return false;
        }

        int suma = 0;
        int multiplicador = 2;
        while (cuerpo > 0) {
            int digito = cuerpo % 10;
            suma = suma + digito * multiplicador;
            multiplicador++;
            if (multiplicador > 7) {
                multiplicador = 2;
            }
            cuerpo = cuerpo / 10;
        }

        int resto = 11 - (suma % 11);
        String dvEsperado;
        if (resto == 11) {
            dvEsperado = "0";
        } else if (resto == 10) {
            dvEsperado = "K";
        } else {
            dvEsperado = String.valueOf(resto);
        }

        return dv.equals(dvEsperado);
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
