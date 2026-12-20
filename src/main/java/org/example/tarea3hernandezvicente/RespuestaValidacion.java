package org.example.tarea3hernandezvicente;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * Respuesta del endpoint. Los campos nulos no se incluyen en el JSON:
 * - válida: valido, mensaje, timestamp
 * - con errores: valido, errores, timestamp
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record RespuestaValidacion(boolean valido,
                                  String mensaje,
                                  List<ErrorValidacion> errores,
                                  String timestamp) {

    public static RespuestaValidacion exitosa(String timestamp) {
        return new RespuestaValidacion(true, "Préstamo validado correctamente", null, timestamp);
    }

    public static RespuestaValidacion fallida(List<ErrorValidacion> errores, String timestamp) {
        return new RespuestaValidacion(false, null, errores, timestamp);
    }
}
