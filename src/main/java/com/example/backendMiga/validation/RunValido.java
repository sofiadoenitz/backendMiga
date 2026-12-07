package com.example.backendMiga.validation;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Anotación propia: valida que el RUN chileno sea correcto (dígito verificador).
 * Uso: @RunValido private String run;
 */
@Documented
@Constraint(validatedBy = RunValidoValidator.class)
@Target({ElementType.FIELD, ElementType.RECORD_COMPONENT, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface RunValido {

    String message() default "El RUN no es válido (formato sin puntos ni guion, ej: 19011022K)";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
