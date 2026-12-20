package org.example.tarea3hernandezvicente;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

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
     * CP-01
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
     * CP-02
     * CASO VÁLIDO - RUT con dígito verificador 0.
     */
    @Test
    void solicitudValidaConDigitoVerificadorCeroDelRutCorrecto_noDevuelveErrores() {
        List<ErrorValidacion> errores =
                validator.validar("HIS-0500,19.876.543-0,docente,2026-10-01,2026-10-10");

        assertTrue(errores.isEmpty());
    }

    /**
     * CP-03
     * CASO VÁLIDO - Devolución en plazo mínimo (1 día).
     */
    @Test
    void solicitudValidaDevolucionDePlazoMinimo_noDevuelveErrores() {
        List<ErrorValidacion> errores =
                validator.validar("INF-0001,20.345.678-6,estudiante,2026-12-18,2026-12-19");

        assertTrue(errores.isEmpty());
    }


    /**
     * CP-04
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
     * CP-05
     * CASO INVÁLIDO - Fecha de préstamo posterior a la fecha actual (2026-12-19).
     */
    @Test
    void fechaPrestamoPosteriorAActual_devuelveErrorEnFechaPrestamo() {
        List<ErrorValidacion> errores =
                validator.validar("INF-0042,20.345.678-6,estudiante,2027-01-15,2027-01-20");

        assertEquals(List.of(new ErrorValidacion("fecha_prestamo",
                "La fecha de préstamo no puede ser posterior a la fecha actual")), errores);
    }



    /**
     * CP-06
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

    /**
     * CP-07
     * CASO INVÁLIDO - Regla 1 (codigo_libro), código que no está en el catálogo.
     * Datos: INF-9999 tiene el formato correcto (3 letras + guion + 4 dígitos),
     *        pero no existe en libros.csv. El resto de los campos está bien.
     * Esperado: UN solo error, del campo codigo_libro, con el mensaje de código no encontrado.
     */
    @Test
    void codigoLibroNoExisteEnCatalogo_devuelveErrorEnCodigoLibro() {
        List<ErrorValidacion> errores =
                validator.validar("INF-9999,20.345.678-6,estudiante,2026-11-10,2026-11-17");

        assertEquals(List.of(new ErrorValidacion("codigo_libro",
                "Código no encontrado en el catálogo")), errores);
    }

    /**
     * CP-08
     * CASO INVÁLIDO - Regla 3 (tipo_usuario), tipo que no está en la lista.
     * Datos: "profesor" no es un tipo aceptado (solo estudiante, docente o funcionario).
     *        Como el tipo es inválido, fecha_devolucion solo se revisa en formato,
     *        por eso no aparece un error de plazo.
     * Esperado: UN solo error, del campo tipo_usuario, con el mensaje de tipo no válido.
     */
    @Test
    void tipoUsuarioNoValido_devuelveErrorEnTipoUsuario() {
        List<ErrorValidacion> errores =
                validator.validar("INF-0042,20.345.678-6,profesor,2026-11-10,2026-11-17");

        assertEquals(List.of(new ErrorValidacion("tipo_usuario",
                "Tipo de usuario no válido")), errores);
    }
}
