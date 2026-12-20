package org.example.tarea3hernandezvicente;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

/**
 * Catálogo de libros cargado desde libros.csv (src/main/resources).
 */
class CatalogoLibros {

    private static final String ARCHIVO = "/libros.csv";

    private final Set<String> codigos = new HashSet<>();

    CatalogoLibros() {
        try (InputStream in = getClass().getResourceAsStream(ARCHIVO)) {
            if (in == null) {
                throw new IllegalStateException("No se encontró libros.csv en el classpath");
            }
            try (BufferedReader lector = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                lector.lines()
                        .skip(1) // omitir encabezado: codigo,titulo
                        .map(linea -> linea.split(",", 2)[0].trim())
                        .filter(codigo -> !codigo.isEmpty())
                        .forEach(codigos::add);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    boolean contiene(String codigo) {
        return codigos.contains(codigo);
    }
}
