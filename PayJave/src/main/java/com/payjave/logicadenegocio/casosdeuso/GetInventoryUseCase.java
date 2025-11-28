package com.payjave.logicadenegocio.casosdeuso;

import com.payjave.model.Product;
import com.payjave.repository.ProductRepository;
import java.util.List;

/**
 * Caso de uso para la gestión de inventario de comercios
 * Proporciona funcionalidades para obtener inventarios disponibles y completos
 */
public class GetInventoryUseCase {
    private final ProductRepository productRepository;

    /**
     * Constructor que inicializa el repositorio de productos
     * Utiliza el patrón Singleton para asegurar una única instancia del repositorio
     */
    public GetInventoryUseCase() {
        this.productRepository = ProductRepository.getInstance();
    }

    /**
     * Obtiene el inventario disponible de un comercio específico
     * Solo incluye productos con stock disponible
     *
     * @param commerceId ID único del comercio cuyo inventario se consulta
     * @return InventoryResult con el resultado de la operación y los productos disponibles
     */
    public InventoryResult getAvailableInventory(String commerceId) {
        try {
            // Validación básica del parámetro de entrada
            if (commerceId == null || commerceId.trim().isEmpty()) {
                return new InventoryResult(false, "ID de comercio inválido");
            }

            // Inicializar datos de prueba si no existen productos para este comercio
            // Esto asegura que los comercios nuevos tengan datos de ejemplo para trabajar
            if (productRepository.getTotalProductsByCommerce(commerceId) == 0) {
                productRepository.initializeSampleDataForCommerce(commerceId);
            }

            // Obtener productos disponibles (con stock > 0)
            List<Product> availableProducts = productRepository.findAvailableByCommerceId(commerceId);

            if (availableProducts.isEmpty()) {
                return new InventoryResult(true, "No hay productos disponibles en stock", availableProducts);
            }

            // Retornar éxito con el inventario disponible
            return new InventoryResult(true,
                    String.format("Inventario disponible: %d productos", availableProducts.size()),
                    availableProducts);

        } catch (Exception e) {
            // Manejo de excepciones para evitar que errores internos lleguen al usuario
            return new InventoryResult(false, "Error al obtener inventario: " + e.getMessage());
        }
    }

    /**
     * Obtiene el inventario completo de un comercio
     * Incluye todos los productos sin importar su disponibilidad
     * Proporciona estadísticas de disponibilidad
     *
     * @param commerceId ID único del comercio cuyo inventario se consulta
     * @return InventoryResult con el inventario completo y estadísticas
     */
    public InventoryResult getAllInventory(String commerceId) {
        try {
            // Validación del parámetro de entrada
            if (commerceId == null || commerceId.trim().isEmpty()) {
                return new InventoryResult(false, "ID de comercio inválido");
            }

            // Obtener todos los productos del comercio
            List<Product> allProducts = productRepository.findByCommerceId(commerceId);

            // Calcular estadísticas del inventario
            int totalProducts = allProducts.size();
            int availableProducts = productRepository.getAvailableProductsByCommerce(commerceId);

            // Crear mensaje descriptivo con las estadísticas
            String message = String.format("Inventario completo: %d productos (%d disponibles)",
                    totalProducts, availableProducts);

            return new InventoryResult(true, message, allProducts);

        } catch (Exception e) {
            return new InventoryResult(false, "Error al obtener inventario completo: " + e.getMessage());
        }
    }
}