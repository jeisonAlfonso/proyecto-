package com.payjave.logicadenegocio.casosdeuso;

import com.payjave.model.Session;

/**
 * Clase que representa el resultado de operaciones de generación de tokens
 * Contiene información sobre el token generado y la sesión asociada
 */
public class TokenResult {
    private final boolean success; // Indica si la generación fue exitosa
    private final String message;  // Mensaje descriptivo del resultado
    private final String token;    // Token generado (solo en operaciones exitosas)
    private final Session session; // Sesión asociada al token (solo en operaciones exitosas)

    /**
     * Constructor para resultados fallidos sin token ni sesión
     */
    public TokenResult(boolean success, String message) {
        this(success, message, null, null);
    }

    /**
     * Constructor completo para resultados exitosos
     */
    public TokenResult(boolean success, String message, String token, Session session) {
        this.success = success;
        this.message = message;
        this.token = token;
        this.session = session;
    }

    // ========== MÉTODOS GETTER ==========

    /**
     * @return true si la generación de token fue exitosa
     */
    public boolean isSuccess() { return success; }

    /**
     * @return Mensaje descriptivo del resultado
     */
    public String getMessage() { return message; }

    /**
     * @return Token de sesión generado, null si la operación falló
     */
    public String getToken() { return token; }

    /**
     * @return Sesión asociada al token, null si la operación falló
     */
    public Session getSession() { return session; }
}