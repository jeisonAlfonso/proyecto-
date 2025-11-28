package com.payjave.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * Utilidad de seguridad para operaciones criptográficas
 * Proporciona métodos para encriptación y validación de contraseñas
 * Implementa SHA-256 para hashing seguro
 */
public class SecurityUtil {

    /**
     * Encripta una contraseña usando el algoritmo SHA-256
     * Convierte el resultado a Base64 para almacenamiento seguro
     *
     * @param password Contraseña en texto plano a encriptar
     * @return Hash SHA-256 de la contraseña en formato Base64
     * @throws RuntimeException si el algoritmo SHA-256 no está disponible
     */
    public static String encryptPassword(String password) {
        try {
            // Obtener instancia del algoritmo SHA-256
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            // Calcular hash de la contraseña
            byte[] hash = digest.digest(password.getBytes());
            // Convertir a Base64 para almacenamiento seguro
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            // Error crítico - el algoritmo requerido no está disponible
            throw new RuntimeException("Error al encriptar contraseña", e);
        }
    }

    /**
     * Verifica si una contraseña coincide con un hash almacenado
     *
     * @param password Contraseña en texto plano a verificar
     * @param storedHash Hash almacenado para comparación
     * @return true si la contraseña coincide con el hash, false en caso contrario
     */
    public static boolean verifyPassword(String password, String storedHash) {
        String inputHash = encryptPassword(password);
        return inputHash.equals(storedHash);
    }

    /**
     * Valida la fortaleza de una contraseña según políticas de seguridad
     * Requisitos mínimos:
     * - Al menos 8 caracteres
     * - Al menos una mayúscula
     * - Al menos una minúscula
     * - Al menos un número
     * - Al menos un carácter especial
     *
     * @param password Contraseña a validar
     * @return true si la contraseña cumple los requisitos de seguridad
     */
    public static boolean isSecurePassword(String password) {
        // Longitud mínima de 8 caracteres
        if (password.length() < 8) return false;

        // Bandera para cada tipo de carácter requerido
        boolean hasUpperCase = false;
        boolean hasLowerCase = false;
        boolean hasNumber = false;
        boolean hasSpecial = false;

        // Analizar cada carácter de la contraseña
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpperCase = true;
            if (Character.isLowerCase(c)) hasLowerCase = true;
            if (Character.isDigit(c)) hasNumber = true;
            if (!Character.isLetterOrDigit(c)) hasSpecial = true;
        }

        // La contraseña debe cumplir todos los requisitos
        return hasUpperCase && hasLowerCase && hasNumber && hasSpecial;
    }
}