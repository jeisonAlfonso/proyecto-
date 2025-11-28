package com.payjave.model;

import java.util.Arrays;
import java.util.List;

/**
 * Clase utilitaria que define las restricciones y permisos por rol
 * Centraliza la lógica de autorización del sistema PayJave
 */
public class RoleRestriction {

    /**
     * Obtiene la lista de funcionalidades permitidas para un rol específico
     * Define qué acciones puede realizar cada tipo de usuario
     *
     * @param role Rol del usuario a consultar
     * @return Lista de strings describiendo las funcionalidades permitidas
     */
    public static List<String> getAllowedFeatures(Role role) {
        switch (role) {
            case STUDENT:
                return Arrays.asList(
                        "Pagar matrícula semestral",           // Pago de matrícula académica
                        "Pagar derechos de grado",             // Pago de trámites de grado
                        "Recargar saldo para comedor/tienda",  // Recarga de saldo para consumo
                        "Ver historial de pagos",              // Consulta de transacciones propias
                        "Descargar comprobantes"               // Descarga de recibos de pago
                );

            case TEACHER:
                return Arrays.asList(
                        "Pagar cuotas de asociación",          // Pago de cuotas docentes
                        "Configurar descuentos por nómina",    // Configuración de deducciones
                        "Pagar servicios (estacionamiento, etc.)", // Pago de servicios adicionales
                        "Ver recibos de nómina",               // Consulta de comprobantes de pago
                        "Acceso a fondos de investigación"     // Gestión de fondos académicos
                );

            case EMPLOYEE:
                return Arrays.asList(
                        "Aprobar pagos pendientes",            // Autorización de transacciones
                        "Generar reportes de recaudación",     // Reportes financieros
                        "Ver dashboard financiero",            // Panel de control administrativo
                        "Administrar cuentas morosas",         // Gestión de deudores
                        "Configurar fechas límite de pago",    // Configuración de plazos
                        "Autorizar planes de pago"             // Aprobación de pagos diferidos
                );

            case COMMERCE:
                return Arrays.asList(
                        "Ver transacciones de su establecimiento", // Consulta de ventas propias
                        "Generar reportes de ventas diarias",  // Reportes de actividad comercial
                        "Administrar menú/precios",            // Gestión de productos y precios
                        "Solicitar retiro de fondos",          // Solicitud de transferencias
                        "Ver comisiones y deducciones",        // Consulta de cargos por servicio
                        "Gestionar inventario de productos",   // NUEVA FUNCIONALIDAD: Control de stock
                        "Ver listado de productos con stock"   // NUEVA FUNCIONALIDAD: Consulta de inventario
                );

            case ADMIN:
                return Arrays.asList(
                        "Todas las funcionalidades del sistema", // Acceso completo
                        "Administrar usuarios",                // Gestión de cuentas de usuario
                        "Configurar sistema",                  // Configuración global
                        "Ver reportes globales",               // Reportes consolidados
                        "Gestionar todos los inventarios"      // Control total de inventarios
                );

            default:
                return Arrays.asList(); // Lista vacía para roles no definidos
        }
    }

    /**
     * Obtiene la lista de funcionalidades restringidas para un rol específico
     * Define qué acciones NO puede realizar cada tipo de usuario
     *
     * @param role Rol del usuario a consultar
     * @return Lista de strings describiendo las funcionalidades restringidas
     */
    public static List<String> getRestrictedFeatures(Role role) {
        switch (role) {
            case STUDENT:
                return Arrays.asList(
                        "Aprobar pagos de otros",              // Sin privilegios administrativos
                        "Ver reportes financieros"             // Sin acceso a datos financieros globales
                );

            case TEACHER:
                return Arrays.asList(
                        "Administrar cuentas de estudiantes",  // Sin gestión de usuarios
                        "Aprobar reembolsos"                   // Sin autorización de devoluciones
                );

            case EMPLOYEE:
                return Arrays.asList(
                        "Modificar comisiones de comercios"    // Sin modificación de tasas comerciales
                );

            case COMMERCE:
                return Arrays.asList(
                        "Acceder a datos de otros comercios",  // Aislamiento de datos comerciales
                        "Modificar tasas de comisión"          // Sin control sobre comisiones
                );

            case ADMIN:
                return Arrays.asList(); // Sin restricciones para administradores

            default:
                return Arrays.asList(); // Lista vacía para roles no definidos
        }
    }

    /**
     * Verifica si una funcionalidad específica está permitida para un rol
     *
     * @param role Rol del usuario a verificar
     * @param feature Funcionalidad a comprobar
     * @return true si la funcionalidad está permitida, false en caso contrario
     */
    public static boolean isFeatureAllowed(Role role, String feature) {
        return getAllowedFeatures(role).contains(feature);
    }
}