package com.example.Lengendany.services;
import com.example.Lengendany.models.Favoritos;
import java.util.List;

/**
 * Interfaz de servicio para gestión de favoritos
 */
public interface IFavoritoService {

    // Agregar a favoritos
    Favoritos agregarFavorito(Long productoId);
    Favoritos agregarFavorito(Long productoId, Long usuarioId);

    // Eliminar de favoritos
    void eliminarFavorito(Long favoritoId);
    void eliminarFavoritoPorProducto(Long productoId);
    void eliminarFavoritoPorProductoYUsuario(Long productoId, Long usuarioId);

    // Listar favoritos
    List<Favoritos> listarFavoritos();
    List<Favoritos> listarFavoritosPorUsuario(Long usuarioId);

    // Verificaciones
    boolean esFavorito(Long productoId);
    boolean esFavorito(Long productoId, Long usuarioId);

    // Otros
    long contarFavoritos(Long productoId);
    Favoritos encontrarFavorito(Long id);
}