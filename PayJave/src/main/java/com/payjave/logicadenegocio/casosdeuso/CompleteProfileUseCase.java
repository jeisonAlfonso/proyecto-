package com.payjave.logicadenegocio.casosdeuso;

import com.payjave.model.User;
import com.payjave.model.Role;
import java.util.Map;

/**
 * Caso de uso para completar y validar perfiles de usuario
 * Aplica validaciones específicas según el rol del usuario
 */
public class CompleteProfileUseCase {

    /**
     * Ejecuta el proceso de completado de perfil para un usuario
     * Valida los datos según el rol y actualiza el estado del perfil
     *
     * @param user Usuario cuyo perfil se va a completar
     * @param profileData Mapa con los datos del perfil a guardar
     * @return ProfileCompletionResult con el resultado de la operación
     */
    public ProfileCompletionResult execute(User user, Map<String, Object> profileData) {
        try {
            // Validar datos según el rol del usuario
            // Cada rol tiene campos obligatorios diferentes
            if (!validateProfileData(user.getRole(), profileData)) {
                return new ProfileCompletionResult(false,
                        "Datos del perfil inválidos para el rol: " + user.getRole().getDescription());
            }

            // Actualizar datos del perfil en el objeto usuario
            user.setProfileData(profileData);
            user.setProfileCompleted(true);

            return new ProfileCompletionResult(true, "Perfil completado exitosamente");

        } catch (Exception e) {
            // Capturar cualquier excepción inesperada
            return new ProfileCompletionResult(false, "Error al completar el perfil: " + e.getMessage());
        }
    }

    /**
     * Valida los datos del perfil según el rol del usuario
     * Delega la validación específica a métodos especializados por rol
     *
     * @param role Rol del usuario que determina los campos obligatorios
     * @param profileData Mapa con los datos a validar
     * @return true si los datos son válidos para el rol, false en caso contrario
     */
    private boolean validateProfileData(Role role, Map<String, Object> profileData) {
        switch (role) {
            case STUDENT:
                return validateStudentProfile(profileData);
            case TEACHER:
                return validateTeacherProfile(profileData);
            case EMPLOYEE:
                return validateEmployeeProfile(profileData);
            case COMMERCE:
                return validateCommerceProfile(profileData);
            default:
                return true; // ADMIN no necesita validación específica
        }
    }

    /**
     * Valida los campos obligatorios para perfil de estudiante
     * Campos requeridos: carrera, semestre, matricula
     */
    private boolean validateStudentProfile(Map<String, Object> profileData) {
        return profileData.containsKey("carrera") &&
                profileData.containsKey("semestre") &&
                profileData.containsKey("matricula");
    }

    /**
     * Valida los campos obligatorios para perfil de profesor
     * Campos requeridos: departamento, nomina, tipoContrato
     */
    private boolean validateTeacherProfile(Map<String, Object> profileData) {
        return profileData.containsKey("departamento") &&
                profileData.containsKey("nomina") &&
                profileData.containsKey("tipoContrato");
    }

    /**
     * Valida los campos obligatorios para perfil de empleado
     * Campos requeridos: departamento, cargo, nomina
     */
    private boolean validateEmployeeProfile(Map<String, Object> profileData) {
        return profileData.containsKey("departamento") &&
                profileData.containsKey("cargo") &&
                profileData.containsKey("nomina");
    }

    /**
     * Valida los campos obligatorios para perfil de comercio
     * Campos requeridos: tipoEstablecimiento, rfc, cuentaBancaria
     */
    private boolean validateCommerceProfile(Map<String, Object> profileData) {
        return profileData.containsKey("tipoEstablecimiento") &&
                profileData.containsKey("rfc") &&
                profileData.containsKey("cuentaBancaria");
    }
}