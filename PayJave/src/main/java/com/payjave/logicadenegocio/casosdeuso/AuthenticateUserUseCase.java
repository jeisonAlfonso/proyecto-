package com.payjave.logicadenegocio.casosdeuso;

import com.payjave.model.User;
import com.payjave.repository.UserRepository;
import com.payjave.util.SecurityUtil;

import java.time.LocalDateTime;

/**
 * Caso de uso para la autenticación de usuarios en el sistema
 * Verifica credenciales y estado del usuario antes de permitir el acceso
 */
public class AuthenticateUserUseCase {
    private final UserRepository userRepository;

    /**
     * Constructor que recibe el repositorio de usuarios
     * @param userRepository Repositorio para buscar y actualizar usuarios
     */
    public AuthenticateUserUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Ejecuta el proceso de autenticación de un usuario
     *
     * @param email Email del usuario que intenta autenticarse
     * @param password Contraseña proporcionada por el usuario
     * @return AuthenticationResult con el resultado de la autenticación
     */
    public AuthenticationResult execute(String email, String password) {
        try {
            // 1. Validaciones básicas de las credenciales de entrada
            if (!validateCredentials(email, password)) {
                return new AuthenticationResult(false, "Credenciales inválidas");
            }

            // 2. Buscar usuario por email (case-insensitive)
            User user = userRepository.findByEmail(email.toLowerCase())
                    .orElse(null);

            if (user == null) {
                return new AuthenticationResult(false, "Usuario no encontrado");
            }

            // 3. Verificar estado de la cuenta del usuario
            if (!user.isActive()) {
                return new AuthenticationResult(false, "La cuenta está desactivada");
            }

            if (!user.isVerified()) {
                return new AuthenticationResult(false, "La cuenta no está verificada");
            }

            // 4. Verificar contraseña usando utilidad de seguridad
            // Compara la contraseña proporcionada con la almacenada (encriptada)
            if (!SecurityUtil.verifyPassword(password, user.getPassword())) {
                return new AuthenticationResult(false, "Contraseña incorrecta");
            }

            // 5. Actualizar timestamp de último acceso para auditoría
            user.setLastAccess(LocalDateTime.now());
            userRepository.save(user);

            return new AuthenticationResult(true, "Autenticación exitosa", user);

        } catch (Exception e) {
            // Capturar cualquier excepción inesperada durante la autenticación
            return new AuthenticationResult(false, "Error en la autenticación: " + e.getMessage());
        }
    }

    /**
     * Valida el formato básico de las credenciales de entrada
     *
     * @param email Email a validar
     * @param password Contraseña a validar
     * @return true si las credenciales tienen formato válido, false en caso contrario
     */
    private boolean validateCredentials(String email, String password) {
        return email != null && !email.trim().isEmpty() &&
                password != null && !password.trim().isEmpty() &&
                // Validar que sea un email institucional de la universidad
                email.matches("^[A-Za-z0-9+_.-]+@javeriana\\.edu\\.co$");
    }
}