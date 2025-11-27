package com.example.Lengendany.models;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "pedidos")
@Data
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(name = "numero_pedido", unique = true, nullable = false, length = 50)
    private String numeroPedido;

    // Dirección de envío
    @Column(name = "direccion_nombre", nullable = false)
    private String direccionNombre;

    @Column(name = "direccion_telefono", nullable = false, length = 20)
    private String direccionTelefono;

    @Column(name = "direccion_calle", nullable = false)
    private String direccionCalle;

    @Column(name = "direccion_num_ext", nullable = false, length = 10)
    private String direccionNumExt;

    @Column(name = "direccion_num_int", length = 10)
    private String direccionNumInt;

    @Column(name = "direccion_colonia", nullable = false, length = 100)
    private String direccionColonia;

    @Column(name = "direccion_ciudad", nullable = false, length = 100)
    private String direccionCiudad;

    @Column(name = "direccion_estado", nullable = false, length = 100)
    private String direccionEstado;

    @Column(name = "direccion_cp", nullable = false, length = 10)
    private String direccionCp;

    @Column(name = "direccion_referencias", columnDefinition = "TEXT")
    private String direccionReferencias;

    // Método de pago
    @Column(name = "metodo_pago", nullable = false, length = 50)
    private String metodoPago;

    @Column(name = "numero_tarjeta", length = 20)
    private String numeroTarjeta;

    @Column(name = "nombre_titular")
    private String nombreTitular;

    @Column(name = "banco", length = 100)
    private String banco;

    // Totales
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "costo_envio", precision = 10, scale = 2)
    private BigDecimal costoEnvio = new BigDecimal("500.00");

    @Column(precision = 10, scale = 2)
    private BigDecimal descuento = BigDecimal.ZERO;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    // Estado
    @Column(length = 50)
    private String estado = "PENDIENTE";

    @Column(name = "notas_cliente", columnDefinition = "TEXT")
    private String notasCliente;

    // Fechas
    @Column(name = "fecha_pedido")
    private LocalDateTime fechaPedido;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    //  CAMPO NUEVO: Lista de detalles del pedido
    // @Transient significa que NO se guarda en la base de datos
    // Solo se usa para pasar los datos a la vista
    @Transient
    private List<PedidoDetalle> detalles;

    @PrePersist
    protected void onCreate() {
        fechaPedido = LocalDateTime.now();
        fechaActualizacion = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        fechaActualizacion = LocalDateTime.now();
    }
}