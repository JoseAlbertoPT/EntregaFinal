
package com.example.Lengendany.repository;

import com.example.Lengendany.models.Carrito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarritoRepository extends JpaRepository<Carrito, Long> {

    /**
     * Buscar todos los items del carrito de un usuario
     */
    List<Carrito> findByUsuarioId(Long usuarioId);

    /**
     * Eliminar todos los items del carrito de un usuario
     */
    void deleteByUsuarioId(Long usuarioId);

    /**
     * Contar items en el carrito de un usuario
     */
    long countByUsuarioId(Long usuarioId);
}