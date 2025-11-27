package com.example.Lengendany.services;

import com.example.Lengendany.models.Favoritos;
import com.example.Lengendany.models.FavoritoDao;
import com.example.Lengendany.models.Producto;
import com.example.Lengendany.models.ProductoDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

@Service("favoritoServiceImpl")
public class FavoritoServiceImpl implements IFavoritoService {

    @Autowired
    private FavoritoDao favoritoDao;

    @Autowired
    private ProductoDao productoDao;

    private static final Long USUARIO_DEFAULT = 1L;

    @Override
    @Transactional
    public Favoritos agregarFavorito(Long productoId) {
        return agregarFavorito(productoId, USUARIO_DEFAULT);
    }

    @Override
    @Transactional
    public Favoritos agregarFavorito(Long productoId, Long usuarioId) {
        try {
            System.out.println("🔍 Verificando si existe favorito para producto: " + productoId);

            // Verificar si ya existe
            if (favoritoDao.existsByProductoIdAndUsuarioId(productoId, usuarioId)) {
                System.out.println("ℹ️ El producto ya está en favoritos");
                return favoritoDao.findByProductoIdAndUsuarioId(productoId, usuarioId).orElse(null);
            }

            System.out.println("🔍 Buscando producto con ID: " + productoId);

            // Buscar el producto
            Producto producto = productoDao.findById(productoId)
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + productoId));

            System.out.println("✅ Producto encontrado: " + producto.getNombre());

            // Crear el favorito
            Favoritos favorito = new Favoritos();
            favorito.setProducto(producto);
            favorito.setUsuarioId(usuarioId);
            favorito.setFechaAgregado(LocalDateTime.now());

            Favoritos saved = favoritoDao.save(favorito);
            System.out.println("✅ Favorito guardado con ID: " + saved.getId());

            return saved;
        } catch (Exception e) {
            System.err.println("❌ Error al agregar favorito: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al agregar a favoritos: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public void eliminarFavorito(Long favoritoId) {
        try {
            System.out.println("🗑️ Eliminando favorito con ID: " + favoritoId);

            if (favoritoDao.existsById(favoritoId)) {
                favoritoDao.deleteById(favoritoId);
                System.out.println("✅ Favorito eliminado: " + favoritoId);
            } else {
                System.out.println("⚠️ Favorito no encontrado: " + favoritoId);
            }
        } catch (Exception e) {
            System.err.println("❌ Error al eliminar favorito: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al eliminar favorito: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public void eliminarFavoritoPorProducto(Long productoId) {
        eliminarFavoritoPorProductoYUsuario(productoId, USUARIO_DEFAULT);
    }

    @Override
    @Transactional
    public void eliminarFavoritoPorProductoYUsuario(Long productoId, Long usuarioId) {
        try {
            System.out.println("🗑️ Buscando favorito para eliminar - Producto: " + productoId + ", Usuario: " + usuarioId);

            favoritoDao.findByProductoIdAndUsuarioId(productoId, usuarioId)
                    .ifPresentOrElse(
                            favorito -> {
                                favoritoDao.delete(favorito);
                                System.out.println("✅ Favorito eliminado para producto: " + productoId);
                            },
                            () -> System.out.println("⚠️ No se encontró favorito para eliminar")
                    );
        } catch (Exception e) {
            System.err.println("❌ Error al eliminar favorito por producto: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al eliminar favorito: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Favoritos> listarFavoritos() {
        return listarFavoritosPorUsuario(USUARIO_DEFAULT);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Favoritos> listarFavoritosPorUsuario(Long usuarioId) {
        try {
            System.out.println("📋 Listando favoritos para usuario: " + usuarioId);

            List<Favoritos> favoritos = favoritoDao.findByUsuarioIdOrderByFechaAgregadoDesc(usuarioId);
            System.out.println("✅ Favoritos encontrados: " + favoritos.size());

            return favoritos;
        } catch (Exception e) {
            System.err.println("❌ Error al listar favoritos: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean esFavorito(Long productoId) {
        return esFavorito(productoId, USUARIO_DEFAULT);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean esFavorito(Long productoId, Long usuarioId) {
        try {
            boolean existe = favoritoDao.existsByProductoIdAndUsuarioId(productoId, usuarioId);
            System.out.println("🔍 ¿Es favorito producto " + productoId + "? " + existe);
            return existe;
        } catch (Exception e) {
            System.err.println("❌ Error al verificar favorito: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public long contarFavoritos(Long productoId) {
        try {
            long count = favoritoDao.countByProductoId(productoId);
            System.out.println("📊 Contando favoritos para producto " + productoId + ": " + count);
            return count;
        } catch (Exception e) {
            System.err.println("❌ Error al contar favoritos: " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Favoritos encontrarFavorito(Long id) {
        try {
            System.out.println("🔍 Buscando favorito con ID: " + id);
            return favoritoDao.findById(id).orElse(null);
        } catch (Exception e) {
            System.err.println("❌ Error al encontrar favorito: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}