package com.example.Lengendany.models;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "producto")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 100)
    private String sku;

    @Column(nullable = false, length = 255)
    private String nombre;

    @Column(length = 255)
    private String producto; // Descripción

    @Column
    private Integer inventario;

    @Column(precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(length = 255)
    private String imagenes;

    // Constructor vacío
    public Producto() {
        this.inventario = 0;
        this.precio = BigDecimal.ZERO;
    }

    // Constructor con parámetros
    public Producto(String sku, String nombre, String producto, Integer inventario, BigDecimal precio, String imagenes) {
        this.sku = sku;
        this.nombre = nombre;
        this.producto = producto;
        this.inventario = inventario;
        this.precio = precio;
        this.imagenes = imagenes;
    }

    //  MÉTODO NUEVO PARA MANEJAR RUTAS DE IMÁGENES
    public String getRutaImagenCompleta() {
        if (this.imagenes == null || this.imagenes.trim().isEmpty()) {
            return "/static/img/default-car.jpg"; // Imagen por defecto
        }

        // Si ya tiene la ruta completa o es una URL, devolverla tal cual
        if (this.imagenes.startsWith("/static") ||
                this.imagenes.startsWith("http://") ||
                this.imagenes.startsWith("https://")) {
            return this.imagenes;
        }

        // Si es solo el nombre del archivo, construir la ruta completa
        // Ejemplo: "SilviaS15002.jpg" → "/static/img/SilviaS15002.jpg"
        String nombreArchivo = this.imagenes;

        // Si no tiene extensión, agregar .jpg por defecto
        if (!nombreArchivo.contains(".")) {
            nombreArchivo += ".jpg";
        }

        return "/static/img/" + nombreArchivo;
    }

    //  MÉTODO PARA OBTENER SOLO EL NOMBRE DEL ARCHIVO
    public String getNombreImagen() {
        if (this.imagenes == null || this.imagenes.trim().isEmpty()) {
            return "default-car.jpg";
        }

        // Si es una URL completa, extraer el nombre del archivo
        if (this.imagenes.contains("/")) {
            String[] partes = this.imagenes.split("/");
            return partes[partes.length - 1];
        }

        return this.imagenes;
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getProducto() {
        return producto;
    }

    public void setProducto(String producto) {
        this.producto = producto;
    }

    public Integer getInventario() {
        return inventario;
    }

    public void setInventario(Integer inventario) {
        this.inventario = inventario;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public String getImagenes() {
        return imagenes;
    }

    public void setImagenes(String imagenes) {
        this.imagenes = imagenes;
    }

    @Override
    public String toString() {
        return "Producto{" +
                "id=" + id +
                ", sku='" + sku + '\'' +
                ", nombre='" + nombre + '\'' +
                ", producto='" + producto + '\'' +
                ", inventario=" + inventario +
                ", precio=" + precio +
                ", imagenes='" + imagenes + '\'' +
                '}';
    }
}