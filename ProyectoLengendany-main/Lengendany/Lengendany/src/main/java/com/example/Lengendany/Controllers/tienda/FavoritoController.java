package com.example.Lengendany.Controllers.tienda;

import com.example.Lengendany.models.Favoritos;
import com.example.Lengendany.models.User;
import com.example.Lengendany.services.IFavoritoService;
import com.example.Lengendany.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/favoritos")
public class FavoritoController {

    @Autowired
    @Qualifier("favoritoServiceImpl")
    private IFavoritoService favoritoService;

    @Autowired
    private UserService userService;

    /**
     * Obtener ID del usuario autenticado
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
                System.out.println(" Usuario encontrado - ID: " + user.getId() + " | Email: " + user.getEmail());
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
     * Mostrar lista de favoritos
     */
    @GetMapping
    public String listarFavoritos(Authentication authentication, Model model) {
        try {
            System.out.println(" Cargando página de favoritos...");

            Long usuarioId = getUsuarioId(authentication);

            if (usuarioId == null) {
                model.addAttribute("error", true);
                model.addAttribute("mensaje", "Debes iniciar sesión para ver favoritos");
                return "redirect:/login";
            }

            List<Favoritos> favoritos = favoritoService.listarFavoritosPorUsuario(usuarioId);

            if (favoritos == null) {
                favoritos = new ArrayList<>();
            }

            model.addAttribute("favoritos", favoritos);
            model.addAttribute("totalFavoritos", favoritos.size());

            System.out.println(" Favoritos cargados: " + favoritos.size());

            return "productos/favorito";

        } catch (Exception e) {
            System.err.println(" Error al cargar favoritos: " + e.getMessage());
            e.printStackTrace();

            model.addAttribute("favoritos", new ArrayList<>());
            model.addAttribute("error", true);
            model.addAttribute("mensaje", "Error al cargar favoritos: " + e.getMessage());
            return "productos/favorito";
        }
    }

    /**
     * Agregar producto a favoritos (AJAX)
     */
    @PostMapping("/agregar/{productoId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> agregarFavorito(
            @PathVariable Long productoId,
            Authentication authentication) {

        Map<String, Object> response = new HashMap<>();

        try {
            System.out.println(" Intentando agregar producto " + productoId + " a favoritos");

            // Obtener usuario autenticado
            Long usuarioId = getUsuarioId(authentication);

            if (usuarioId == null) {
                response.put("success", false);
                response.put("mensaje", "Debes iniciar sesión para agregar favoritos");
                return ResponseEntity.status(401).body(response);
            }

            System.out.println(" Usuario ID: " + usuarioId);

            // Verificar si ya existe en favoritos
            if (favoritoService.esFavorito(productoId, usuarioId)) {
                System.out.println("ℹ El producto ya está en favoritos");
                response.put("success", false);
                response.put("yaExiste", true);
                response.put("mensaje", "Este producto ya está en favoritos");
                return ResponseEntity.ok(response);
            }

            // Agregar a favoritos
            Favoritos favorito = favoritoService.agregarFavorito(productoId, usuarioId);

            if (favorito != null) {
                System.out.println(" Producto agregado a favoritos exitosamente");
                response.put("success", true);
                response.put("mensaje", "¡Producto agregado a favoritos!");
                response.put("favoritoId", favorito.getId());
                return ResponseEntity.ok(response);
            } else {
                System.err.println(" No se pudo agregar a favoritos");
                response.put("success", false);
                response.put("mensaje", "No se pudo agregar a favoritos");
                return ResponseEntity.badRequest().body(response);
            }

        } catch (Exception e) {
            System.err.println(" Error al agregar a favoritos: " + e.getMessage());
            e.printStackTrace();

            response.put("success", false);
            response.put("mensaje", "Error: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * Eliminar favorito
     */
    @GetMapping("/eliminar/{favoritoId}")
    public String eliminarFavorito(
            @PathVariable Long favoritoId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            Long usuarioId = getUsuarioId(authentication);

            if (usuarioId == null) {
                redirectAttributes.addFlashAttribute("error", true);
                redirectAttributes.addFlashAttribute("mensaje", "Debes iniciar sesión");
                return "redirect:/login";
            }

            System.out.println("️ Eliminando favorito ID: " + favoritoId);

            favoritoService.eliminarFavorito(favoritoId);

            redirectAttributes.addFlashAttribute("success", true);
            redirectAttributes.addFlashAttribute("mensaje", "Producto eliminado de favoritos");

            System.out.println(" Favorito eliminado exitosamente");

        } catch (Exception e) {
            System.err.println(" Error al eliminar: " + e.getMessage());
            e.printStackTrace();

            redirectAttributes.addFlashAttribute("error", true);
            redirectAttributes.addFlashAttribute("mensaje", "Error al eliminar: " + e.getMessage());
        }

        return "redirect:/favoritos";
    }

    /**
     * Eliminar por producto ID (AJAX)
     */
    @DeleteMapping("/eliminar/producto/{productoId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> eliminarPorProducto(
            @PathVariable Long productoId,
            Authentication authentication) {

        Map<String, Object> response = new HashMap<>();

        try {
            Long usuarioId = getUsuarioId(authentication);

            if (usuarioId == null) {
                response.put("success", false);
                response.put("mensaje", "Debes iniciar sesión");
                return ResponseEntity.status(401).body(response);
            }

            favoritoService.eliminarFavoritoPorProductoYUsuario(productoId, usuarioId);

            response.put("success", true);
            response.put("mensaje", "Favorito eliminado");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("mensaje", "Error al eliminar: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * Verificar si es favorito (AJAX)
     */
    @GetMapping("/verificar/{productoId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> verificarFavorito(
            @PathVariable Long productoId,
            Authentication authentication) {

        Map<String, Object> response = new HashMap<>();

        try {
            Long usuarioId = getUsuarioId(authentication);

            if (usuarioId == null) {
                response.put("esFavorito", false);
                return ResponseEntity.ok(response);
            }

            boolean esFavorito = favoritoService.esFavorito(productoId, usuarioId);

            response.put("esFavorito", esFavorito);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("error", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * Contar favoritos de un producto
     */
    @GetMapping("/contar/{productoId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> contarFavoritos(@PathVariable Long productoId) {
        Map<String, Object> response = new HashMap<>();

        try {
            long count = favoritoService.contarFavoritos(productoId);
            response.put("count", count);
            response.put("success", true);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}