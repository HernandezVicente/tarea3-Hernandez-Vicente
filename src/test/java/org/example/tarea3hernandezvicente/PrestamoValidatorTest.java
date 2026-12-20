package org.example.tarea3hernandezvicente;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias de PrestamoValidator (fase ROJO de TDD).
 *
 * Qué se prueba:
 *   El método validar(cadena) recibe una solicitud de préstamo con 5 campos separados por coma:
 *       codigo_libro,rut_usuario,tipo_usuario,fecha_prestamo,fecha_devolucion
 *   y devuelve una lista de errores (ErrorValidacion = campo + mensaje).
 *
 * Cómo leer el resultado:
 *   - Lista VACÍA        -> la solicitud es válida.
 *   - Lista con errores  -> cada elemento indica qué campo falló y por qué.
 *
 * Por qué fallan ahora:
 *   PrestamoValidator todavía no tiene lógica (lanza UnsupportedOperationException).
 *   Eso es lo esperado en la fase Rojo.
 */
class PrestamoValidatorTest {

    private PrestamoValidator validator;

    /**
     * Se ejecuta antes de CADA test y crea un validador nuevo.
     * Se fija la fecha "de hoy" en 2026-12-19 para que los resultados no cambien
     * según el día en que se corran las pruebas (importante para la regla
     * "la fecha de préstamo no puede ser posterior a hoy").
     */
    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-19T12:00:00Z"), ZoneId.of("America/Santiago"));
        validator = new PrestamoValidator(clock);
    }

    /**
     * CASO VÁLIDO.
     * Datos: libro INF-0042 (existe en libros.csv), RUT correcto, usuario estudiante,
     *        préstamo 2026-11-10 y devolución 2026-11-17 (7 días = el máximo para estudiantes).
     * Esperado: ningún error, es decir, la lista llega vacía.
     */
    @Test
    void solicitudValida_noDevuelveErrores() {
        List<ErrorValidacion> errores =
                validator.validar("INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17");

        assertTrue(errores.isEmpty());
    }

    /**
     * CASO INVÁLIDO - Regla 2 (rut_usuario), dígito verificador.
     * Datos: igual que la solicitud válida, pero el RUT termina en -5 en vez de -6
     *        (el dígito verificador correcto de 20.345.678 es 6).
     * Esperado: UN solo error, del campo rut_usuario, con el mensaje exacto del enunciado.
     */
    @Test
    void digitoVerificadorIncorrecto_devuelveErrorEnRut() {
        List<ErrorValidacion> errores =
                validator.validar("INF-0042,20.345.678-5,estudiante,2026-11-10,2026-11-17");

        // Debe haber exactamente un error (los demás campos están bien)
        assertEquals(1, errores.size());
        // Ese error debe indicar el campo y el mensaje correctos
        assertEquals(new ErrorValidacion("rut_usuario", "Dígito verificador incorrecto"),
                errores.get(0));
    }

    /**
     * CASO INVÁLIDO - Regla 5 (fecha_devolucion), plazo excedido. (Obligatorio en el enunciado)
     * Datos: estudiante con préstamo 2026-11-10 y devolución 2026-11-18 = 8 días.
     *        El máximo para estudiantes es 7 días (funcionario 10, docente 14).
     * Esperado: UN solo error, del campo fecha_devolucion, con el mensaje de plazo excedido.
     */
    @Test
    void plazoExcedidoEstudiante_devuelveErrorEnFechaDevolucion() {
        List<ErrorValidacion> errores =
                validator.validar("INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-18");

        // List.of(...) compara el tamaño, el contenido y el orden de la lista completa
        assertEquals(List.of(new ErrorValidacion("fecha_devolucion",
                "El plazo excede el máximo permitido para el tipo de usuario")), errores);
    }
}
