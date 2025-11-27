package com.example.Lengendany.services;

import com.example.Lengendany.models.Favoritos;
import com.example.Lengendany.repository.FavoritoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FavoritoService {

    @Autowired
    private FavoritoRepository favoritoRepository;

    // Listar todos los favoritos de un usuario
    public List<Favoritos> listarFavoritosPorUsuario(Long usuarioId) {
        // Si no tienes campo usuarioId en Favoritos, usa findAll()
        return favoritoRepository.findAll();
        // Si tienes usuarioId en tu modelo: return favoritoRepository.findByUsuarioId(usuarioId);
    }

    // Guardar o actualizar favorito
    public Favoritos guardarFavorito(Favoritos favorito) {
        return favoritoRepository.save(favorito);
    }

    // Obtener favorito por ID
    public Favoritos obtenerFavoritoPorId(Long id) {
        return favoritoRepository.findById(id).orElse(null);
    }

    // Eliminar favorito
    public void eliminarFavorito(Long id) {
        favoritoRepository.deleteById(id);
    }

    // Verificar si un producto ya está en favoritos
    public boolean existeFavorito(Long productoId) {
        return favoritoRepository.existsByProductoId(productoId);
    }
}