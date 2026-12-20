package org.example.tarea3hernandezvicente;

import java.time.Clock;
import java.util.List;

/**
 * Valida una solicitud de préstamo con el formato:
 * codigo_libro,rut_usuario,tipo_usuario,fecha_prestamo,fecha_devolucion
 *
 * ESQUELETO (fase Rojo de TDD): aún no tiene implementación.
 */
public class PrestamoValidator {

    private final Clock clock;

    /**
     * @param clock reloj usado como "fecha del sistema"; permite fijar la fecha en las pruebas
     */
    public PrestamoValidator(Clock clock) {
        this.clock = clock;
    }

    /**
     * Valida la cadena de la solicitud.
     *
     * @param cadena solicitud con 5 campos separados por coma
     * @return lista de errores en el orden de la cadena; vacía si la solicitud es válida
     */
    public List<ErrorValidacion> validar(String cadena) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
