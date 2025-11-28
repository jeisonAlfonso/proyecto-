package com.payjave.logicadenegocio.casosdeuso;

import com.payjave.model.Role;

/**
 * Caso de uso para asignar roles automáticamente basado en el email del usuario
 * Implementa lógica de asignación inteligente según patrones en el email
 */
public class AssignRoleUseCase {

    /**
     * Asigna un rol automáticamente basado en patrones en el email del usuario
     * Esta función se usa cuando el usuario no selecciona un rol explícitamente
     *
     * @param email Email del usuario para analizar
     * @return Role asignado automáticamente
     */
    public Role execute(String email) {
        if (email == null) {
            return Role.STUDENT; // Valor por defecto para emails nulos
        }

        String emailLower = email.toLowerCase();

        // Lógica de asignación de roles basada en patrones de email
        // Los patrones buscan palabras clave que indiquen la función del usuario

        if (emailLower.contains("admin") || emailLower.contains("administrador")) {
            return Role.ADMIN;
        } else if (emailLower.contains("comercio") ||
                emailLower.contains("tienda") ||
                emailLower.contains("cafeteria") ||
                emailLower.contains("papeleria") ||
                emailLower.contains("ventas")) {
            return Role.COMMERCE;
        } else if (emailLower.contains("docente") ||
                emailLower.contains("profesor") ||
                emailLower.contains("teacher") ||
                emailLower.contains("facultad")) {
            return Role.TEACHER;
        } else if (emailLower.contains("funcionario") ||
                emailLower.contains("empleado") ||
                emailLower.contains("staff") ||
                emailLower.contains("administrativo")) {
            return Role.EMPLOYEE;
        } else {
            return Role.STUDENT; // Rol por defecto para emails sin patrones específicos
        }
    }

    /**
     * Valida si un rol solicitado es apropiado para el email del usuario
     * Previene que usuarios se asignen roles inapropiados manualmente
     *
     * @param email Email del usuario a validar
     * @param requestedRole Rol que el usuario está solicitando
     * @return true si el rol es válido para el email, false en caso contrario
     */
    public boolean validateRoleAssignment(String email, Role requestedRole) {
        Role assignedRole = execute(email);

        // Solo administradores pueden asignar roles manualmente
        // y solo si su email contiene "admin"
        if (requestedRole == Role.ADMIN) {
            return email.contains("admin");
        }

        // Para otros roles, debe coincidir con la asignación automática
        return assignedRole == requestedRole;
    }
}