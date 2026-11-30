package com.libreria.alejandria.model;

import java.io.Serializable;

public class ItemCarrito implements Serializable {

    private Long libroId;
    private String titulo;
    private String imagen;
    private double precio;
    private int cantidad;
    private int stock;

    public ItemCarrito(Long libroId, String titulo, String imagen, double precio, int stock) {
        this.libroId = libroId;
        this.titulo = titulo;
        this.imagen = imagen;
        this.precio = precio;
        this.stock = stock;
        this.cantidad = 0;
    }

    public Long getLibroId() { return libroId; }
    public String getTitulo() { return titulo; }
    public String getImagen() { return imagen; }
    public double getPrecio() { return precio; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public double getSubtotal() { return precio * cantidad; }
}