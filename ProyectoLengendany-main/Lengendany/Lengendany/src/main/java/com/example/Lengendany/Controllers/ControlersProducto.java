package com.example.Lengendany.Controllers;

import com.example.Lengendany.models.Producto;
import com.example.Lengendany.models.User;
import com.example.Lengendany.services.ProductoService;
import com.example.Lengendany.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class ControlersProducto {

    @Autowired
    private ProductoService productoService;

    @Autowired
    private UserService userService;

    /**
     *  INVENTARIO
     */
    @GetMapping("/productos")
    public String listarProductos(Model model, Authentication auth) {
        System.out.println("═══════════════════════════════════════════");
        System.out.println(" ACCEDIENDO A INVENTARIO");
        System.out.println("═══════════════════════════════════════════");

        try {
            if (auth == null || !auth.isAuthenticated()) {
                System.err.println(" Usuario no autenticado");
                return "redirect:/login";
            }

            User usuario = userService.findByEmail(auth.getName());
            if (usuario == null) {
                System.err.println(" Usuario no encontrado");
                return "redirect:/login";
            }

            // Verificar que sea ADMIN
            if (!"ADMIN".equals(usuario.getRol())) {
                System.err.println(" Acceso denegado - Usuario no es ADMIN");
                return "redirect:/tienda";
            }

            System.out.println(" Usuario ADMIN: " + usuario.getEmail());

            // Obtener todos los productos
            List<Producto> productos = productoService.listarProductos();

            // Calcular estadísticas
            int totalProductos = productos.size();
            long stockAlto = productos.stream().filter(p -> p.getInventario() != null && p.getInventario() > 15).count();
            long stockMedio = productos.stream().filter(p -> p.getInventario() != null && p.getInventario() > 8 && p.getInventario() <= 15).count();
            long stockBajo = productos.stream().filter(p -> p.getInventario() != null && p.getInventario() <= 8).count();

            model.addAttribute("productos", productos);
            model.addAttribute("totalProductos", totalProductos);
            model.addAttribute("stockAlto", stockAlto);
            model.addAttribute("stockMedio", stockMedio);
            model.addAttribute("stockBajo", stockBajo);
            model.addAttribute("usuario", usuario);

            System.out.println(" Inventario cargado: " + totalProductos + " productos");
            System.out.println("═══════════════════════════════════════════");

            return "productos/inventario";

        } catch (Exception e) {
            System.err.println(" Error al cargar inventario: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Error al cargar productos");
            return "redirect:/login";
        }
    }

    /**
     *  FORMULARIO CREAR
     */
    @GetMapping("/create")
    public String mostrarFormularioAgregar(Model model, Authentication auth) {
        System.out.println(" MOSTRANDO FORMULARIO CREAR");

        try {
            if (auth == null || !auth.isAuthenticated()) {
                return "redirect:/login";
            }

            User usuario = userService.findByEmail(auth.getName());
            if (usuario == null || !"ADMIN".equals(usuario.getRol())) {
                System.err.println(" Acceso denegado");
                return "redirect:/tienda";
            }

            model.addAttribute("producto", new Producto());
            model.addAttribute("accion", "Agregar Nuevo Carro");
            model.addAttribute("usuario", usuario);

            System.out.println(" Formulario crear listo");
            return "productos/formulario";

        } catch (Exception e) {
            System.err.println(" Error: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/productos";
        }
    }

    /**
     *  FORMULARIO EDITAR - Mostrar formulario con datos (SOLO ADMIN)
     */
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model,
                                          RedirectAttributes redirectAttributes,
                                          Authentication auth) {
        System.out.println("️ MOSTRANDO FORMULARIO EDITAR - ID: " + id);

        try {
            if (auth == null || !auth.isAuthenticated()) {
                return "redirect:/login";
            }

            User usuario = userService.findByEmail(auth.getName());
            if (usuario == null || !"ADMIN".equals(usuario.getRol())) {
                System.err.println(" Acceso denegado");
                return "redirect:/tienda";
            }

            Producto producto = productoService.obtenerProductoPorId(id);
            if (producto == null) {
                System.err.println(" Producto no encontrado");
                redirectAttributes.addFlashAttribute("error", true);
                redirectAttributes.addFlashAttribute("mensaje", "Producto no encontrado");
                return "redirect:/productos";
            }

            model.addAttribute("producto", producto);
            model.addAttribute("accion", "Editar Carro");
            model.addAttribute("usuario", usuario);

            System.out.println(" Formulario editar listo para: " + producto.getNombre());
            return "productos/formulario";

        } catch (Exception e) {
            System.err.println(" Error: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", true);
            redirectAttributes.addFlashAttribute("mensaje", "Error al cargar producto");
            return "redirect:/productos";
        }
    }

    /**
     *  GUARDAR
     *
     */
    @PostMapping("/guardar")
    public String guardar(@RequestParam(required = false) Long id,
                          @RequestParam String sku,
                          @RequestParam String nombre,
                          @RequestParam(required = false) String producto,
                          @RequestParam(required = false, defaultValue = "0") Integer inventario,
                          @RequestParam(required = false, defaultValue = "0.0") BigDecimal precio,
                          @RequestParam String imagenes,
                          RedirectAttributes redirectAttributes,
                          Authentication auth) {
        System.out.println("═══════════════════════════════════════════");
        System.out.println(" GUARDANDO PRODUCTO");
        System.out.println("═══════════════════════════════════════════");
        System.out.println("ID: " + id);
        System.out.println("SKU: " + sku);
        System.out.println("Nombre: " + nombre);
        System.out.println("Producto: " + producto);
        System.out.println("Inventario: " + inventario);
        System.out.println("Precio: " + precio);

        try {
            if (auth == null || !auth.isAuthenticated()) {
                return "redirect:/login";
            }

            User usuario = userService.findByEmail(auth.getName());
            if (usuario == null || !"ADMIN".equals(usuario.getRol())) {
                System.err.println(" Acceso denegado");
                return "redirect:/tienda";
            }

            // Validaciones
            if (sku == null || sku.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", true);
                redirectAttributes.addFlashAttribute("mensaje", "El SKU es obligatorio");
                return id == null ? "redirect:/create" : "redirect:/editar/" + id;
            }

            if (nombre == null || nombre.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", true);
                redirectAttributes.addFlashAttribute("mensaje", "El nombre es obligatorio");
                return id == null ? "redirect:/create" : "redirect:/editar/" + id;
            }

            // Crear objeto Producto
            Producto productoObj = new Producto();
            productoObj.setId(id);
            productoObj.setSku(sku.trim());
            productoObj.setNombre(nombre.trim());
            productoObj.setProducto(producto != null ? producto.trim() : "");
            productoObj.setInventario(inventario);
            productoObj.setPrecio(precio);
            productoObj.setImagenes(imagenes);

            // Verificar si es creación o edición
            boolean esNuevo = (id == null);

            if (esNuevo) {
                // Verificar que el SKU no exista
                if (productoService.existeBySku(sku.trim())) {
                    redirectAttributes.addFlashAttribute("error", true);
                    redirectAttributes.addFlashAttribute("mensaje", "El SKU ya existe");
                    return "redirect:/create";
                }
                productoService.guardar(productoObj);
            } else {
                // Verificar que el SKU no exista para otros productos
                Producto existente = productoService.obtenerProductoPorId(id);
                if (existente == null) {
                    redirectAttributes.addFlashAttribute("error", true);
                    redirectAttributes.addFlashAttribute("mensaje", "Producto no encontrado");
                    return "redirect:/productos";
                }

                // Solo verificar SKU si cambió
                if (!existente.getSku().equals(sku.trim()) && productoService.existeBySku(sku.trim())) {
                    redirectAttributes.addFlashAttribute("error", true);
                    redirectAttributes.addFlashAttribute("mensaje", "El SKU ya existe");
                    return "redirect:/editar/" + id;
                }

                productoService.actualizarProducto(productoObj);
            }

            System.out.println(" Producto guardado: " + productoObj.getNombre());
            System.out.println("═══════════════════════════════════════════");

            redirectAttributes.addFlashAttribute("success", true);
            redirectAttributes.addFlashAttribute("mensaje",
                    esNuevo ? "¡Carro agregado exitosamente!" : "¡Carro actualizado exitosamente!");

            return "redirect:/productos";

        } catch (Exception e) {
            System.err.println(" Error al guardar: " + e.getMessage());
            e.printStackTrace();

            redirectAttributes.addFlashAttribute("error", true);
            redirectAttributes.addFlashAttribute("mensaje", "Error al guardar el producto: " + e.getMessage());

            return id == null ? "redirect:/create" : "redirect:/editar/" + id;
        }
    }

    /**
     *  ELIMINAR
     */
    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id,
                           RedirectAttributes redirectAttributes,
                           Authentication auth) {
        System.out.println("═══════════════════════════════════════════");
        System.out.println(" ELIMINANDO PRODUCTO - ID: " + id);
        System.out.println("═══════════════════════════════════════════");

        try {
            if (auth == null || !auth.isAuthenticated()) {
                return "redirect:/login";
            }

            User usuario = userService.findByEmail(auth.getName());
            if (usuario == null || !"ADMIN".equals(usuario.getRol())) {
                System.err.println(" Acceso denegado");
                return "redirect:/tienda";
            }

            Producto productoObj = productoService.obtenerProductoPorId(id);
            if (productoObj == null) {
                redirectAttributes.addFlashAttribute("error", true);
                redirectAttributes.addFlashAttribute("mensaje", "Producto no encontrado");
                return "redirect:/productos";
            }

            String nombreProducto = productoObj.getNombre();
            productoService.eliminarPorId(id);

            System.out.println(" Producto eliminado: " + nombreProducto);
            System.out.println("═══════════════════════════════════════════");

            redirectAttributes.addFlashAttribute("success", true);
            redirectAttributes.addFlashAttribute("mensaje", "¡Producto eliminado exitosamente!");

            return "redirect:/productos";

        } catch (Exception e) {
            System.err.println(" Error al eliminar: " + e.getMessage());
            e.printStackTrace();

            redirectAttributes.addFlashAttribute("error", true);
            redirectAttributes.addFlashAttribute("mensaje", "Error al eliminar el producto");

            return "redirect:/productos";
        }
    }

    /**
     *  BUSCAR
     */
    @GetMapping("/buscar")
    public String buscar(@RequestParam String query, Model model, Authentication auth) {
        try {
            if (auth == null || !auth.isAuthenticated()) {
                return "redirect:/login";
            }

            User usuario = userService.findByEmail(auth.getName());
            if (usuario == null || !"ADMIN".equals(usuario.getRol())) {
                return "redirect:/tienda";
            }

            List<Producto> productos = productoService.buscarProductosPorNombre(query);

            model.addAttribute("productos", productos);
            model.addAttribute("query", query);
            model.addAttribute("usuario", usuario);

            return "productos/inventario";

        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Error al buscar productos");
            return "productos/inventario";
        }
    }
}