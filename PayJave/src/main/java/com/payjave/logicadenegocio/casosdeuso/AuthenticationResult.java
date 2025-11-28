package com.payjave.logicadenegocio.casosdeuso;

import com.payjave.model.User;

/**
 * Clase que representa el resultado de operaciones de autenticación
 * Contiene información sobre el éxito/fracaso y el usuario autenticado
 */
public class AuthenticationResult {
    private final boolean success; // Indica si la autenticación fue exitosa
    private final String message;  // Mensaje descriptivo del resultado
    private final User user;       // Usuario autenticado (solo en autenticaciones exitosas)

    /**
     * Constructor para resultados fallidos sin usuario
     */
    public AuthenticationResult(boolean success, String message) {
        this(success, message, null);
    }

    /**
     * Constructor completo para resultados exitosos con usuario
     */
    public AuthenticationResult(boolean success, String message, User user) {
        this.success = success;
        this.message = message;
        this.user = user;
    }

    // ========== MÉTODOS GETTER ==========

    /**
     * @return true si la autenticación fue exitosa, false en caso contrario
     */
    public boolean isSuccess() { return success; }

    /**
     * @return Mensaje descriptivo del resultado de la autenticación
     */
    public String getMessage() { return message; }

    /**
     * @return Usuario autenticado, null si la autenticación falló
     */
    public User getUser() { return user; }
}