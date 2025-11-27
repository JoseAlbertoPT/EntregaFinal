package com.example.Lengendany.services;

import com.example.Lengendany.models.Producto;
import com.example.Lengendany.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    /**
     * 📋 Listar todos los productos
     */
    @Transactional(readOnly = true)
    public List<Producto> listarProductos() {
        try {
            List<Producto> productos = productoRepository.findAll();
            System.out.println("✅ ProductoService: " + productos.size() + " productos encontrados");
            return productos;
        } catch (Exception e) {
            System.err.println("❌ Error al listar productos: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al listar productos", e);
        }
    }

    /**
     * 📋 Alias: listarTodos (compatibilidad)
     */
    @Transactional(readOnly = true)
    public List<Producto> listarTodos() {
        return listarProductos();
    }

    /**
     * 🔍 Obtener producto por ID
     */
    @Transactional(readOnly = true)
    public Producto obtenerProductoPorId(Long id) {
        try {
            System.out.println("🔍 Buscando producto con ID: " + id);

            Producto producto = productoRepository.findById(id).orElse(null);

            if (producto != null) {
                System.out.println("✅ Producto encontrado: " + producto.getNombre());
            } else {
                System.out.println("❌ Producto NO encontrado con ID: " + id);
            }

            return producto;
        } catch (Exception e) {
            System.err.println("❌ Error al buscar producto por ID: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 🔍 Alias: buscarPorId
     */
    @Transactional(readOnly = true)
    public Producto buscarPorId(Long id) {
        return obtenerProductoPorId(id);
    }

    /**
     * 🔍 Encontrar producto (recibe objeto Producto)
     */
    @Transactional(readOnly = true)
    public Producto encontrarProducto(Producto producto) {
        if (producto == null || producto.getId() == null) {
            return null;
        }
        return obtenerProductoPorId(producto.getId());
    }

    /**
     * 🔍 Buscar producto por SKU
     */
    @Transactional(readOnly = true)
    public Producto buscarPorSku(String sku) {
        try {
            return productoRepository.findBySku(sku).orElse(null);
        } catch (Exception e) {
            System.err.println("❌ Error al buscar por SKU: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 🔎 Buscar productos por nombre (búsqueda parcial)
     */
    @Transactional(readOnly = true)
    public List<Producto> buscarProductosPorNombre(String nombre) {
        try {
            System.out.println("🔎 Buscando productos con nombre: " + nombre);

            List<Producto> productos = productoRepository.findAll();
            List<Producto> resultado = productos.stream()
                    .filter(p -> p.getNombre() != null &&
                            p.getNombre().toLowerCase().contains(nombre.toLowerCase()))
                    .toList();

            System.out.println("✅ Encontrados " + resultado.size() + " productos");
            return resultado;
        } catch (Exception e) {
            System.err.println("❌ Error al buscar por nombre: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }

    /**
     * ✅ Verificar si existe un SKU
     */
    @Transactional(readOnly = true)
    public boolean existeBySku(String sku) {
        try {
            return productoRepository.existsBySku(sku);
        } catch (Exception e) {
            System.err.println("❌ Error al verificar SKU: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 💾 Guardar nuevo producto O actualizar existente
     */
    @Transactional
    public Producto guardar(Producto producto) {
        try {
            if (producto == null) {
                throw new IllegalArgumentException("El producto no puede ser nulo");
            }

            // Validaciones básicas
            if (producto.getSku() == null || producto.getSku().trim().isEmpty()) {
                throw new IllegalArgumentException("El SKU es obligatorio");
            }

            if (producto.getNombre() == null || producto.getNombre().trim().isEmpty()) {
                throw new IllegalArgumentException("El nombre es obligatorio");
            }

            // Si es nuevo (sin ID), verificar que el SKU no exista
            if (producto.getId() == null && existeBySku(producto.getSku())) {
                throw new IllegalArgumentException("El SKU ya existe");
            }

            Producto productoGuardado = productoRepository.save(producto);

            System.out.println("✅ Producto guardado: " + productoGuardado.getNombre() +
                    " (ID: " + productoGuardado.getId() + ")");

            return productoGuardado;

        } catch (Exception e) {
            System.err.println("❌ Error al guardar producto: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al guardar producto: " + e.getMessage(), e);
        }
    }

    /**
     * 🔄 Actualizar producto existente
     */
    @Transactional
    public Producto actualizarProducto(Producto producto) {
        try {
            if (producto == null) {
                throw new IllegalArgumentException("El producto no puede ser nulo");
            }

            if (producto.getId() == null) {
                throw new IllegalArgumentException("El ID del producto no puede ser nulo para actualizar");
            }

            if (!productoRepository.existsById(producto.getId())) {
                throw new IllegalArgumentException("El producto con ID " + producto.getId() + " no existe");
            }

            Producto productoActualizado = productoRepository.save(producto);

            System.out.println("✅ Producto actualizado: " + productoActualizado.getNombre() +
                    " (ID: " + productoActualizado.getId() + ")");

            return productoActualizado;

        } catch (Exception e) {
            System.err.println("❌ Error al actualizar producto: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al actualizar producto: " + e.getMessage(), e);
        }
    }

    /**
     * 🗑️ Eliminar producto por ID
     */
    @Transactional
    public void eliminarPorId(Long id) {
        try {
            if (id == null) {
                throw new IllegalArgumentException("El ID no puede ser nulo");
            }

            if (!productoRepository.existsById(id)) {
                throw new IllegalArgumentException("El producto con ID " + id + " no existe");
            }

            productoRepository.deleteById(id);
            System.out.println("✅ Producto eliminado: ID " + id);

        } catch (Exception e) {
            System.err.println("❌ Error al eliminar producto: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al eliminar producto: " + e.getMessage(), e);
        }
    }

    /**
     * 🗑️ Eliminar producto (recibe objeto)
     */
    @Transactional
    public void eliminar(Producto producto) {
        if (producto != null && producto.getId() != null) {
            eliminarPorId(producto.getId());
        } else {
            throw new IllegalArgumentException("Producto inválido para eliminar");
        }
    }

    /**
     * 📊 Contar total de productos
     */
    @Transactional(readOnly = true)
    public long contarTotal() {
        try {
            return productoRepository.count();
        } catch (Exception e) {
            System.err.println("❌ Error al contar productos: " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * ⭐ Agregar a favoritos (método placeholder)
     */
    @Transactional
    public void agregarAFavoritos(Long id) {
        System.out.println("⭐ Agregando producto ID " + id + " a favoritos");
        // Implementa aquí tu lógica de favoritos si es necesaria
    }
}