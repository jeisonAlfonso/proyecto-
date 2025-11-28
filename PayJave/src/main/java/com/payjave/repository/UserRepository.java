package com.payjave.repository;

import com.payjave.model.User;
import com.payjave.model.Role;
import com.payjave.util.SecurityUtil;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Repositorio para la gestión de usuarios en el sistema PayJave
 * Implementa el patrón Singleton y proporciona operaciones CRUD para usuarios
 * Mantiene índices por email y por ID para búsquedas eficientes
 */
public class UserRepository {
    private static UserRepository instance;             // Instancia única del Singleton
    private final Map<String, User> usersByEmail;      // Índice rápido por email (case-insensitive)
    private final Map<String, User> usersById;         // Índice rápido por ID de usuario

    /**
     * Constructor privado para el patrón Singleton
     * Inicializa las estructuras de datos y carga usuarios de demostración
     */
    private UserRepository() {
        this.usersByEmail = new ConcurrentHashMap<>();
        this.usersById = new ConcurrentHashMap<>();
        initializeDemoData(); // Cargar datos de prueba al inicializar
    }

    /**
     * Obtiene la instancia única del repositorio (Singleton)
     * @return Instancia única de UserRepository
     */
    public static UserRepository getInstance() {
        if (instance == null) {
            instance = new UserRepository();
        }
        return instance;
    }

    /**
     * Inicializa datos de demostración para testing y desarrollo
     * Crea usuarios de ejemplo con diferentes roles
     */
    private void initializeDemoData() {
        // ========== USUARIO ADMINISTRADOR ==========
        User admin = new User("Admin PUJ", "admin@javeriana.edu.co",
                SecurityUtil.encryptPassword("admin123"), Role.ADMIN);
        admin.setVerified(true);    // Administrador verificado por defecto
        admin.setId("admin-001");   // ID específico para admin

        // ========== USUARIO ESTUDIANTE ==========
        User student = new User("Juan Pérez", "juan.perez@javeriana.edu.co",
                SecurityUtil.encryptPassword("estudiante123"), Role.STUDENT);
        student.setVerified(true);  // Estudiante verificado
        student.setId("est-001");   // ID específico para estudiante

        // ========== USUARIO COMERCIO ==========
        User commerce = new User("Cafetería Central", "comercio.cafeteria@javeriana.edu.co",
                SecurityUtil.encryptPassword("comercio123"), Role.COMMERCE);
        commerce.setVerified(true); // Comercio verificado
        commerce.setId("comercio-001"); // ID específico para comercio

        // Perfil del comercio - datos específicos para rol COMMERCE
        Map<String, Object> commerceProfile = new HashMap<>();
        commerceProfile.put("tipoEstablecimiento", "Cafetería");
        commerceProfile.put("rfc", "CAF123456789");
        commerceProfile.put("cuentaBancaria", "1234567890");
        commerceProfile.put("horario", "7:00-20:00");
        commerceProfile.put("comision", "5");              // 5% de comisión
        commerceProfile.put("limiteTransacciones", "100"); // Límite diario
        commerce.setProfileData(commerceProfile);
        commerce.setProfileCompleted(true); // Perfil completo

        // GUARDAR TODOS LOS USUARIOS EN EL REPOSITORIO
        save(admin);
        save(student);
        save(commerce);

        // Log informativo para desarrollo
        System.out.println("=== USUARIOS DEMO CARGADOS ===");
        System.out.println("Admin: admin@javeriana.edu.co / admin123");
        System.out.println("Estudiante: juan.perez@javeriana.edu.co / estudiante123");
        System.out.println("Comercio: comercio.cafeteria@javeriana.edu.co / comercio123");
        System.out.println("Total usuarios: " + usersByEmail.size());
    }

    /**
     * Busca un usuario por su email (case-insensitive)
     *
     * @param email Email del usuario a buscar
     * @return Optional con el usuario si existe, vacío si no
     */
    public Optional<User> findByEmail(String email) {
        User user = usersByEmail.get(email.toLowerCase()); // Búsqueda case-insensitive
        System.out.println("Buscando usuario con email: " + email.toLowerCase());
        System.out.println("Usuario encontrado: " + (user != null ? user.getName() : "NO ENCONTRADO"));
        return Optional.ofNullable(user);
    }

    /**
     * Busca un usuario por su ID único
     *
     * @param id ID del usuario a buscar
     * @return Optional con el usuario si existe, vacío si no
     */
    public Optional<User> findById(String id) {
        return Optional.ofNullable(usersById.get(id));
    }

    /**
     * Obtiene todos los usuarios del sistema
     *
     * @return Lista de todos los usuarios
     */
    public List<User> findAll() {
        return new ArrayList<>(usersByEmail.values());
    }

    /**
     * Guarda o actualiza un usuario en el repositorio
     * Si el usuario ya existe, actualiza sus datos
     * Si es nuevo, lo agrega a ambos índices
     *
     * @param user Usuario a guardar
     * @return true si se guardó exitosamente, false si hay error
     */
    public boolean save(User user) {
        // Validaciones básicas
        if (user == null || user.getEmail() == null) {
            System.out.println("Error: Usuario o email nulo");
            return false;
        }

        String email = user.getEmail().toLowerCase(); // Normalizar email

        // Si el usuario ya existe, actualizarlo
        if (usersByEmail.containsKey(email)) {
            User existingUser = usersByEmail.get(email);
            // Actualizar todos los campos del usuario existente
            existingUser.setName(user.getName());
            existingUser.setPassword(user.getPassword());
            existingUser.setRole(user.getRole());
            existingUser.setVerified(user.isVerified());
            existingUser.setActive(user.isActive());
            existingUser.setLastAccess(user.getLastAccess());
            existingUser.setProfileData(user.getProfileData());
            existingUser.setProfileCompleted(user.isProfileCompleted());
        } else {
            // Nuevo usuario - agregar a ambos índices
            usersByEmail.put(email, user);
            if (user.getId() != null) {
                usersById.put(user.getId(), user);
            }
        }

        // Log detallado para debugging
        System.out.println("=== USUARIO GUARDADO ===");
        System.out.println("Email: " + email);
        System.out.println("Nombre: " + user.getName());
        System.out.println("Rol: " + user.getRole());
        System.out.println("Perfil completado: " + user.isProfileCompleted());
        System.out.println("Total usuarios ahora: " + usersByEmail.size());
        System.out.println("=========================");

        return true;
    }

    /**
     * Verifica si un email ya está registrado en el sistema
     *
     * @param email Email a verificar
     * @return true si el email existe, false si está disponible
     */
    public boolean emailExists(String email) {
        boolean exists = usersByEmail.containsKey(email.toLowerCase());
        System.out.println("Verificando si existe email: " + email.toLowerCase() + " -> " + exists);
        return exists;
    }

    /**
     * Elimina un usuario del repositorio por email
     *
     * @param email Email del usuario a eliminar
     * @return true si se eliminó, false si no existía
     */
    public boolean delete(String email) {
        User user = usersByEmail.remove(email.toLowerCase());
        if (user != null && user.getId() != null) {
            usersById.remove(user.getId()); // También eliminar del índice por ID
        }
        return user != null;
    }

    /**
     * Obtiene el número total de usuarios en el sistema
     *
     * @return Cantidad total de usuarios registrados
     */
    public int count() {
        return usersByEmail.size();
    }

    /**
     * Método de debug que imprime todos los usuarios en consola
     * Útil para desarrollo y troubleshooting
     */
    public void printAllUsers() {
        System.out.println("=== TODOS LOS USUARIOS EN EL SISTEMA ===");
        for (User user : usersByEmail.values()) {
            System.out.println("Email: " + user.getEmail() + ", Nombre: " + user.getName() + ", Rol: " + user.getRole());
        }
        System.out.println("Total: " + usersByEmail.size());
        System.out.println("=======================================");
    }
}