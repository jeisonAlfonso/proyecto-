package com.payjave.logicadenegocio.casosdeuso;

import com.payjave.model.User;

/**
 * Clase que representa el resultado de operaciones de registro de usuarios
 * Contiene información sobre el éxito/fracaso y el usuario creado (si aplica)
 */
public class RegistrationResult {
    private final boolean success; // Indica si el registro fue exitoso
    private final String message;  // Mensaje descriptivo del resultado
    private final User user;       // Usuario creado (solo en registros exitosos)

    /**
     * Constructor para resultados sin usuario (generalmente fallidos)
     */
    public RegistrationResult(boolean success, String message) {
        this(success, message, null);
    }

    /**
     * Constructor completo para resultados exitosos con usuario
     */
    public RegistrationResult(boolean success, String message, User user) {
        this.success = success;
        this.message = message;
        this.user = user;
    }

    // ========== MÉTODOS GETTER ==========

    /**
     * @return true si el registro fue exitoso, false en caso contrario
     */
    public boolean isSuccess() { return success; }

    /**
     * @return Mensaje descriptivo del resultado del registro
     */
    public String getMessage() { return message; }

    /**
     * @return Usuario creado durante el registro, null si el registro falló
     */
    public User getUser() { return user; }
}