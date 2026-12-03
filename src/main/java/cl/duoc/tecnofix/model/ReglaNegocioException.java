package cl.duoc.tecnofix.model;

/**
 * Se lanza cuando un registro o una modificación incumple una regla de negocio del taller
 * (número de serie repetido, máximo de equipos por cliente o capacidad máxima por tipo).
 */
public class ReglaNegocioException extends Exception {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
