package org.example.tarea3hernandezvicente;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Valida una solicitud de préstamo con el formato:
 * codigo_libro,rut_usuario,tipo_usuario,fecha_prestamo,fecha_devolucion
 */
public class PrestamoValidator {

    private static final int CANTIDAD_CAMPOS = 5;
    private static final Pattern FORMATO_CODIGO = Pattern.compile("^[A-Z]{3}-\\d{4}$");
    private static final Pattern FORMATO_FECHA = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");
    private static final Map<String, Integer> PLAZO_MAXIMO_DIAS =
            Map.of("estudiante", 7, "funcionario", 10, "docente", 14);

    private final Clock clock;
    private final CatalogoLibros catalogo = new CatalogoLibros();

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
        List<ErrorValidacion> errores = new ArrayList<>();

        String[] campos = cadena == null ? new String[0] : cadena.split(",", -1);
        if (campos.length != CANTIDAD_CAMPOS) {
            errores.add(new ErrorValidacion("cadena", Mensajes.CADENA_CAMPOS));
            return errores;
        }

        String codigo = campos[0];
        String rut = campos[1];
        String tipo = campos[2];
        Optional<LocalDate> fechaPrestamo = parsearFecha(campos[3]);
        Optional<LocalDate> fechaDevolucion = parsearFecha(campos[4]);

        validarCodigo(codigo).ifPresent(errores::add);
        validarRut(rut).ifPresent(errores::add);

        Optional<ErrorValidacion> errorTipo = validarTipo(tipo);
        errorTipo.ifPresent(errores::add);

        Optional<ErrorValidacion> errorPrestamo = validarFechaPrestamo(fechaPrestamo);
        errorPrestamo.ifPresent(errores::add);

        // Si el tipo o la fecha de préstamo son inválidos, la devolución solo se valida en formato
        Optional<ErrorValidacion> errorDevolucion = fechaDevolucion.isEmpty()
                ? Optional.of(new ErrorValidacion("fecha_devolucion", Mensajes.FECHA_FORMATO))
                : errorTipo.isEmpty() && errorPrestamo.isEmpty()
                        ? validarPlazo(tipo, fechaPrestamo.orElseThrow(), fechaDevolucion.get())
                        : Optional.empty();
        errorDevolucion.ifPresent(errores::add);

        return errores;
    }

    private Optional<ErrorValidacion> validarCodigo(String codigo) {
        if (!FORMATO_CODIGO.matcher(codigo).matches()) {
            return Optional.of(new ErrorValidacion("codigo_libro", Mensajes.CODIGO_FORMATO));
        }
        if (!catalogo.contiene(codigo)) {
            return Optional.of(new ErrorValidacion("codigo_libro", Mensajes.CODIGO_NO_ENCONTRADO));
        }
        return Optional.empty();
    }

    private Optional<ErrorValidacion> validarRut(String rut) {
        if (!ValidadorRut.tieneFormatoValido(rut)) {
            return Optional.of(new ErrorValidacion("rut_usuario", Mensajes.RUT_FORMATO));
        }
        if (!ValidadorRut.tieneDigitoVerificadorCorrecto(rut)) {
            return Optional.of(new ErrorValidacion("rut_usuario", Mensajes.RUT_DIGITO));
        }
        return Optional.empty();
    }

    private Optional<ErrorValidacion> validarTipo(String tipo) {
        if (!PLAZO_MAXIMO_DIAS.containsKey(tipo)) {
            return Optional.of(new ErrorValidacion("tipo_usuario", Mensajes.TIPO_USUARIO));
        }
        return Optional.empty();
    }

    private Optional<ErrorValidacion> validarFechaPrestamo(Optional<LocalDate> fecha) {
        if (fecha.isEmpty()) {
            return Optional.of(new ErrorValidacion("fecha_prestamo", Mensajes.FECHA_FORMATO));
        }
        if (fecha.get().isAfter(LocalDate.now(clock))) {
            return Optional.of(new ErrorValidacion("fecha_prestamo", Mensajes.PRESTAMO_POSTERIOR));
        }
        return Optional.empty();
    }

    private Optional<ErrorValidacion> validarPlazo(String tipo, LocalDate prestamo, LocalDate devolucion) {
        long dias = ChronoUnit.DAYS.between(prestamo, devolucion);
        if (dias <= 0) {
            return Optional.of(new ErrorValidacion("fecha_devolucion", Mensajes.DEVOLUCION_ANTERIOR));
        }
        if (dias > PLAZO_MAXIMO_DIAS.get(tipo)) {
            return Optional.of(new ErrorValidacion("fecha_devolucion", Mensajes.PLAZO_EXCEDIDO));
        }
        return Optional.empty();
    }

    private Optional<LocalDate> parsearFecha(String texto) {
        if (!FORMATO_FECHA.matcher(texto).matches()) {
            return Optional.empty();
        }
        try {
            return Optional.of(LocalDate.parse(texto));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }
}
