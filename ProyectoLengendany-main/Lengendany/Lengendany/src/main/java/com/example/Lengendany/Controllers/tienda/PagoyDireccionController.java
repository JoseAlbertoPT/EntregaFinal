package com.example.Lengendany.Controllers.tienda;

import com.example.Lengendany.models.Carrito;
import com.example.Lengendany.models.Pedido;
import com.example.Lengendany.models.PedidoDetalle;
import com.example.Lengendany.models.Producto;
import com.example.Lengendany.models.User;
import com.example.Lengendany.services.CarritoService;
import com.example.Lengendany.services.PedidoService;
import com.example.Lengendany.services.ProductoService;
import com.example.Lengendany.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;

@Controller
@RequestMapping("/checkout")
public class PagoyDireccionController {

    @Autowired
    private CarritoService carritoService;

    @Autowired
    private PedidoService pedidoService;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private UserService userService;

    /**
     * Mostrar la página de checkout
     */
    @GetMapping
    public String mostrarCheckout(Model model, Authentication auth) {
        System.out.println("═══════════════════════════════════════════");
        System.out.println("🛒 ACCEDIENDO A CHECKOUT");
        System.out.println("═══════════════════════════════════════════");

        try {
            if (auth == null || !auth.isAuthenticated()) {
                System.err.println(" Usuario no autenticado");
                return "redirect:/login";
            }

            String email = auth.getName();
            System.out.println(" Email usuario: " + email);

            User usuario = userService.findByEmail(email);
            if (usuario == null) {
                System.err.println(" Usuario no encontrado: " + email);
                return "redirect:/login";
            }

            System.out.println(" Usuario encontrado - ID: " + usuario.getId());

            List<Carrito> carrito = carritoService.obtenerCarritoPorUsuario(usuario.getId());
            System.out.println(" Items en carrito: " + (carrito != null ? carrito.size() : 0));

            if (carrito == null || carrito.isEmpty()) {
                System.err.println(" Carrito vacío, redirigiendo");
                return "redirect:/carrito?error=empty";
            }

            BigDecimal subtotal = calcularSubtotal(carrito);
            BigDecimal costoEnvio = new BigDecimal("500.00");
            BigDecimal descuento = new BigDecimal("0.00");
            BigDecimal total = subtotal.add(costoEnvio).subtract(descuento);

            System.out.println(" Subtotal: $" + subtotal);
            System.out.println(" Costo Envío: $" + costoEnvio);
            System.out.println(" Total: $" + total);

            model.addAttribute("carrito", carrito);
            model.addAttribute("subtotal", subtotal);
            model.addAttribute("costoEnvio", costoEnvio);
            model.addAttribute("descuento", descuento);
            model.addAttribute("total", total);
            model.addAttribute("usuario", usuario);

            System.out.println(" Renderizando: tienda/PagoyDireccion");
            System.out.println("═══════════════════════════════════════════");

            return "tienda/PagoyDireccion";

        } catch (Exception e) {
            System.err.println("═══════════════════════════════════════════");
            System.err.println(" ERROR EN CHECKOUT");
            System.err.println("═══════════════════════════════════════════");
            System.err.println("Mensaje: " + e.getMessage());
            e.printStackTrace();
            System.err.println("═══════════════════════════════════════════");
            return "redirect:/carrito?error=checkout";
        }
    }

    /**
     * Procesar el pedido
     */
    @PostMapping("/pedido/crear")
    public String crearPedido(
            @RequestParam String direccionNombre,
            @RequestParam String direccionTelefono,
            @RequestParam String direccionCalle,
            @RequestParam String direccionNumExt,
            @RequestParam(required = false) String direccionNumInt,
            @RequestParam String direccionColonia,
            @RequestParam String direccionCiudad,
            @RequestParam String direccionEstado,
            @RequestParam String direccionCP,
            @RequestParam(required = false) String direccionReferencias,
            @RequestParam String metodoPago,
            @RequestParam(required = false) String numeroTarjeta,
            @RequestParam(required = false) String nombreTitular,
            @RequestParam(required = false) String fechaVencimiento,
            @RequestParam(required = false) String cvv,
            @RequestParam(required = false) String banco,
            @RequestParam(required = false) String notasCliente,
            Authentication auth,
            RedirectAttributes redirectAttributes) {

        System.out.println("═══════════════════════════════════════════");
        System.out.println(" PROCESANDO PEDIDO");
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

            System.out.println(" Usuario: " + usuario.getEmail());

            List<Carrito> carrito = carritoService.obtenerCarritoPorUsuario(usuario.getId());
            if (carrito == null || carrito.isEmpty()) {
                System.err.println(" Carrito vacío");
                redirectAttributes.addFlashAttribute("error", "El carrito está vacío");
                return "redirect:/carrito";
            }

            System.out.println(" Items a procesar: " + carrito.size());

            // Verificar inventario
            for (Carrito item : carrito) {
                Producto producto = item.getProducto();
                if (producto.getInventario() < item.getCantidad()) {
                    System.err.println(" Inventario insuficiente para: " + producto.getNombre());
                    redirectAttributes.addFlashAttribute("error",
                            "No hay suficiente inventario para: " + producto.getNombre());
                    return "redirect:/checkout";
                }
            }

            // Calcular totales
            BigDecimal subtotal = calcularSubtotal(carrito);
            BigDecimal costoEnvio = new BigDecimal("500.00");
            BigDecimal descuento = new BigDecimal("0.00");
            BigDecimal total = subtotal.add(costoEnvio).subtract(descuento);

            System.out.println(" Total del pedido: $" + total);

            // Crear pedido
            Pedido pedido = new Pedido();
            pedido.setUsuarioId(usuario.getId());
            pedido.setNumeroPedido(generarNumeroPedido());
            pedido.setDireccionNombre(direccionNombre);
            pedido.setDireccionTelefono(direccionTelefono);
            pedido.setDireccionCalle(direccionCalle);
            pedido.setDireccionNumExt(direccionNumExt);
            pedido.setDireccionNumInt(direccionNumInt);
            pedido.setDireccionColonia(direccionColonia);
            pedido.setDireccionCiudad(direccionCiudad);
            pedido.setDireccionEstado(direccionEstado);
            pedido.setDireccionCp(direccionCP);
            pedido.setDireccionReferencias(direccionReferencias);
            pedido.setMetodoPago(metodoPago);

            if ("TARJETA_CREDITO".equals(metodoPago) && numeroTarjeta != null) {
                String ultimosDigitos = numeroTarjeta.replaceAll("\\s", "");
                if (ultimosDigitos.length() >= 4) {
                    ultimosDigitos = "****" + ultimosDigitos.substring(ultimosDigitos.length() - 4);
                }
                pedido.setNumeroTarjeta(ultimosDigitos);
                pedido.setNombreTitular(nombreTitular);
            } else if ("TRANSFERENCIA".equals(metodoPago)) {
                pedido.setBanco(banco);
            }

            pedido.setSubtotal(subtotal);
            pedido.setCostoEnvio(costoEnvio);
            pedido.setDescuento(descuento);
            pedido.setTotal(total);
            pedido.setEstado("CONFIRMADO");
            pedido.setNotasCliente(notasCliente);
            pedido.setFechaPedido(LocalDateTime.now());

            System.out.println(" Guardando pedido...");

            // Guardar pedido
            Pedido pedidoGuardado = pedidoService.guardarPedido(pedido);

            System.out.println(" Pedido guardado - Número: " + pedidoGuardado.getNumeroPedido());

            // Crear detalles y actualizar inventario
            for (Carrito item : carrito) {
                PedidoDetalle detalle = new PedidoDetalle();
                detalle.setPedidoId(pedidoGuardado.getId());
                detalle.setProductoId(item.getProducto().getId());
                detalle.setCantidad(item.getCantidad());
                detalle.setPrecioUnitario(item.getProducto().getPrecio());
                detalle.setSubtotal(item.getProducto().getPrecio()
                        .multiply(new BigDecimal(item.getCantidad())));

                pedidoService.guardarDetalle(detalle);

                Producto producto = item.getProducto();
                producto.setInventario(producto.getInventario() - item.getCantidad());
                productoService.actualizarProducto(producto);
            }

            System.out.println("️ Vaciando carrito...");
            carritoService.vaciarCarritoPorUsuario(usuario.getId());

            System.out.println(" PEDIDO COMPLETADO EXITOSAMENTE");
            System.out.println("═══════════════════════════════════════════");

            return "redirect:/checkout/confirmacion/" + pedidoGuardado.getId();

        } catch (Exception e) {
            System.err.println("═══════════════════════════════════════════");
            System.err.println(" ERROR AL PROCESAR PEDIDO");
            System.err.println("═══════════════════════════════════════════");
            System.err.println("Mensaje: " + e.getMessage());
            e.printStackTrace();
            System.err.println("═══════════════════════════════════════════");
            redirectAttributes.addFlashAttribute("error",
                    "Error al procesar el pedido: " + e.getMessage());
            return "redirect:/checkout";
        }
    }

    /**
     * Página de confirmación
     */
    @GetMapping("/confirmacion/{id}")
    public String confirmarPedido(@PathVariable Long id, Model model, Authentication auth) {
        System.out.println("═══════════════════════════════════════════");
        System.out.println(" MOSTRANDO CONFIRMACIÓN DE PEDIDO #" + id);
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

            Pedido pedido = pedidoService.obtenerPedidoPorId(id);

            if (pedido == null) {
                System.err.println(" Pedido no encontrado");
                return "redirect:/pedido/mis-pedidos";
            }

            if (!pedido.getUsuarioId().equals(usuario.getId())) {
                System.err.println(" Acceso denegado - Pedido no pertenece al usuario");
                return "redirect:/pedido/mis-pedidos";
            }

            System.out.println(" Pedido encontrado: " + pedido.getNumeroPedido());

            List<PedidoDetalle> detalles = pedidoService.obtenerDetallesPorPedido(id);
            System.out.println(" Detalles encontrados: " + (detalles != null ? detalles.size() : 0));

            //  CARGAR PRODUCTOS MANUALMENTE para cada detalle
            if (detalles != null) {
                for (PedidoDetalle detalle : detalles) {
                    if (detalle.getProducto() == null && detalle.getProductoId() != null) {
                        Producto producto = productoService.obtenerProductoPorId(detalle.getProductoId());
                        detalle.setProducto(producto);
                        System.out.println("    Producto cargado: " + (producto != null ? producto.getNombre() : "null"));
                    }
                }
            }

            // Construir dirección completa
            StringBuilder direccionBuilder = new StringBuilder();
            direccionBuilder.append(pedido.getDireccionNombre()).append("\n");
            direccionBuilder.append(pedido.getDireccionCalle()).append(" ");
            direccionBuilder.append(pedido.getDireccionNumExt());

            if (pedido.getDireccionNumInt() != null && !pedido.getDireccionNumInt().isEmpty()) {
                direccionBuilder.append(" ").append(pedido.getDireccionNumInt());
            }

            direccionBuilder.append("\n");
            direccionBuilder.append("Col. ").append(pedido.getDireccionColonia()).append("\n");
            direccionBuilder.append(pedido.getDireccionCiudad()).append(", ");
            direccionBuilder.append(pedido.getDireccionEstado()).append("\n");
            direccionBuilder.append("C.P. ").append(pedido.getDireccionCp()).append("\n");
            direccionBuilder.append("Tel: ").append(pedido.getDireccionTelefono());

            String direccionCompleta = direccionBuilder.toString();

            model.addAttribute("pedido", pedido);
            model.addAttribute("detalles", detalles);
            model.addAttribute("numeroPedido", pedido.getNumeroPedido());
            model.addAttribute("total", pedido.getTotal());
            model.addAttribute("direccion", direccionCompleta);

            System.out.println(" Mostrando confirmación del pedido");
            System.out.println("═══════════════════════════════════════════");

            //  Cambiado a productos/confirmacion
            return "tienda/confirmacion";

        } catch (Exception e) {
            System.err.println("═══════════════════════════════════════════");
            System.err.println(" ERROR EN CONFIRMACIÓN");
            System.err.println("═══════════════════════════════════════════");
            System.err.println("Mensaje: " + e.getMessage());
            e.printStackTrace();
            System.err.println("═══════════════════════════════════════════");
            return "redirect:/pedido/mis-pedidos";
        }
    }

    /**
     * Calcular subtotal
     */
    private BigDecimal calcularSubtotal(List<Carrito> carrito) {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (Carrito item : carrito) {
            BigDecimal precioItem = item.getProducto().getPrecio()
                    .multiply(new BigDecimal(item.getCantidad()));
            subtotal = subtotal.add(precioItem);
        }
        return subtotal;
    }

    /**
     * Generar número de pedido único
     */
    private String generarNumeroPedido() {
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%04d", new Random().nextInt(10000));
        return "ORD-" + timestamp + "-" + random;
    }
}