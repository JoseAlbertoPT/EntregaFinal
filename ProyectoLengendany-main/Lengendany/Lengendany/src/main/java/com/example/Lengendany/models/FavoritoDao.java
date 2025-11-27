package com.example.Lengendany.models;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface FavoritoDao extends JpaRepository<Favoritos, Long> {

    List<Favoritos> findByUsuarioId(Long usuarioId);

    List<Favoritos> findByProducto(Producto producto);

    boolean existsByProductoId(Long productoId);

    boolean existsByProductoIdAndUsuarioId(Long productoId, Long usuarioId);

    Optional<Favoritos> findByProductoIdAndUsuarioId(Long productoId, Long usuarioId);

    long countByProductoId(Long productoId);

    List<Favoritos> findAllByOrderByFechaAgregadoDesc();

    List<Favoritos> findByUsuarioIdOrderByFechaAgregadoDesc(Long usuarioId);
}