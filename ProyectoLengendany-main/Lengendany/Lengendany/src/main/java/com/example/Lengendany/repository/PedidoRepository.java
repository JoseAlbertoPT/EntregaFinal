package com.example.Lengendany.repository;

import com.example.Lengendany.models.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    // Buscar pedidos por usuario
    List<Pedido> findByUsuarioIdOrderByFechaPedidoDesc(Long usuarioId);

    // Buscar por número de pedido
    Optional<Pedido> findByNumeroPedido(String numeroPedido);

    // Buscar por estado
    List<Pedido> findByEstado(String estado);

    // Buscar pedidos de un usuario por estado
    List<Pedido> findByUsuarioIdAndEstado(Long usuarioId, String estado);

    List<Pedido> findByUsuarioId (Long usuarioId);
}