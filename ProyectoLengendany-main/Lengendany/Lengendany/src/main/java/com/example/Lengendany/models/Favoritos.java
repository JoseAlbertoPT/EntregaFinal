package com.example.Lengendany.models;

import jakarta.persistence.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "favoritos",
        uniqueConstraints = @UniqueConstraint(columnNames = {"producto_id", "usuario_id"}))
public class Favoritos implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(name = "fecha_agregado")
    private LocalDateTime fechaAgregado;

    // Constructor por defecto
    public Favoritos() {
        this.usuarioId = 1L; // Usuario por defecto
        this.fechaAgregado = LocalDateTime.now();
    }

    // Constructor con producto
    public Favoritos(Producto producto) {
        this.producto = producto;
        this.usuarioId = 1L;
        this.fechaAgregado = LocalDateTime.now();
    }

    // Constructor completo
    public Favoritos(Producto producto, Long usuarioId) {
        this.producto = producto;
        this.usuarioId = usuarioId;
        this.fechaAgregado = LocalDateTime.now();
    }

    // Getters y Setters (si no usas Lombok)
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public LocalDateTime getFechaAgregado() {
        return fechaAgregado;
    }

    public void setFechaAgregado(LocalDateTime fechaAgregado) {
        this.fechaAgregado = fechaAgregado;
    }

    @Override
    public String toString() {
        return "Favoritos{" +
                "id=" + id +
                ", producto=" + (producto != null ? producto.getNombre() : "null") +
                ", usuarioId=" + usuarioId +
                ", fechaAgregado=" + fechaAgregado +
                '}';
    }
}