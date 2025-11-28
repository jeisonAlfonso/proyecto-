package com.payjave.repository;

import com.payjave.model.Session;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Repositorio para la gestión de sesiones de usuario
 * Implementa el patrón Singleton y maneja el ciclo de vida de sesiones
 * Proporciona operaciones para tokens de autenticación
 */
public class SessionRepository {
    private static SessionRepository instance;          // Instancia única del Singleton
    private final Map<String, Session> sessionsByToken; // Índice de sesiones por token

    /**
     * Constructor privado para el patrón Singleton
     * Inicializa la estructura de datos concurrente para sesiones
     */
    private SessionRepository() {
        this.sessionsByToken = new ConcurrentHashMap<>();
    }

    /**
     * Obtiene la instancia única del repositorio (Singleton)
     * @return Instancia única de SessionRepository
     */
    public static SessionRepository getInstance() {
        if (instance == null) {
            instance = new SessionRepository();
        }
        return instance;
    }

    /**
     * Busca una sesión por su token único
     *
     * @param token Token de la sesión a buscar
     * @return Optional con la sesión si existe, vacío si no
     */
    public Optional<Session> findByToken(String token) {
        return Optional.ofNullable(sessionsByToken.get(token));
    }

    /**
     * Guarda una sesión en el repositorio
     *
     * @param session Sesión a guardar
     * @return true si se guardó exitosamente, false si hay error
     */
    public boolean save(Session session) {
        if (session == null || session.getToken() == null) {
            return false;
        }
        sessionsByToken.put(session.getToken(), session);
        return true;
    }

    /**
     * Elimina una sesión del repositorio
     *
     * @param token Token de la sesión a eliminar
     * @return true si se eliminó, false si no existía
     */
    public boolean delete(String token) {
        return sessionsByToken.remove(token) != null;
    }

    /**
     * Limpia las sesiones expiradas o inactivas del repositorio
     * Ejecuta un filtro que remueve sesiones vencidas o desactivadas
     * Mejora el performance y seguridad del sistema
     */
    public void cleanExpiredSessions() {
        sessionsByToken.entrySet().removeIf(entry ->
                entry.getValue().isExpired() || !entry.getValue().isActive()
        );
    }

    /**
     * Obtiene todas las sesiones activas del sistema
     *
     * @return Lista de sesiones activas
     */
    public List<Session> getActiveSessions() {
        return new ArrayList<>(sessionsByToken.values());
    }
}