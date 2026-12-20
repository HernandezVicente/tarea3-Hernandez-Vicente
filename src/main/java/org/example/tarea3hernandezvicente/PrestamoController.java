package org.example.tarea3hernandezvicente;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Endpoint: POST /api/prestamos/validar
 * Recibe la cadena de la solicitud y responde con el resultado de aplicar las 5 reglas.
 */
@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    private final PrestamoValidator validator;
    private final Clock clock;

    public PrestamoController(PrestamoValidator validator, Clock clock) {
        this.validator = validator;
        this.clock = clock;
    }

    @PostMapping("/validar")
    public ResponseEntity<RespuestaValidacion> validar(@RequestBody SolicitudPrestamo solicitud) {
        String timestamp = Instant.now(clock).truncatedTo(ChronoUnit.SECONDS).toString();
        List<ErrorValidacion> errores = validator.validar(solicitud.cadena());

        if (errores.isEmpty()) {
            return ResponseEntity.ok(RespuestaValidacion.exitosa(timestamp));
        }

        RespuestaValidacion respuesta = RespuestaValidacion.fallida(errores, timestamp);
        // Cadena sin exactamente 5 campos -> HTTP 400; cualquier otro error de validación -> HTTP 200
        boolean cadenaInvalida = errores.stream().anyMatch(e -> "cadena".equals(e.campo()));
        return cadenaInvalida
                ? ResponseEntity.status(HttpStatus.BAD_REQUEST).body(respuesta)
                : ResponseEntity.ok(respuesta);
    }
}
