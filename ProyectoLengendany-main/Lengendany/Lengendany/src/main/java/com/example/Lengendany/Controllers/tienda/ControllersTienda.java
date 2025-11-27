package com.example.Lengendany.Controllers.tienda;

import com.example.Lengendany.models.Producto;
import com.example.Lengendany.services.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/tienda")
public class ControllersTienda {

    @Autowired
    private ProductoService productoService;

    @GetMapping
    public String mostrarTienda(
            Authentication authentication,
            @RequestParam(value = "precioMin", required = false) Double precioMin,
            @RequestParam(value = "precioMax", required = false) Double precioMax,
            @RequestParam(value = "stock", required = false) String stock,
            @RequestParam(value = "ordenar", required = false) String ordenar,
            Model model) {

        try {
            System.out.println(" Accediendo a /tienda");

            // Verificar que el usuario está autenticado
            if (authentication != null && authentication.isAuthenticated()) {
                System.out.println(" Usuario en tienda: " + authentication.getName());
            } else {
                System.out.println(" Usuario NO autenticado en tienda");
                return "redirect:/login";
            }

            // Obtener todos los productos
            System.out.println(" Obteniendo productos del servicio...");
            List<Producto> productos = productoService.listarTodos();

            if (productos == null) {
                System.out.println(" El servicio retornó null, inicializando lista vacía");
                productos = new ArrayList<>();
            }

            System.out.println(" Productos obtenidos: " + productos.size());

            // Aplicar filtros si existen y hay productos
            if (!productos.isEmpty()) {

                // Filtro por precio mínimo
                if (precioMin != null && precioMin > 0) {
                    System.out.println(" Aplicando filtro precio mínimo: " + precioMin);
                    BigDecimal precioMinBD = BigDecimal.valueOf(precioMin);
                    productos = productos.stream()
                            .filter(p -> p.getPrecio() != null && p.getPrecio().compareTo(precioMinBD) >= 0)
                            .collect(Collectors.toList());
                    System.out.println(" Productos después de filtro precio min: " + productos.size());
                }

                // Filtro por precio máximo
                if (precioMax != null && precioMax > 0) {
                    System.out.println(" Aplicando filtro precio máximo: " + precioMax);
                    BigDecimal precioMaxBD = BigDecimal.valueOf(precioMax);
                    productos = productos.stream()
                            .filter(p -> p.getPrecio() != null && p.getPrecio().compareTo(precioMaxBD) <= 0)
                            .collect(Collectors.toList());
                    System.out.println(" Productos después de filtro precio max: " + productos.size());
                }

                // Filtro por stock
                if (stock != null && !stock.equals("todos")) {
                    System.out.println(" Aplicando filtro stock: " + stock);
                    switch (stock) {
                        case "disponible":
                            productos = productos.stream()
                                    .filter(p -> p.getInventario() != null && p.getInventario() > 10)
                                    .collect(Collectors.toList());
                            break;
                        case "limitado":
                            productos = productos.stream()
                                    .filter(p -> p.getInventario() != null &&
                                            p.getInventario() > 0 && p.getInventario() <= 10)
                                    .collect(Collectors.toList());
                            break;
                        case "agotado":
                            productos = productos.stream()
                                    .filter(p -> p.getInventario() == null || p.getInventario() == 0)
                                    .collect(Collectors.toList());
                            break;
                    }
                    System.out.println(" Productos después de filtro stock: " + productos.size());
                }

                // Ordenamiento
                if (ordenar != null && !ordenar.isEmpty()) {
                    System.out.println(" Aplicando ordenamiento: " + ordenar);
                    switch (ordenar) {
                        case "nombre-asc":
                            productos.sort((p1, p2) -> {
                                String n1 = p1.getNombre() != null ? p1.getNombre() : "";
                                String n2 = p2.getNombre() != null ? p2.getNombre() : "";
                                return n1.compareToIgnoreCase(n2);
                            });
                            break;
                        case "nombre-desc":
                            productos.sort((p1, p2) -> {
                                String n1 = p1.getNombre() != null ? p1.getNombre() : "";
                                String n2 = p2.getNombre() != null ? p2.getNombre() : "";
                                return n2.compareToIgnoreCase(n1);
                            });
                            break;
                        case "precio-asc":
                            productos.sort((p1, p2) -> {
                                BigDecimal precio1 = p1.getPrecio() != null ? p1.getPrecio() : BigDecimal.ZERO;
                                BigDecimal precio2 = p2.getPrecio() != null ? p2.getPrecio() : BigDecimal.ZERO;
                                return precio1.compareTo(precio2);
                            });
                            break;
                        case "precio-desc":
                            productos.sort((p1, p2) -> {
                                BigDecimal precio1 = p1.getPrecio() != null ? p1.getPrecio() : BigDecimal.ZERO;
                                BigDecimal precio2 = p2.getPrecio() != null ? p2.getPrecio() : BigDecimal.ZERO;
                                return precio2.compareTo(precio1);
                            });
                            break;
                        case "stock-desc":
                            productos.sort((p1, p2) -> Integer.compare(
                                    p2.getInventario() != null ? p2.getInventario() : 0,
                                    p1.getInventario() != null ? p1.getInventario() : 0));
                            break;
                    }
                }
            }

            // Agregar productos al modelo
            model.addAttribute("productos", productos);

            // Mantener valores de filtros en el formulario
            model.addAttribute("precioMin", precioMin);
            model.addAttribute("precioMax", precioMax);
            model.addAttribute("stock", stock);
            model.addAttribute("ordenar", ordenar);

            // Estadísticas de inventario
            long stockAlto = 0;
            long stockMedio = 0;
            long stockBajo = 0;

            if (productos != null && !productos.isEmpty()) {
                stockAlto = productos.stream()
                        .filter(p -> p.getInventario() != null && p.getInventario() > 10)
                        .count();

                stockMedio = productos.stream()
                        .filter(p -> p.getInventario() != null &&
                                p.getInventario() > 0 && p.getInventario() <= 10)
                        .count();

                stockBajo = productos.stream()
                        .filter(p -> p.getInventario() == null || p.getInventario() == 0)
                        .count();
            }

            model.addAttribute("totalProductos", productos.size());
            model.addAttribute("stockAlto", stockAlto);
            model.addAttribute("stockMedio", stockMedio);
            model.addAttribute("stockBajo", stockBajo);

            System.out.println(" Retornando vista tienda/tienda con " + productos.size() + " productos");
            return "tienda/tienda";

        } catch (Exception e) {
            System.err.println(" ERROR CRÍTICO en mostrarTienda: " + e.getMessage());
            e.printStackTrace();

            // Agregar información de error al modelo
            model.addAttribute("error", true);
            model.addAttribute("mensaje", "Error al cargar los productos: " + e.getMessage());
            model.addAttribute("productos", new ArrayList<>());

            return "tienda/tienda";
        }
    }
}