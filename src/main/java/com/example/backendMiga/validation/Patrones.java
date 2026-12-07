package com.example.backendMiga.validation;

public final class Patrones {
private Patrones() {
    }

    /** Solo correos @duoc.cl, @profesor.duoc.cl y @gmail.com. */
    public static final String CORREO_PERMITIDO =
            "^[A-Za-z0-9._%+-]+@(duoc\\.cl|profesor\\.duoc\\.cl|gmail\\.com)$";

    public static final String MENSAJE_CORREO =
            "Solo se permiten correos @duoc.cl, @profesor.duoc.cl o @gmail.com";
}
