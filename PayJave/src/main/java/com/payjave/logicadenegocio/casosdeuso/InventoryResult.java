package com.payjave.logicadenegocio.casosdeuso;

import com.payjave.model.Product;
import java.util.List;

/**
 * Clase que representa el resultado de operaciones de inventario
 * Sigue el patrón de diseño Result para manejar respuestas de operaciones
 */
public class InventoryResult {
    private boolean success;      // Indica si la operación fue exitosa
    private String message;       // Mensaje descriptivo del resultado
    private List<Product> products; // Lista de productos obtenidos (puede ser null)

    /**
     * Constructor para resultados sin lista de productos
     * Útil para operaciones fallidas o que no requieren retornar datos
     */
    public InventoryResult(boolean success, String message) {
        this(success, message, null);
    }

    /**
     * Constructor completo para resultados con lista de productos
     */
    public InventoryResult(boolean success, String message, List<Product> products) {
        this.success = success;
        this.message = message;
        this.products = products;
    }

    // ========== MÉTODOS GETTER ==========

    /**
     * @return true si la operación fue exitosa, false en caso contrario
     */
    public boolean isSuccess() { return success; }

    /**
     * @return Mensaje descriptivo del resultado de la operación
     */
    public String getMessage() { return message; }

    /**
     * @return Lista de productos obtenidos, puede ser null si no hay productos
     */
    public List<Product> getProducts() { return products; }

    /**
     * @return Número de productos en la lista, 0 si la lista es null
     */
    public int getProductCount() { return products != null ? products.size() : 0; }
}