package org.example.tarea3hernandezvicente;

import java.util.regex.Pattern;

/**
 * Validaciones de un RUT chileno con formato XX.XXX.XXX-X.
 */
final class ValidadorRut {

    private static final Pattern FORMATO = Pattern.compile("^\\d{2}\\.\\d{3}\\.\\d{3}-[0-9K]$");

    private ValidadorRut() {
    }

    /** Indica si el texto cumple el formato XX.XXX.XXX-X (dígito verificador numérico o K). */
    static boolean tieneFormatoValido(String rut) {
        return FORMATO.matcher(rut).matches();
    }

    /** Indica si el dígito verificador coincide con el calculado por módulo 11. Requiere formato válido. */
    static boolean tieneDigitoVerificadorCorrecto(String rut) {
        String cuerpo = rut.substring(0, rut.length() - 2).replace(".", "");
        char digito = rut.charAt(rut.length() - 1);
        return calcularDigitoVerificador(cuerpo) == digito;
    }

    /** Módulo 11: multiplica los dígitos (de derecha a izquierda) por 2,3,4,5,6,7,2,3... */
    private static char calcularDigitoVerificador(String cuerpo) {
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
}
