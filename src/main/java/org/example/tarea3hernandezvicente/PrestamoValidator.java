package org.example.tarea3hernandezvicente;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Valida una solicitud de préstamo con el formato:
 * codigo_libro,rut_usuario,tipo_usuario,fecha_prestamo,fecha_devolucion
 *
 * Fase VERDE de TDD: implementación mínima para que las pruebas pasen.
 */
public class PrestamoValidator {

    private static final Pattern FORMATO_CODIGO = Pattern.compile("^[A-Z]{3}-\\d{4}$");
    private static final Pattern FORMATO_RUT = Pattern.compile("^\\d{2}\\.\\d{3}\\.\\d{3}-[0-9K]$");
    private static final Pattern FORMATO_FECHA = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");
    private static final Map<String, Integer> PLAZO_MAXIMO_DIAS =
            Map.of("estudiante", 7, "funcionario", 10, "docente", 14);

    private final Clock clock;
    private final Set<String> catalogo;

    /**
     * @param clock reloj usado como "fecha del sistema"; permite fijar la fecha en las pruebas
     */
    public PrestamoValidator(Clock clock) {
        this.clock = clock;
        this.catalogo = cargarCatalogo();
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
        if (campos.length != 5) {
            errores.add(new ErrorValidacion("cadena", "La cadena debe contener exactamente 5 campos"));
            return errores;
        }

        validarCodigo(campos[0]).ifPresent(errores::add);
        validarRut(campos[1]).ifPresent(errores::add);

        Optional<ErrorValidacion> errorTipo = validarTipo(campos[2]);
        errorTipo.ifPresent(errores::add);

        Optional<ErrorValidacion> errorPrestamo = validarFechaPrestamo(campos[3]);
        errorPrestamo.ifPresent(errores::add);

        // Si el tipo o la fecha de préstamo son inválidos, la devolución solo se valida en formato
        boolean dependenciasValidas = errorTipo.isEmpty() && errorPrestamo.isEmpty();
        validarFechaDevolucion(campos[2], campos[3], campos[4], dependenciasValidas)
                .ifPresent(errores::add);

        return errores;
    }

    private Optional<ErrorValidacion> validarCodigo(String codigo) {
        if (!FORMATO_CODIGO.matcher(codigo).matches()) {
            return Optional.of(new ErrorValidacion("codigo_libro", "Formato de código no válido"));
        }
        if (!catalogo.contains(codigo)) {
            return Optional.of(new ErrorValidacion("codigo_libro", "Código no encontrado en el catálogo"));
        }
        return Optional.empty();
    }

    private Optional<ErrorValidacion> validarRut(String rut) {
        if (!FORMATO_RUT.matcher(rut).matches()) {
            return Optional.of(new ErrorValidacion("rut_usuario", "Formato de RUT no válido"));
        }
        String cuerpo = rut.substring(0, rut.length() - 2).replace(".", "");
        if (calcularDigitoVerificador(cuerpo) != rut.charAt(rut.length() - 1)) {
            return Optional.of(new ErrorValidacion("rut_usuario", "Dígito verificador incorrecto"));
        }
        return Optional.empty();
    }

    /** Módulo 11: multiplica los dígitos (de derecha a izquierda) por 2,3,4,5,6,7,2,3... */
    private char calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }
        int resultado = 11 - (suma % 11);
        if (resultado == 11) {
            return '0';
        }
        return resultado == 10 ? 'K' : (char) ('0' + resultado);
    }

    private Optional<ErrorValidacion> validarTipo(String tipo) {
        if (!PLAZO_MAXIMO_DIAS.containsKey(tipo)) {
            return Optional.of(new ErrorValidacion("tipo_usuario", "Tipo de usuario no válido"));
        }
        return Optional.empty();
    }

    private Optional<ErrorValidacion> validarFechaPrestamo(String texto) {
        Optional<LocalDate> fecha = parsearFecha(texto);
        if (fecha.isEmpty()) {
            return Optional.of(new ErrorValidacion("fecha_prestamo", "Formato de fecha no válido"));
        }
        if (fecha.get().isAfter(LocalDate.now(clock))) {
            return Optional.of(new ErrorValidacion("fecha_prestamo",
                    "La fecha de préstamo no puede ser posterior a la fecha actual"));
        }
        return Optional.empty();
    }

    private Optional<ErrorValidacion> validarFechaDevolucion(String tipo, String prestamo,
                                                             String devolucion, boolean validarReglas) {
        Optional<LocalDate> fechaDevolucion = parsearFecha(devolucion);
        if (fechaDevolucion.isEmpty()) {
            return Optional.of(new ErrorValidacion("fecha_devolucion", "Formato de fecha no válido"));
        }
        if (!validarReglas) {
            return Optional.empty();
        }
        long dias = ChronoUnit.DAYS.between(parsearFecha(prestamo).orElseThrow(), fechaDevolucion.get());
        if (dias <= 0) {
            return Optional.of(new ErrorValidacion("fecha_devolucion",
                    "La fecha de devolución debe ser posterior a la fecha de préstamo"));
        }
        if (dias > PLAZO_MAXIMO_DIAS.get(tipo)) {
            return Optional.of(new ErrorValidacion("fecha_devolucion",
                    "El plazo excede el máximo permitido para el tipo de usuario"));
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

    /** Lee los códigos de libros.csv (columna "codigo") desde src/main/resources. */
    private Set<String> cargarCatalogo() {
        Set<String> codigos = new HashSet<>();
        try (InputStream in = getClass().getResourceAsStream("/libros.csv")) {
            if (in == null) {
                throw new IllegalStateException("No se encontró libros.csv en el classpath");
            }
            BufferedReader lector = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            lector.readLine(); // encabezado
            String linea;
            while ((linea = lector.readLine()) != null) {
                codigos.add(linea.split(",", 2)[0].trim());
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return codigos;
    }
}
