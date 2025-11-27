package com.example.Lengendany.Controllers.tienda;

import com.example.Lengendany.models.Carrito;
import com.example.Lengendany.models.Producto;
import com.example.Lengendany.models.User;
import com.example.Lengendany.services.CarritoService;
import com.example.Lengendany.services.ProductoService;
import com.example.Lengendany.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/carrito")
public class CarritoController {

    @Autowired
    private CarritoService carritoService;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private UserService userService;

    /**
     * Obtiene el ID del usuario actual
     */
    private Long getUsuarioId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            System.err.println(" No hay usuario autenticado");
            return null;
        }

        try {
            String email = authentication.getName();
            System.out.println(" Buscando usuario con email: " + email);

            User user = userService.findByEmail(email);

            if (user != null) {
                System.out.println(" Usuario encontrado - ID: " + user.getId());
                return user.getId();
            } else {
                System.err.println(" No se encontró usuario con email: " + email);
                return null;
            }
        } catch (Exception e) {
            System.err.println(" Error al obtener usuario: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Mostrar carrito
     */
    @GetMapping
    public String mostrarCarrito(Authentication authentication, Model model) {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("INICIANDO VISTA DE CARRITO");
        System.out.println("╚══════════════════════════════════════════╝");

        try {
            Long usuarioId = getUsuarioId(authentication);

            if (usuarioId == null) {
                System.err.println(" Usuario no autenticado, redirigiendo a login");
                model.addAttribute("error", true);
                model.addAttribute("mensaje", "Debes iniciar sesión para ver el carrito");
                return "redirect:/login";
            }

            System.out.println(" Usuario ID: " + usuarioId);

            //  OBTENER ITEMS DEL CARRITO
            List<Carrito> itemsCarrito = carritoService.listarCarritoPorUsuario(usuarioId);

            if (itemsCarrito == null) {
                itemsCarrito = new ArrayList<>();
            }

            System.out.println(" Items encontrados en BD: " + itemsCarrito.size());

            //  CARGAR PRODUCTOS MANUALMENTE para cada item
            for (Carrito item : itemsCarrito) {
                if (item.getProducto() == null && item.getProductoId() != null) {
                    System.out.println("Cargando producto ID: " + item.getProductoId());
                    Producto producto = productoService.obtenerProductoPorId(item.getProductoId());
                    item.setProducto(producto);

                    if (producto != null) {
                        System.out.println("    Producto cargado: " + producto.getNombre());
                    } else {
                        System.err.println("    Producto no encontrado para ID: " + item.getProductoId());
                    }
                }
            }

            // Calcular totales
            BigDecimal subtotal = BigDecimal.ZERO;
            BigDecimal iva;
            BigDecimal total;

            if (!itemsCarrito.isEmpty()) {
                for (Carrito item : itemsCarrito) {
                    if (item.getProducto() != null && item.getProducto().getPrecio() != null) {
                        BigDecimal precio = item.getProducto().getPrecio();
                        BigDecimal cantidad = BigDecimal.valueOf(item.getCantidad());
                        BigDecimal itemTotal = precio.multiply(cantidad);
                        subtotal = subtotal.add(itemTotal);

                        System.out.println("    Item: " + item.getProducto().getNombre() +
                                " | Precio: $" + precio +
                                " | Cantidad: " + item.getCantidad() +
                                " | Total: $" + itemTotal);
                    }
                }
            }

            iva = subtotal.multiply(BigDecimal.valueOf(0.16));
            total = subtotal.add(iva);

            System.out.println(" TOTALES CALCULADOS:");
            System.out.println("   Subtotal: $" + subtotal);
            System.out.println("   IVA (16%): $" + iva);
            System.out.println("   TOTAL: $" + total);

            // Agregar al modelo
            model.addAttribute("carrito", itemsCarrito);
            model.addAttribute("subtotal", subtotal);
            model.addAttribute("iva", iva);
            model.addAttribute("total", total);
            model.addAttribute("totalItems", itemsCarrito.size());

            System.out.println("╔══════════════════════════════════════════╗");
            System.out.println(" VISTA DE CARRITO COMPLETADA");
            System.out.println("╚══════════════════════════════════════════╝");

            return "productos/carrito";

        } catch (Exception e) {
            System.err.println("╔══════════════════════════════════════════╗");
            System.err.println(" ERROR CRÍTICO EN VISTA DE CARRITO");
            System.err.println("╚══════════════════════════════════════════╝");
            System.err.println(" Mensaje: " + e.getMessage());
            e.printStackTrace();
            System.err.println("╚══════════════════════════════════════════╝");

            model.addAttribute("carrito", new ArrayList<>());
            model.addAttribute("subtotal", BigDecimal.ZERO);
            model.addAttribute("iva", BigDecimal.ZERO);
            model.addAttribute("total", BigDecimal.ZERO);
            model.addAttribute("totalItems", 0);
            model.addAttribute("error", true);
            model.addAttribute("mensaje", "Error al cargar el carrito: " + e.getMessage());

            return "productos/carrito";
        }
    }

    /**
     * Agregar producto al carrito
     */
    @PostMapping("/agregar")
    public String agregarAlCarrito(
            @RequestParam("productoId") Long productoId,
            @RequestParam(value = "cantidad", defaultValue = "1") Integer cantidad,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println(" AGREGANDO AL CARRITO");
        System.out.println("╚══════════════════════════════════════════╝");

        try {
            System.out.println(" Producto ID: " + productoId);
            System.out.println(" Cantidad: " + cantidad);

            Long usuarioId = getUsuarioId(authentication);

            if (usuarioId == null) {
                System.err.println(" Usuario no autenticado");
                redirectAttributes.addFlashAttribute("error", true);
                redirectAttributes.addFlashAttribute("mensaje", "Debes iniciar sesión");
                return "redirect:/login";
            }

            System.out.println(" Usuario ID: " + usuarioId);

            // Verificar producto
            Producto producto = productoService.obtenerProductoPorId(productoId);

            if (producto == null) {
                System.err.println(" Producto no encontrado");
                redirectAttributes.addFlashAttribute("error", true);
                redirectAttributes.addFlashAttribute("mensaje", "Producto no encontrado");
                return "redirect:/tienda";
            }

            System.out.println(" Producto encontrado: " + producto.getNombre());

            // Verificar stock
            if (producto.getInventario() == null || producto.getInventario() <= 0) {
                System.err.println(" Producto sin stock");
                redirectAttributes.addFlashAttribute("error", true);
                redirectAttributes.addFlashAttribute("mensaje", "Producto sin stock disponible");
                return "redirect:/tienda";
            }

            if (cantidad > producto.getInventario()) {
                System.err.println(" Cantidad excede el stock");
                redirectAttributes.addFlashAttribute("error", true);
                redirectAttributes.addFlashAttribute("mensaje",
                        "Stock insuficiente. Solo hay " + producto.getInventario() + " unidades");
                return "redirect:/tienda";
            }

            // Verificar si ya existe en el carrito
            List<Carrito> carrito = carritoService.listarCarritoPorUsuario(usuarioId);
            Carrito itemExistente = null;

            if (carrito != null) {
                itemExistente = carrito.stream()
                        .filter(c -> c.getProductoId().equals(productoId))
                        .findFirst()
                        .orElse(null);
            }

            if (itemExistente != null) {
                System.out.println(" Item ya existe en carrito, actualizando cantidad");

                int nuevaCantidad = itemExistente.getCantidad() + cantidad;

                if (nuevaCantidad > producto.getInventario()) {
                    redirectAttributes.addFlashAttribute("error", true);
                    redirectAttributes.addFlashAttribute("mensaje",
                            "No puedes agregar más unidades. Stock máximo: " + producto.getInventario());
                    return "redirect:/tienda";
                }

                itemExistente.setCantidad(nuevaCantidad);
                carritoService.guardarItemCarrito(itemExistente);

                System.out.println(" Cantidad actualizada a: " + nuevaCantidad);

                redirectAttributes.addFlashAttribute("success", true);
                redirectAttributes.addFlashAttribute("mensaje", "Cantidad actualizada en el carrito");

            } else {
                System.out.println(" Agregando nuevo item al carrito");

                Carrito nuevoItem = new Carrito();
                nuevoItem.setUsuarioId(usuarioId);
                nuevoItem.setProductoId(productoId);
                nuevoItem.setCantidad(cantidad);

                Carrito guardado = carritoService.guardarItemCarrito(nuevoItem);

                System.out.println(" Item guardado con ID: " + guardado.getId());

                redirectAttributes.addFlashAttribute("success", true);
                redirectAttributes.addFlashAttribute("mensaje", "¡Producto agregado al carrito!");
            }

            System.out.println("╔══════════════════════════════════════════╗");
            System.out.println(" PRODUCTO AGREGADO EXITOSAMENTE");
            System.out.println("╚══════════════════════════════════════════╝");

            return "redirect:/carrito";

        } catch (Exception e) {
            System.err.println("╔══════════════════════════════════════════╗");
            System.err.println("ERROR AL AGREGAR AL CARRITO");
            System.err.println("╚══════════════════════════════════════════╝");
            System.err.println(" Mensaje: " + e.getMessage());
            e.printStackTrace();
            System.err.println("╚══════════════════════════════════════════╝");

            redirectAttributes.addFlashAttribute("error", true);
            redirectAttributes.addFlashAttribute("mensaje", "Error al agregar al carrito: " + e.getMessage());
            return "redirect:/tienda";
        }
    }

    /**
     * Actualizar cantidad
     */
    @PostMapping("/actualizar/{id}")
    public String actualizarCantidad(
            @PathVariable Long id,
            @RequestParam("cantidad") Integer cantidad,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        System.out.println(" Actualizando cantidad - Item ID: " + id + " | Nueva cantidad: " + cantidad);

        try {
            Long usuarioId = getUsuarioId(authentication);

            if (usuarioId == null) {
                redirectAttributes.addFlashAttribute("error", true);
                redirectAttributes.addFlashAttribute("mensaje", "Debes iniciar sesión");
                return "redirect:/login";
            }

            Carrito item = carritoService.obtenerItemPorId(id);

            if (item == null) {
                System.err.println(" Item no encontrado");
                redirectAttributes.addFlashAttribute("error", true);
                redirectAttributes.addFlashAttribute("mensaje", "Item no encontrado");
                return "redirect:/carrito";
            }

            // Cargar producto si no está cargado
            if (item.getProducto() == null) {
                Producto producto = productoService.obtenerProductoPorId(item.getProductoId());
                item.setProducto(producto);
            }

            if (cantidad > item.getProducto().getInventario()) {
                redirectAttributes.addFlashAttribute("error", true);
                redirectAttributes.addFlashAttribute("mensaje",
                        "Stock insuficiente. Solo hay " + item.getProducto().getInventario() + " unidades");
                return "redirect:/carrito";
            }

            if (cantidad <= 0) {
                carritoService.eliminarItemCarrito(id);
                System.out.println(" Item eliminado por cantidad 0");
                redirectAttributes.addFlashAttribute("success", true);
                redirectAttributes.addFlashAttribute("mensaje", "Producto eliminado del carrito");
            } else {
                item.setCantidad(cantidad);
                carritoService.guardarItemCarrito(item);
                System.out.println(" Cantidad actualizada a: " + cantidad);
                redirectAttributes.addFlashAttribute("success", true);
                redirectAttributes.addFlashAttribute("mensaje", "Cantidad actualizada");
            }

        } catch (Exception e) {
            System.err.println(" Error: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", true);
            redirectAttributes.addFlashAttribute("mensaje", "Error al actualizar cantidad");
        }

        return "redirect:/carrito";
    }

    /**
     * Eliminar item
     */
    @GetMapping("/eliminar/{id}")
    public String eliminarItem(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        System.out.println(" Eliminando item ID: " + id);

        try {
            Long usuarioId = getUsuarioId(authentication);

            if (usuarioId == null) {
                redirectAttributes.addFlashAttribute("error", true);
                redirectAttributes.addFlashAttribute("mensaje", "Debes iniciar sesión");
                return "redirect:/login";
            }

            Carrito item = carritoService.obtenerItemPorId(id);

            if (item != null) {
                carritoService.eliminarItemCarrito(id);
                System.out.println("Item eliminado exitosamente");
                redirectAttributes.addFlashAttribute("success", true);
                redirectAttributes.addFlashAttribute("mensaje", "Producto eliminado del carrito");
            } else {
                System.err.println(" Item no encontrado");
            }

        } catch (Exception e) {
            System.err.println(" Error: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", true);
            redirectAttributes.addFlashAttribute("mensaje", "Error al eliminar item");
        }

        return "redirect:/carrito";
    }

    /**
     * Vaciar carrito
     */
    @PostMapping("/vaciar")
    public String vaciarCarrito(Authentication authentication, RedirectAttributes redirectAttributes) {
        System.out.println(" Vaciando carrito completo");

        try {
            Long usuarioId = getUsuarioId(authentication);

            if (usuarioId == null) {
                redirectAttributes.addFlashAttribute("error", true);
                redirectAttributes.addFlashAttribute("mensaje", "Debes iniciar sesión");
                return "redirect:/login";
            }

            carritoService.vaciarCarritoPorUsuario(usuarioId);

            System.out.println("Carrito vaciado exitosamente");
            redirectAttributes.addFlashAttribute("success", true);
            redirectAttributes.addFlashAttribute("mensaje", "Carrito vaciado");

        } catch (Exception e) {
            System.err.println(" Error: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", true);
            redirectAttributes.addFlashAttribute("mensaje", "Error al vaciar carrito");
        }

        return "redirect:/carrito";
    }

    /**
     * Contador para navbar
     */
    @GetMapping("/count")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> obtenerContador(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();

        try {
            Long usuarioId = getUsuarioId(authentication);

            if (usuarioId == null) {
                response.put("count", 0);
                response.put("success", false);
                return ResponseEntity.ok(response);
            }

            List<Carrito> items = carritoService.listarCarritoPorUsuario(usuarioId);

            int totalItems = 0;
            if (items != null) {
                totalItems = items.stream()
                        .mapToInt(Carrito::getCantidad)
                        .sum();
            }

            response.put("count", totalItems);
            response.put("success", true);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println(" Error al obtener contador: " + e.getMessage());
            e.printStackTrace();
            response.put("count", 0);
            response.put("success", false);
            return ResponseEntity.ok(response);
        }
    }
}