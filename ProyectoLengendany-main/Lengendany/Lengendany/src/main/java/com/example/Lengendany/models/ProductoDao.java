package com.example.Lengendany.models;

import com.example.Lengendany.models.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductoDao extends JpaRepository<Producto, Long> {

    // Métodos básicos heredados de JpaRepository:
    // - findAll() - Lista todos los productos
    // - findById(Long id) - Busca por ID
    // - save(Producto) - Guarda o actualiza
    // - delete(Producto) - Elimina
    // - count() - Cuenta total de productos

    // ===== MÉTODOS PERSONALIZADOS ADICIONALES =====

    /**
     * Busca un producto por su SKU
     */
    Optional<Producto> findBySku(String sku);

    /**
     * Busca productos por nombre (búsqueda parcial, no case-sensitive)
     */
    List<Producto> findByNombreContainingIgnoreCase(String nombre);

    /**
     * Busca productos por descripción
     */
    List<Producto> findByProductoContainingIgnoreCase(String descripcion);

    /**
     * Busca productos con inventario menor o igual a cierto valor
     */
    List<Producto> findByInventarioLessThanEqual(Integer inventario);

    /**
     * Busca productos con precio entre un rango
     */
    List<Producto> findByPrecioBetween(Double precioMin, Double precioMax);

    /**
     * Busca productos con inventario mayor a cero
     */
    @Query("SELECT p FROM Producto p WHERE p.inventario > 0")
    List<Producto> findProductosDisponibles();

    /**
     * Busca productos con inventario bajo (menor o igual a 5)
     */
    @Query("SELECT p FROM Producto p WHERE p.inventario <= 5 AND p.inventario > 0")
    List<Producto> findProductosConInventarioBajo();

    /**
     * Busca productos sin stock
     */
    @Query("SELECT p FROM Producto p WHERE p.inventario = 0 OR p.inventario IS NULL")
    List<Producto> findProductosSinStock();

    /**
     * Busca productos ordenados por precio descendente
     */
    List<Producto> findAllByOrderByPrecioDesc();

    /**
     * Busca productos ordenados por nombre ascendente
     */
    List<Producto> findAllByOrderByNombreAsc();

    /**
     * Busca productos ordenados por inventario ascendente
     */
    List<Producto> findAllByOrderByInventarioAsc();

    /**
     * Cuenta productos con inventario bajo
     */
    @Query("SELECT COUNT(p) FROM Producto p WHERE p.inventario <= 5 AND p.inventario > 0")
    Long countProductosConInventarioBajo();

    /**
     * Verifica si existe un producto con cierto SKU
     */
    boolean existsBySku(String sku);

    /**
     * Busca productos más caros que cierto precio
     */
    List<Producto> findByPrecioGreaterThan(Double precio);

    /**
     * Busca productos más baratos que cierto precio
     */
    List<Producto> findByPrecioLessThan(Double precio);

    /**
     * Búsqueda personalizada por múltiples criterios
     */
    @Query("SELECT p FROM Producto p WHERE " +
            "(:nombre IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))) AND " +
            "(:precioMin IS NULL OR p.precio >= :precioMin) AND " +
            "(:precioMax IS NULL OR p.precio <= :precioMax) AND " +
            "(:inventarioMin IS NULL OR p.inventario >= :inventarioMin)")
    List<Producto> buscarConFiltros(
            @Param("nombre") String nombre,
            @Param("precioMin") Double precioMin,
            @Param("precioMax") Double precioMax,
            @Param("inventarioMin") Integer inventarioMin
    );
}