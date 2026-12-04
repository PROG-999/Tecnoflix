package cl.duoc.tecnofix.model;

/**
 * Se lanza cuando un registro o una modificación incumple una regla de negocio del taller
 * (número de serie repetido, máximo de equipos por cliente o capacidad máxima por tipo).
 */
public class ReglaNegocioException extends Exception {
// Centraliza la logica de negocio y valida reglas R2 (limite por cliente), R3 (capacidad) y serie unica
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
