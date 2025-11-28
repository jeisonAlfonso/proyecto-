package com.payjave.logicadenegocio.casosdeuso;

/**
 * Clase que representa el resultado de operaciones de completado de perfil
 * Proporciona información sobre el éxito o fracaso de la operación
 */
public class ProfileCompletionResult {
    private boolean success;   // Indica si el perfil se completó exitosamente
    private String message;    // Mensaje descriptivo del resultado

    /**
     * Constructor principal
     * @param success true si la operación fue exitosa
     * @param message Mensaje descriptivo para el usuario
     */
    public ProfileCompletionResult(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    // ========== MÉTODOS GETTER ==========

    /**
     * @return true si el perfil se completó exitosamente
     */
    public boolean isSuccess() { return success; }

    /**
     * @return Mensaje descriptivo del resultado de la operación
     */
    public String getMessage() { return message; }
}