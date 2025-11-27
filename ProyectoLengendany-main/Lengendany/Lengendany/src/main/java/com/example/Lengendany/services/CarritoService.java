package com.example.Lengendany.services;

import com.example.Lengendany.models.Carrito;
import com.example.Lengendany.models.Producto;
import com.example.Lengendany.repository.CarritoRepository;
import com.example.Lengendany.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CarritoService {

    @Autowired
    private CarritoRepository carritoRepository;

    @Autowired
    private ProductoRepository productoRepository;

    /**
     * ✅ MÉTODO PRINCIPAL - Listar carrito con productos cargados
     */
    public List<Carrito> listarCarritoPorUsuario(Long usuarioId) {
        System.out.println("🔍 CarritoService: Buscando carrito para usuario ID: " + usuarioId);

        List<Carrito> items = carritoRepository.findByUsuarioId(usuarioId);

        if (items != null) {
            System.out.println("📦 CarritoService: Encontrados " + items.size() + " items");

            // ✅ CARGAR PRODUCTOS MANUALMENTE
            for (Carrito item : items) {
                if (item.getProductoId() != null) {
                    Producto producto = productoRepository.findById(item.getProductoId()).orElse(null);
                    item.setProducto(producto);

                    if (producto != null) {
                        System.out.println("   ✅ Producto cargado: " + producto.getNombre());
                    } else {
                        System.err.println("   ❌ Producto no encontrado para ID: " + item.getProductoId());
                    }
                }
            }
        } else {
            System.out.println("⚠️ CarritoService: No se encontraron items");
        }

        return items;
    }

    /**
     * Guardar item en el carrito
     */
    public Carrito guardarItemCarrito(Carrito item) {
        System.out.println("💾 CarritoService: Guardando item - Usuario: " + item.getUsuarioId() +
                " | Producto: " + item.getProductoId() +
                " | Cantidad: " + item.getCantidad());

        Carrito guardado = carritoRepository.save(item);
        System.out.println("✅ CarritoService: Item guardado con ID: " + guardado.getId());

        return guardado;
    }

    /**
     * Obtener un item específico por ID
     */
    public Carrito obtenerItemPorId(Long id) {
        System.out.println("🔍 CarritoService: Buscando item ID: " + id);

        Carrito item = carritoRepository.findById(id).orElse(null);

        if (item != null) {
            System.out.println("✅ CarritoService: Item encontrado");

            // Cargar producto si no está cargado
            if (item.getProducto() == null && item.getProductoId() != null) {
                Producto producto = productoRepository.findById(item.getProductoId()).orElse(null);
                item.setProducto(producto);
            }
        } else {
            System.err.println("❌ CarritoService: Item no encontrado");
        }

        return item;
    }

    /**
     * Eliminar item del carrito
     */
    public void eliminarItemCarrito(Long id) {
        System.out.println("🗑️ CarritoService: Eliminando item ID: " + id);
        carritoRepository.deleteById(id);
        System.out.println("✅ CarritoService: Item eliminado");
    }

    /**
     * Vaciar todo el carrito de un usuario
     */
    public void vaciarCarritoPorUsuario(Long usuarioId) {
        System.out.println("🗑️ CarritoService: Vaciando carrito del usuario ID: " + usuarioId);
        carritoRepository.deleteByUsuarioId(usuarioId);
        System.out.println("✅ CarritoService: Carrito vaciado");
    }

    /**
     * Contar items en el carrito
     */
    public int contarItemsCarrito(Long usuarioId) {
        List<Carrito> items = listarCarritoPorUsuario(usuarioId);
        int total = items != null ? items.stream().mapToInt(Carrito::getCantidad).sum() : 0;
        System.out.println("📊 CarritoService: Total items en carrito: " + total);
        return total;
    }

    /**
     * ✅ MÉTODO ALTERNATIVO - para compatibilidad con otros controladores
     */
    public List<Carrito> obtenerCarritoPorUsuario(Long usuarioId) {
        return listarCarritoPorUsuario(usuarioId);
    }
}