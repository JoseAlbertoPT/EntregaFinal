package com.example.Lengendany.repository;

import com.example.Lengendany.models.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    // Buscar por SKU
    Optional<Producto> findBySku(String sku);

    // Verificar si existe por SKU
    boolean existsBySku(String sku);

    // Buscar por nombre (opcional)
    Optional<Producto> findByNombre(String nombre);
}