package com.example.Lengendany.repository;

import com.example.Lengendany.models.Favoritos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

    @Repository
    public interface FavoritoRepository extends JpaRepository<Favoritos, Long> {

        // Verificar si existe un favorito por productoId
        boolean existsByProductoId(Long productoId);

        // Si tienes campo de usuario, agrega:
        // List<Favoritos> findByUsuarioId(Long usuarioId);
        // boolean existsByProductoIdAndUsuarioId(Long productoId, Long usuarioId);
    }