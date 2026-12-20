package org.example.tarea3hernandezvicente;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Define los beans compartidos: el reloj del sistema y el validador de préstamos.
 */
@Configuration
public class ConfiguracionApp {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public PrestamoValidator prestamoValidator(Clock clock) {
        return new PrestamoValidator(clock);
    }
}
