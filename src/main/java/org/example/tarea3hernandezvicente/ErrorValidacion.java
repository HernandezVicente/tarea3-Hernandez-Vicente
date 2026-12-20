package org.example.tarea3hernandezvicente;

/**
 * Error de validación de un campo de la solicitud de préstamo.
 *
 * @param campo   nombre del campo que falló (por ejemplo "rut_usuario")
 * @param mensaje mensaje de error obligatorio del enunciado
 */
public record ErrorValidacion(String campo, String mensaje) {
}
