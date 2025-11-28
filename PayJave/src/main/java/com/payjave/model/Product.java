package com.payjave.model;

import java.time.LocalDateTime;

/**
 * Clase que representa un producto en el inventario de un comercio
 * Contiene información de productos vendidos en establecimientos universitarios
 */
public class Product {
    private String id;                  // Identificador único del producto
    private String name;                // Nombre del producto
    private String description;         // Descripción detallada
    private double price;               // Precio de venta
    private int stock;                  // Cantidad disponible en inventario
    private String category;            // Categoría del producto
    private String commerceId;          // ID del comercio dueño del producto
    private boolean available;          // Estado de disponibilidad
    private LocalDateTime createdAt;    // Fecha de creación del registro
    private LocalDateTime updatedAt;    // Fecha de última actualización

    /**
     * Constructor por defecto que inicializa valores temporales y estado
     */
    public Product() {
        this.createdAt = LocalDateTime.now(); // Momento actual como creación
        this.updatedAt = LocalDateTime.now(); // Inicialmente igual a creación
        this.available = true; // Disponible por defecto
    }

    /**
     * Constructor completo para crear productos con datos específicos
     * @param name Nombre del producto
     * @param description Descripción del producto
     * @param price Precio de venta
     * @param stock Cantidad inicial en inventario
     * @param category Categoría del producto
     * @param commerceId ID del comercio dueño
     */
    public Product(String name, String description, double price, int stock, String category, String commerceId) {
        this(); // Llama al constructor por defecto
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.category = category;
        this.commerceId = commerceId;
    }

    // ========== MÉTODOS GETTER Y SETTER ==========

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    /**
     * @return Cantidad actual en inventario
     */
    public int getStock() { return stock; }

    /**
     * @param stock Nueva cantidad en inventario, actualiza automáticamente updatedAt
     */
    public void setStock(int stock) {
        this.stock = stock;
        this.updatedAt = LocalDateTime.now(); // Actualiza timestamp al modificar stock
    }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getCommerceId() { return commerceId; }
    public void setCommerceId(String commerceId) { this.commerceId = commerceId; }

    /**
     * @return true si el producto está disponible y tiene stock, false en caso contrario
     */
    public boolean isAvailable() { return available && stock > 0; }

    /**
     * @param available Estado de disponibilidad a asignar
     */
    public void setAvailable(boolean available) { this.available = available; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // ========== MÉTODOS DE NEGOCIO ==========

    /**
     * Verifica si el producto tiene stock disponible
     * @return true si hay stock y está disponible, false en caso contrario
     */
    public boolean hasStock() {
        return stock > 0 && available;
    }

    /**
     * Reduce el stock del producto en la cantidad especificada
     * Solo ejecuta la reducción si hay suficiente stock disponible
     * Actualiza automáticamente la fecha de modificación
     *
     * @param quantity Cantidad a reducir del stock
     */
    public void decreaseStock(int quantity) {
        if (this.stock >= quantity) {
            this.stock -= quantity;
            this.updatedAt = LocalDateTime.now(); // Actualiza timestamp
        }
    }

    /**
     * Aumenta el stock del producto en la cantidad especificada
     * Actualiza automáticamente la fecha de modificación
     *
     * @param quantity Cantidad a agregar al stock
     */
    public void increaseStock(int quantity) {
        this.stock += quantity;
        this.updatedAt = LocalDateTime.now(); // Actualiza timestamp
    }
}