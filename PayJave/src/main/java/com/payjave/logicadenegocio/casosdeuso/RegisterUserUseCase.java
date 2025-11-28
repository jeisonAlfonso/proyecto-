package com.payjave.logicadenegocio.casosdeuso;

import com.payjave.model.User;
import com.payjave.model.Role;
import com.payjave.repository.UserRepository;
import com.payjave.util.SecurityUtil;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Caso de uso para el registro de nuevos usuarios en el sistema
 * Maneja la creación de cuentas con validaciones de seguridad y negocio
 */
public class RegisterUserUseCase {
    private final UserRepository userRepository;

    /**
     * Constructor que recibe el repositorio de usuarios por inyección de dependencias
     * @param userRepository Repositorio para operaciones de persistencia de usuarios
     */
    public RegisterUserUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Método principal de registro que acepta un rol específico
     * Ejecuta el proceso completo de registro con validaciones
     *
     * @param name Nombre completo del usuario
     * @param email Email institucional del usuario
     * @param password Contraseña del usuario
     * @param selectedRole Rol seleccionado para el usuario
     * @return RegistrationResult con el resultado del registro
     */
    public RegistrationResult execute(String name, String email, String password, Role selectedRole) {
        try {
            System.out.println("=== EJECUTANDO REGISTRO ===");
            System.out.println("Nombre: " + name);
            System.out.println("Email: " + email);
            System.out.println("Rol seleccionado: " + selectedRole);

            // 1. Validaciones de entrada básicas
            if (!validateInputData(name, email, password)) {
                System.out.println("Validación de entrada fallida");
                return new RegistrationResult(false, "Datos de entrada inválidos");
            }

            // 2. Verificar que el usuario no existe (unicidad del email)
            if (userRepository.emailExists(email)) {
                System.out.println("Email ya existe: " + email);
                return new RegistrationResult(false, "El correo electrónico ya está registrado");
            }

            // 3. Verificar fortaleza de contraseña según políticas de seguridad
            if (!SecurityUtil.isSecurePassword(password)) {
                System.out.println("Contraseña no segura");
                return new RegistrationResult(false,
                        "La contraseña debe tener al menos 8 caracteres, incluyendo mayúsculas, minúsculas, números y símbolos");
            }

            // 4. Validar que el rol seleccionado sea apropiado para el email
            // Previene que usuarios se registren con roles inapropiados
            if (!esRolValidoParaEmail(email, selectedRole)) {
                System.out.println("Rol no válido para el email: " + selectedRole);
                return new RegistrationResult(false,
                        "El rol seleccionado no es compatible con su correo institucional");
            }

            // 5. Crear objeto usuario con todos los datos necesarios
            User user = new User();
            user.setId(UUID.randomUUID().toString()); // ID único universal
            user.setName(name.trim());
            user.setEmail(email.toLowerCase().trim()); // Normalizar email a minúsculas
            user.setPassword(SecurityUtil.encryptPassword(password)); // Contraseña encriptada
            user.setRole(selectedRole); // ← Usar el rol seleccionado
            user.setVerified(true); // Verificación automática para emails institucionales
            user.setActive(true); // Usuario activo por defecto
            user.setRegistrationDate(LocalDateTime.now()); // Timestamp de registro

            // 6. Persistir el usuario en el repositorio
            boolean saved = userRepository.save(user);
            if (!saved) {
                System.out.println("Error al guardar usuario");
                return new RegistrationResult(false, "Error al guardar el usuario en el sistema");
            }

            System.out.println("Registro exitoso para: " + email + " con rol: " + selectedRole);
            return new RegistrationResult(true, "Usuario registrado exitosamente. Ahora puede iniciar sesión.", user);

        } catch (Exception e) {
            // Capturar cualquier excepción inesperada durante el registro
            System.out.println("Error en registro: " + e.getMessage());
            e.printStackTrace();
            return new RegistrationResult(false, "Error interno del sistema: " + e.getMessage());
        }
    }

    /**
     * Método de registro con asignación automática de rol
     * Mantenido para compatibilidad con código existente
     *
     * @param name Nombre completo del usuario
     * @param email Email institucional del usuario
     * @param password Contraseña del usuario
     * @return RegistrationResult con el resultado del registro
     */
    public RegistrationResult execute(String name, String email, String password) {
        // Asignar rol automáticamente basado en el email usando AssignRoleUseCase
        AssignRoleUseCase assignRoleUseCase = new AssignRoleUseCase();
        Role automaticRole = assignRoleUseCase.execute(email);
        return execute(name, email, password, automaticRole);
    }

    /**
     * Valida los datos de entrada del formulario de registro
     *
     * @param name Nombre a validar
     * @param email Email a validar
     * @param password Contraseña a validar
     * @return true si todos los datos son válidos, false en caso contrario
     */
    private boolean validateInputData(String name, String email, String password) {
        if (name == null || name.trim().isEmpty() || name.trim().length() < 2) {
            return false; // Nombre debe tener al menos 2 caracteres
        }

        // Validar formato de email institucional con regex
        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@javeriana\\.edu\\.co$")) {
            return false;
        }

        if (password == null || password.length() < 6) {
            return false; // Contraseña mínima de 6 caracteres
        }

        return true;
    }

    /**
     * Valida la compatibilidad entre el email y el rol seleccionado
     * Aplica reglas de negocio específicas para cada rol
     *
     * @param email Email del usuario
     * @param selectedRole Rol que el usuario quiere asignarse
     * @return true si el rol es compatible con el email, false en caso contrario
     */
    private boolean esRolValidoParaEmail(String email, Role selectedRole) {
        String emailLower = email.toLowerCase();

        switch (selectedRole) {
            case ADMIN:
                // Solo emails específicos pueden ser administradores
                // Esto previene que usuarios regulares se hagan administradores
                return emailLower.contains("admin") || emailLower.contains("administrador");

            case COMMERCE:
                // Comercios deben tener emails que indiquen su naturaleza comercial
                return emailLower.contains("comercio") ||
                        emailLower.contains("tienda") ||
                        emailLower.contains("cafeteria") ||
                        emailLower.contains("papeleria") ||
                        emailLower.contains("ventas");

            case TEACHER:
                // Docentes deben tener emails que indiquen su función académica
                return emailLower.contains("docente") ||
                        emailLower.contains("profesor") ||
                        emailLower.contains("teacher") ||
                        emailLower.contains("facultad");

            case EMPLOYEE:
                // Funcionarios deben tener emails que indiquen su función administrativa
                return emailLower.contains("funcionario") ||
                        emailLower.contains("empleado") ||
                        emailLower.contains("staff") ||
                        emailLower.contains("administrativo");

            case STUDENT:
                // Estudiantes pueden tener cualquier email institucional
                // Este es el rol por defecto y más permisivo
                return true;

            default:
                return true; // Para roles no especificados, permitir por defecto
        }
    }
}