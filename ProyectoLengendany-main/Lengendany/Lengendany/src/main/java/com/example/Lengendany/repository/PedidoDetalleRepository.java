package com.example.Lengendany.repository;

import com.example.Lengendany.models.PedidoDetalle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoDetalleRepository extends JpaRepository<PedidoDetalle, Long> {

    // Buscar detalles por pedido
    List<PedidoDetalle> findByPedidoId(Long pedidoId);

    // Buscar detalles por producto
    List<PedidoDetalle> findByProductoId(Long productoId);
}