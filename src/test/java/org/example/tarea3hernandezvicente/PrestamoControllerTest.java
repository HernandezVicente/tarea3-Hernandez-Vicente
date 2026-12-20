package org.example.tarea3hernandezvicente;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas del endpoint POST /api/prestamos/validar (se prueba el controller directamente).
 */
class PrestamoControllerTest {

    private PrestamoController controller;

    @BeforeEach
    void setUp() {
        // "Hoy" fijo: 2026-12-19
        Clock clock = Clock.fixed(Instant.parse("2026-12-19T12:00:00Z"), ZoneId.of("America/Santiago"));
        controller = new PrestamoController(new PrestamoValidator(clock), clock);
    }

    /** Solicitud válida: HTTP 200, valido=true, mensaje de éxito y sin lista de errores. */
    @Test
    void solicitudValida_devuelveHttp200ConMensajeDeExito() {
        ResponseEntity<RespuestaValidacion> respuesta = controller.validar(
                new SolicitudPrestamo("INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17"));

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertTrue(respuesta.getBody().valido());
        assertEquals("Préstamo validado correctamente", respuesta.getBody().mensaje());
        assertNull(respuesta.getBody().errores());
        assertNotNull(respuesta.getBody().timestamp());
    }

    /** Solicitud con errores de campo: HTTP 200, valido=false y todos los errores en orden de la cadena. */
    @Test
    void solicitudConErrores_devuelveHttp200ConTodosLosErrores() {
        ResponseEntity<RespuestaValidacion> respuesta = controller.validar(
                new SolicitudPrestamo("INF-0042,20.345.678-5,estudiante,2026-11-10,2026-11-20"));

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertFalse(respuesta.getBody().valido());
        assertEquals(List.of(
                new ErrorValidacion("rut_usuario", "Dígito verificador incorrecto"),
                new ErrorValidacion("fecha_devolucion",
                        "El plazo excede el máximo permitido para el tipo de usuario")),
                respuesta.getBody().errores());
    }

    /** Cadena con menos de 5 campos: HTTP 400 y un único error de campo "cadena". */
    @Test
    void cadenaSinCincoCampos_devuelveHttp400() {
        ResponseEntity<RespuestaValidacion> respuesta = controller.validar(
                new SolicitudPrestamo("INF-0042,20.345.678-6,estudiante,2026-11-10"));

        assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
        assertFalse(respuesta.getBody().valido());
        assertEquals(List.of(new ErrorValidacion("cadena",
                "La cadena debe contener exactamente 5 campos")), respuesta.getBody().errores());
    }
}
