package com.payjave.model;

/**
 * Enumeración que representa los diferentes roles de usuario en el sistema PayJave
 * Cada rol tiene una descripción legible y un nivel de acceso numérico
 * Los niveles de acceso determinan los privilegios dentro del sistema
 */
public enum Role {
    STUDENT("Estudiante", 1),        // Rol base con acceso mínimo
    EMPLOYEE("Funcionario", 2),      // Personal administrativo
    TEACHER("Docente", 3),           // Profesores y personal académico
    COMMERCE("Comercio", 4),         // Establecimientos comerciales universitarios
    ADMIN("Administrador", 99);      // Acceso total al sistema

    private final String description;  // Nombre legible para mostrar en la UI
    private final int accessLevel;     // Nivel numérico para comparar privilegios

    /**
     * Constructor del enum Role
     * @param description Descripción legible del rol
     * @param accessLevel Nivel de acceso numérico (mayor número = más privilegios)
     */
    Role(String description, int accessLevel) {
        this.description = description;
        this.accessLevel = accessLevel;
    }

    // ========== MÉTODOS GETTER ==========

    /**
     * @return Descripción legible del rol para mostrar en interfaces de usuario
     */
    public String getDescription() {
        return description;
    }

    /**
     * @return Nivel de acceso numérico para comparar privilegios entre roles
     */
    public int getAccessLevel() {
        return accessLevel;
    }

    /**
     * Convierte una cadena de texto en el enum Role correspondiente
     * Útil para procesar datos de formularios o APIs
     *
     * @param text Texto a convertir (ej: "Estudiante", "Docente")
     * @return Role correspondiente, o STUDENT como valor por defecto si no coincide
     */
    public static Role fromString(String text) {
        for (Role role : com.payjave.model.Role.values()) {
            if (role.description.equalsIgnoreCase(text)) {
                return role;
            }
        }
        return STUDENT; // Valor por defecto para entradas no reconocidas
    }
}