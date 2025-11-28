package com.payjave.util;

import java.io.*;
import java.util.Properties;

/**
 * Clase para gestionar las preferencias de usuario de la aplicación PayJave.
 * Almacena y recupera credenciales y configuraciones en un archivo de propiedades.
 */
public class PreferencesManager {
    // Nombre del archivo donde se guardarán las preferencias
    private static final String PREFS_FILE = "payjave_preferences.properties";

    // Claves para almacenar los diferentes valores en el archivo de propiedades
    private static final String KEY_EMAIL = "user_email";        // Almacena el email del usuario
    private static final String KEY_TOKEN = "session_token";     // Almacena el token de sesión
    private static final String KEY_REMEMBER = "remember_session"; // Indica si recordar la sesión

    // Objeto Properties para manejar las propiedades clave-valor
    private static Properties properties;
    // Referencia al archivo físico de propiedades
    private static File propertiesFile;

    // Bloque de inicialización estática que se ejecuta cuando la clase se carga
    static {
        loadProperties();
    }

    /**
     * Carga las propiedades desde el archivo al objeto Properties en memoria.
     * Si el archivo no existe, se crea un objeto Properties vacío.
     */
    private static void loadProperties() {
        properties = new Properties();
        propertiesFile = new File(PREFS_FILE);

        // Verifica si el archivo de propiedades existe
        if (propertiesFile.exists()) {
            try (FileInputStream input = new FileInputStream(propertiesFile)) {
                // Carga todas las propiedades desde el archivo
                properties.load(input);
            } catch (IOException e) {
                System.err.println("Error loading preferences: " + e.getMessage());
            }
        }
        // Si el archivo no existe, properties permanece vacío
    }

    /**
     * Guarda las propiedades actuales desde memoria al archivo físico.
     * Este método se llama cada vez que se modifica alguna propiedad.
     */
    private static void saveProperties() {
        try (FileOutputStream output = new FileOutputStream(propertiesFile)) {
            // Guarda las propiedades en el archivo con un comentario descriptivo
            properties.store(output, "PayJave User Preferences");
        } catch (IOException e) {
            System.err.println("Error saving preferences: " + e.getMessage());
        }
    }

    /**
     * Guarda el email del usuario en las preferencias.
     * @param email El email del usuario a guardar
     */
    public static void saveEmail(String email) {
        properties.setProperty(KEY_EMAIL, email);
        saveProperties(); // Persiste inmediatamente el cambio
    }

    /**
     * Recupera el email guardado del usuario.
     * @return El email guardado o null si no existe
     */
    public static String getSavedEmail() {
        return properties.getProperty(KEY_EMAIL, null);
    }

    /**
     * Guarda el token de sesión del usuario.
     * @param token El token de sesión a guardar
     */
    public static void saveToken(String token) {
        properties.setProperty(KEY_TOKEN, token);
        saveProperties(); // Persiste inmediatamente el cambio
    }

    /**
     * Recupera el token de sesión guardado.
     * @return El token guardado o null si no existe
     */
    public static String getSavedToken() {
        return properties.getProperty(KEY_TOKEN, null);
    }

    /**
     * Elimina todas las credenciales guardadas (email y token).
     * Útil para el cierre de sesión.
     */
    public static void clearCredentials() {
        properties.remove(KEY_EMAIL);
        properties.remove(KEY_TOKEN);
        saveProperties(); // Persiste los cambios
    }

    /**
     * Verifica si hay una sesión recordada comprobando si existe un email guardado.
     * @return true si hay un email guardado, false en caso contrario
     */
    public static boolean isSessionRemembered() {
        return properties.getProperty(KEY_EMAIL, null) != null;
    }
}