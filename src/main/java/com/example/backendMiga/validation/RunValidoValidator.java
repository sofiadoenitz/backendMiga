package com.example.backendMiga.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class RunValidoValidator implements ConstraintValidator<RunValido, String> {
 @Override
    public boolean isValid(String run, ConstraintValidatorContext context) {
        // Si viene vacío, que lo rechace @NotBlank (así no se duplican mensajes).
        if (run == null || run.isBlank()) {
            return true;
        }
        return esRunValido(run);
    }

    /**
     * Ej: "19011022K" -> cuerpo 19011022, dígito verificador K.
     * Largo entre 7 y 9 caracteres, sin puntos ni guion.
     */
    public static boolean esRunValido(String run) {
        String limpio = run.trim().toUpperCase();
        if (!limpio.matches("^[0-9]{6,8}[0-9K]$")) {
            return false;
        }
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char dvIngresado = limpio.charAt(limpio.length() - 1);

        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplicador;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }
        int resto = 11 - (suma % 11);
        char dvCalculado = switch (resto) {
            case 11 -> '0';
            case 10 -> 'K';
            default -> (char) ('0' + resto);
        };
        return dvCalculado == dvIngresado;
    }
}
