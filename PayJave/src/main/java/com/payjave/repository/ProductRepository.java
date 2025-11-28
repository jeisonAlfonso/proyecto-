package com.payjave.repository;

import com.payjave.model.Product;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Repositorio para la gestión de productos en el sistema PayJave
 * Implementa el patrón Singleton para asegurar una única instancia
 * Utiliza estructuras concurrentes para acceso seguro en múltiples hilos
 */
public class ProductRepository {
    private static ProductRepository instance;              // Instancia única del Singleton
    private final Map<String, Product> productsById;       // Índice rápido por ID de producto
    private final Map<String, List<Product>> productsByCommerce; // Índice por comercio

    /**
     * Constructor privado para el patrón Singleton
     * Inicializa las estructuras de datos concurrentes
     * No inicializa datos demo aquí para evitar conflictos
     */
    private ProductRepository() {
        this.productsById = new ConcurrentHashMap<>();
        this.productsByCommerce = new ConcurrentHashMap<>();
        // NO inicializar datos aquí, se hará después de crear el comercio
        // Esto evita que se creen productos sin comercios existentes
    }

    /**
     * Obtiene la instancia única del repositorio (Singleton)
     * @return Instancia única de ProductRepository
     */
    public static ProductRepository getInstance() {
        if (instance == null) {
            instance = new ProductRepository();
        }
        return instance;
    }

    /**
     * Inicializa datos de prueba para un comercio específico
     * Crea productos de ejemplo para demostración y testing
     * Solo se ejecuta si el comercio no tiene productos existentes
     *
     * @param commerceId ID del comercio para el que crear productos demo
     */
    public void initializeSampleDataForCommerce(String commerceId) {
        // Verificar si el comercio ya tiene productos para evitar duplicados
        if (productsByCommerce.containsKey(commerceId) && !productsByCommerce.get(commerceId).isEmpty()) {
            return; // Ya tiene productos, no inicializar de nuevo
        }

        // ========== CREACIÓN DE PRODUCTOS DE EJEMPLO ==========

        // Producto 1: Café Americano
        Product product1 = new Product("Café Americano", "Café negro americano premium", 4500, 50, "Bebidas", commerceId);
        product1.setId("prod-" + commerceId + "-001"); // ID único basado en comercio

        // Producto 2: Sándwich de Pollo
        Product product2 = new Product("Sándwich de Pollo", "Sándwich de pollo con vegetales frescos", 12000, 25, "Comida", commerceId);
        product2.setId("prod-" + commerceId + "-002");

        // Producto 3: Agua Mineral
        Product product3 = new Product("Agua Mineral", "Agua mineral 500ml", 2500, 100, "Bebidas", commerceId);
        product3.setId("prod-" + commerceId + "-003");

        // Producto 4: Té Verde
        Product product4 = new Product("Té Verde", "Té verde natural con miel", 3800, 30, "Bebidas", commerceId);
        product4.setId("prod-" + commerceId + "-004");

        // Producto 5: Ensalada César
        Product product5 = new Product("Ensalada César", "Ensalada fresca con pollo y aderezo césar", 15000, 15, "Comida", commerceId);
        product5.setId("prod-" + commerceId + "-005");

        // Producto 6: Pastel de Chocolate
        Product product6 = new Product("Pastel de Chocolate", "Rebanada de pastel de chocolate", 8000, 20, "Postres", commerceId);
        product6.setId("prod-" + commerceId + "-006");

        // Producto 7: Jugo de Naranja
        Product product7 = new Product("Jugo de Naranja", "Jugo natural de naranja", 5000, 40, "Bebidas", commerceId);
        product7.setId("prod-" + commerceId + "-007");

        // Producto 8: Bagel con Queso
        Product product8 = new Product("Bagel con Queso", "Bagel tostado con queso crema", 7000, 35, "Comida", commerceId);
        product8.setId("prod-" + commerceId + "-008");

        // Guardar todos los productos en el repositorio
        save(product1);
        save(product2);
        save(product3);
        save(product4);
        save(product5);
        save(product6);
        save(product7);
        save(product8);

        System.out.println("=== PRODUCTOS DEMO CARGADOS PARA COMERCIO: " + commerceId + " ===");
        System.out.println("Total productos: " + productsByCommerce.get(commerceId).size());
    }

    /**
     * Obtiene todos los productos de un comercio específico
     * Los productos se devuelven ordenados alfabéticamente por nombre
     *
     * @param commerceId ID del comercio a consultar
     * @return Lista de productos del comercio, ordenada por nombre
     */
    public List<Product> findByCommerceId(String commerceId) {
        return productsByCommerce.getOrDefault(commerceId, new ArrayList<>())
                .stream()
                .sorted(Comparator.comparing(Product::getName)) // Ordenar por nombre
                .collect(Collectors.toList());
    }

    /**
     * Obtiene solo los productos disponibles (con stock) de un comercio
     * Filtra productos sin stock y los ordena alfabéticamente
     *
     * @param commerceId ID del comercio a consultar
     * @return Lista de productos disponibles, ordenada por nombre
     */
    public List<Product> findAvailableByCommerceId(String commerceId) {
        return productsByCommerce.getOrDefault(commerceId, new ArrayList<>())
                .stream()
                .filter(Product::hasStock) // Solo productos con stock
                .sorted(Comparator.comparing(Product::getName))
                .collect(Collectors.toList());
    }

    /**
     * Busca un producto por su ID único
     *
     * @param id ID del producto a buscar
     * @return Optional con el producto si existe, vacío si no
     */
    public Optional<Product> findById(String id) {
        return Optional.ofNullable(productsById.get(id));
    }

    /**
     * Guarda o actualiza un producto en el repositorio
     * Mantiene sincronizados ambos índices (por ID y por comercio)
     *
     * @param product Producto a guardar
     * @return true si se guardó exitosamente, false si hay error
     */
    public boolean save(Product product) {
        // Validaciones básicas
        if (product == null || product.getId() == null) {
            return false;
        }

        // Guardar en índice por ID
        productsById.put(product.getId(), product);

        // Actualizar índice por comercio
        String commerceId = product.getCommerceId();
        if (!productsByCommerce.containsKey(commerceId)) {
            productsByCommerce.put(commerceId, new ArrayList<>());
        }

        List<Product> commerceProducts = productsByCommerce.get(commerceId);
        // Remover si ya existe (para actualizar)
        commerceProducts.removeIf(p -> p.getId().equals(product.getId()));
        commerceProducts.add(product);

        return true;
    }

    /**
     * Elimina un producto del repositorio
     * Remueve el producto de ambos índices
     *
     * @param id ID del producto a eliminar
     * @return true si se eliminó, false si no existía
     */
    public boolean delete(String id) {
        Product product = productsById.remove(id);
        if (product != null) {
            String commerceId = product.getCommerceId();
            if (productsByCommerce.containsKey(commerceId)) {
                productsByCommerce.get(commerceId).removeIf(p -> p.getId().equals(id));
            }
            return true;
        }
        return false;
    }

    /**
     * Obtiene el número total de productos de un comercio
     *
     * @param commerceId ID del comercio
     * @return Cantidad total de productos (incluyendo sin stock)
     */
    public int getTotalProductsByCommerce(String commerceId) {
        return productsByCommerce.getOrDefault(commerceId, new ArrayList<>()).size();
    }

    /**
     * Obtiene el número de productos disponibles de un comercio
     *
     * @param commerceId ID del comercio
     * @return Cantidad de productos con stock disponible
     */
    public int getAvailableProductsByCommerce(String commerceId) {
        return (int) productsByCommerce.getOrDefault(commerceId, new ArrayList<>())
                .stream()
                .filter(Product::hasStock) // Solo productos con stock
                .count();
    }
}