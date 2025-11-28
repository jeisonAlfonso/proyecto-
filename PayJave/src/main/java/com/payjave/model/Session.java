package com.payjave.model;

import java.time.LocalDateTime;

/**
 * Clase que representa una sesión de usuario activa en el sistema
 * Gestiona la autenticación persistente mediante tokens temporales
 */
public class Session {
    private String token;                    // Token único de la sesión
    private String userId;                  // ID del usuario asociado a la sesión
    private LocalDateTime startDate;        // Fecha y hora de inicio de la sesión
    private LocalDateTime expirationDate;   // Fecha y hora de expiración de la sesión
    private boolean active;                 // Estado de actividad de la sesión

    /**
     * Constructor por defecto que inicializa una sesión básica
     * Establece la fecha de inicio actual y marca la sesión como activa
     */
    public Session() {
        this.startDate = LocalDateTime.now(); // Momento actual como inicio
        this.active = true; // Sesión activa por defecto
    }

    /**
     * Constructor completo para crear sesiones con duración específica
     * @param token Token único de autenticación
     * @param userId ID del usuario dueño de la sesión
     * @param expirationHours Horas de duración de la sesión
     */
    public Session(String token, String userId, int expirationHours) {
        this(); // Llama al constructor por defecto
        this.token = token;
        this.userId = userId;
        this.expirationDate = startDate.plusHours(expirationHours); // Calcula expiración
    }

    // ========== MÉTODOS GETTER Y SETTER ==========

    /**
     * @return Token único de la sesión
     */
    public String getToken() { return token; }

    /**
     * @param token Token a asignar a la sesión
     */
    public void setToken(String token) { this.token = token; }

    /**
     * @return ID del usuario asociado a esta sesión
     */
    public String getUserId() { return userId; }

    /**
     * @param userId ID del usuario a asociar
     */
    public void setUserId(String userId) { this.userId = userId; }

    /**
     * @return Fecha y hora en que se inició la sesión
     */
    public LocalDateTime getStartDate() { return startDate; }

    /**
     * @param startDate Fecha de inicio a asignar
     */
    public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }

    /**
     * @return Fecha y hora en que expira la sesión
     */
    public LocalDateTime getExpirationDate() { return expirationDate; }

    /**
     * @param expirationDate Fecha de expiración a asignar
     */
    public void setExpirationDate(LocalDateTime expirationDate) { this.expirationDate = expirationDate; }

    /**
     * @return true si la sesión está activa, false si está inactiva
     */
    public boolean isActive() { return active; }

    /**
     * @param active Estado de actividad a asignar
     */
    public void setActive(boolean active) { this.active = active; }

    // ========== MÉTODOS DE NEGOCIO ==========

    /**
     * Verifica si la sesión ha expirado comparando con la fecha actual
     * @return true si la sesión ha expirado, false si aún es válida
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expirationDate);
    }
}