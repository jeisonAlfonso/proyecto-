package com.payjave.model;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Clase que representa a un usuario del sistema PayJave
 * Contiene toda la información personal, de autenticación y perfil del usuario
 * Sigue el patrón de diseño JavaBean con getters y setters
 */
public class User {
    private String id;                           // Identificador único del usuario
    private String name;                         // Nombre completo del usuario
    private String email;                        // Email institucional (username)
    private String password;                     // Contraseña encriptada
    private Role role;                           // Rol del usuario en el sistema
    private boolean verified;                    // Indica si el email está verificado
    private boolean active;                      // Indica si la cuenta está activa
    private LocalDateTime registrationDate;      // Fecha y hora de registro
    private LocalDateTime lastAccess;            // Último acceso al sistema
    private Map<String, Object> profileData;     // Datos adicionales del perfil por rol
    private boolean profileCompleted;            // Indica si el perfil está completo

    /**
     * Constructor por defecto que inicializa valores predeterminados
     * Se ejecuta automáticamente cuando se crea una nueva instancia
     */
    public User() {
        this.registrationDate = LocalDateTime.now(); // Fecha actual como registro
        this.verified = false;    // Por defecto, no verificado hasta confirmación
        this.active = true;       // Cuenta activa por defecto
        this.profileData = new HashMap<>(); // Mapa vacío para datos de perfil
        this.profileCompleted = false; // Perfil incompleto inicialmente
    }

    /**
     * Constructor completo para crear usuarios con datos básicos
     * @param name Nombre completo del usuario
     * @param email Email institucional
     * @param password Contraseña (debe encriptarse después)
     * @param role Rol asignado al usuario
     */
    public User(String name, String email, String password, Role role) {
        this(); // Llama al constructor por defecto para inicializaciones
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    // ========== MÉTODOS GETTER Y SETTER ESTÁNDAR ==========

    /**
     * @return ID único del usuario
     */
    public String getId() { return id; }

    /**
     * @param id ID único a asignar al usuario
     */
    public void setId(String id) { this.id = id; }

    /**
     * @return Nombre completo del usuario
     */
    public String getName() { return name; }

    /**
     * @param name Nombre completo a asignar
     */
    public void setName(String name) { this.name = name; }

    /**
     * @return Email institucional del usuario
     */
    public String getEmail() { return email; }

    /**
     * @param email Email institucional a asignar
     */
    public void setEmail(String email) { this.email = email; }

    /**
     * @return Contraseña encriptada del usuario
     */
    public String getPassword() { return password; }

    /**
     * @param password Contraseña a asignar (debe encriptarse antes)
     */
    public void setPassword(String password) { this.password = password; }

    /**
     * @return Rol del usuario en el sistema
     */
    public Role getRole() { return role; }

    /**
     * @param role Rol a asignar al usuario
     */
    public void setRole(Role role) { this.role = role; }

    /**
     * @return true si el usuario está verificado, false en caso contrario
     */
    public boolean isVerified() { return verified; }

    /**
     * @param verified Estado de verificación a asignar
     */
    public void setVerified(boolean verified) { this.verified = verified; }

    /**
     * @return true si la cuenta está activa, false si está desactivada
     */
    public boolean isActive() { return active; }

    /**
     * @param active Estado de activación de la cuenta
     */
    public void setActive(boolean active) { this.active = active; }

    /**
     * @return Fecha y hora en que se registró el usuario
     */
    public LocalDateTime getRegistrationDate() { return registrationDate; }

    /**
     * @param registrationDate Fecha de registro a asignar
     */
    public void setRegistrationDate(LocalDateTime registrationDate) { this.registrationDate = registrationDate; }

    /**
     * @return Última fecha y hora en que el usuario accedió al sistema
     */
    public LocalDateTime getLastAccess() { return lastAccess; }

    /**
     * @param lastAccess Fecha de último acceso a asignar
     */
    public void setLastAccess(LocalDateTime lastAccess) { this.lastAccess = lastAccess; }

    // ========== MÉTODOS PARA GESTIÓN DE PERFIL ==========

    /**
     * @return Mapa con todos los datos adicionales del perfil del usuario
     */
    public Map<String, Object> getProfileData() { return profileData; }

    /**
     * @param profileData Mapa completo de datos de perfil a asignar
     */
    public void setProfileData(Map<String, Object> profileData) { this.profileData = profileData; }

    /**
     * @return true si el perfil está completo, false si necesita más información
     */
    public boolean isProfileCompleted() { return profileCompleted; }

    /**
     * @param profileCompleted Estado de completitud del perfil
     */
    public void setProfileCompleted(boolean profileCompleted) { this.profileCompleted = profileCompleted; }

    /**
     * Agrega un dato específico al perfil del usuario
     * @param key Clave del dato (ej: "carrera", "departamento")
     * @param value Valor del dato (ej: "Ingeniería", "Matemáticas")
     */
    public void addProfileData(String key, Object value) {
        this.profileData.put(key, value);
    }

    /**
     * Obtiene un dato específico del perfil del usuario
     * @param key Clave del dato a recuperar
     * @return Valor del dato, o null si no existe
     */
    public Object getProfileData(String key) {
        return this.profileData.get(key);
    }
}