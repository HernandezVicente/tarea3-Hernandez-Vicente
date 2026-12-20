package org.example.tarea3hernandezvicente;

/**
 * Mensajes de error obligatorios del enunciado (deben ser exactos, con tildes y mayúsculas).
 */
final class Mensajes {

    static final String CODIGO_FORMATO = "Formato de código no válido";
    static final String CODIGO_NO_ENCONTRADO = "Código no encontrado en el catálogo";
    static final String RUT_FORMATO = "Formato de RUT no válido";
    static final String RUT_DIGITO = "Dígito verificador incorrecto";
    static final String TIPO_USUARIO = "Tipo de usuario no válido";
    static final String FECHA_FORMATO = "Formato de fecha no válido";
    static final String PRESTAMO_POSTERIOR = "La fecha de préstamo no puede ser posterior a la fecha actual";
    static final String DEVOLUCION_ANTERIOR = "La fecha de devolución debe ser posterior a la fecha de préstamo";
    static final String PLAZO_EXCEDIDO = "El plazo excede el máximo permitido para el tipo de usuario";
    static final String CADENA_CAMPOS = "La cadena debe contener exactamente 5 campos";

    private Mensajes() {
    }
}
