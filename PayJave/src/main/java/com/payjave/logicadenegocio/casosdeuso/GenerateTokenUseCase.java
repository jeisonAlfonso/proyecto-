package com.payjave.logicadenegocio.casosdeuso;

import com.payjave.model.Session;
import com.payjave.repository.SessionRepository;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Caso de uso para la generación y validación de tokens de sesión
 * Maneja el ciclo de vida de las sesiones de usuario
 */
public class GenerateTokenUseCase {
    private final SessionRepository sessionRepository;

    /**
     * Constructor que recibe el repositorio de sesiones
     * @param sessionRepository Repositorio para operaciones de persistencia de sesiones
     */
    public GenerateTokenUseCase(SessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    /**
     * Genera un nuevo token de sesión para un usuario
     *
     * @param userId ID único del usuario
     * @param email Email del usuario (para logging y auditoría)
     * @param validityHours Horas de validez del token
     * @return TokenResult con el token generado y la sesión
     */
    public TokenResult execute(String userId, String email, int validityHours) {
        try {
            // 1. Validar parámetros de entrada
            if (userId == null || email == null || validityHours <= 0) {
                return new TokenResult(false, "Parámetros inválidos para generar token");
            }

            // 2. Limpiar sesiones expiradas para mantener el repositorio limpio
            sessionRepository.cleanExpiredSessions();

            // 3. Generar token único que combine UUID y timestamp
            String token = generateUniqueToken();

            // 4. Crear objeto sesión con toda la información necesaria
            Session session = new Session(token, userId, validityHours);
            session.setStartDate(LocalDateTime.now());
            session.setExpirationDate(LocalDateTime.now().plusHours(validityHours));

            // 5. Persistir la sesión en el repositorio
            boolean saved = sessionRepository.save(session);
            if (!saved) {
                return new TokenResult(false, "Error al guardar la sesión");
            }

            return new TokenResult(true, "Token generado exitosamente", token, session);

        } catch (Exception e) {
            return new TokenResult(false, "Error al generar token: " + e.getMessage());
        }
    }

    /**
     * Genera un token único que combina un prefijo, UUID y timestamp
     * Esto asegura unicidad y facilita el debugging
     *
     * @return Token único generado
     */
    private String generateUniqueToken() {
        return "payjave-" + UUID.randomUUID().toString() + "-" + System.currentTimeMillis();
    }

    /**
     * Valida si un token es válido y está activo
     *
     * @param token Token a validar
     * @return true si el token es válido y no ha expirado, false en caso contrario
     */
    public boolean validateToken(String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }

        // Buscar la sesión por token y verificar que no esté expirada y esté activa
        return sessionRepository.findByToken(token)
                .map(session -> !session.isExpired() && session.isActive())
                .orElse(false);
    }

    /**
     * Invalida un token eliminándolo del repositorio
     * Útil para logout o revocación de sesiones
     *
     * @param token Token a invalidar
     */
    public void invalidateToken(String token) {
        sessionRepository.delete(token);
    }
}