package com.example.appdelicia01.domain.model;

import java.util.Objects; // Asegúrate de tener esta importación

public class Product {
    private final String id, name;
    private final double price;
    private final String
            imageUrl;
    private int imageResId;

    public Product(String id, String name, double price, String imageUrl, int imageResId) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.imageUrl = imageUrl;
        this.imageResId = imageResId;
    }

    public Product(String id, String name, double price, int imageResId) {
        this(id, name, price, null, imageResId); // llama al constructor principal
    }


    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public int getImageResId() {
        return imageResId;
    }

    // Métodos equals() y hashCode() agregados aquí
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        // Verifica si el objeto es nulo o si las clases no coinciden
        if (o == null || getClass() != o.getClass()) return false;
        // Convierte el objeto a tipo Product
        Product product = (Product) o;
        // Compara los 'id' de los productos para determinar la igualdad
        // Objects.equals maneja de forma segura los casos donde 'id' podría ser null
        return Objects.equals(id, product.id);
    }

    @Override
    public int hashCode() {
        // Genera un código hash basado en el 'id' del producto
        // Objects.hash maneja de forma segura los casos donde 'id' podría ser null
        return Objects.hash(id);
    }
}
