package com.example.Lengendany.Controllers.tienda;

import com.example.Lengendany.models.Carrito;
import com.example.Lengendany.models.User;
import com.example.Lengendany.services.CarritoService;
import com.example.Lengendany.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/carrito")
public class CarritoApiController {

    @Autowired
    private CarritoService carritoService;

    @Autowired
    private UserService userService;

    /**
     *  Obtener el número de items en el carrito
     */
    @GetMapping("/count")
    public ResponseEntity<Map<String, Object>> obtenerContadorCarrito(Authentication auth) {
        Map<String, Object> response = new HashMap<>();

        try {
            if (auth == null || !auth.isAuthenticated()) {
                response.put("count", 0);
                response.put("authenticated", false);
                return ResponseEntity.ok(response);
            }

            User usuario = userService.findByEmail(auth.getName());
            if (usuario == null) {
                response.put("count", 0);
                response.put("authenticated", false);
                return ResponseEntity.ok(response);
            }

            List<Carrito> carrito = carritoService.obtenerCarritoPorUsuario(usuario.getId());

            int totalItems = 0;
            if (carrito != null && !carrito.isEmpty()) {
                for (Carrito item : carrito) {
                    totalItems += item.getCantidad();
                }
            }

            response.put("count", totalItems);
            response.put("authenticated", true);
            response.put("items", carrito != null ? carrito.size() : 0);

            System.out.println(" Contador carrito solicitado - Usuario: " + usuario.getEmail() + " - Items: " + totalItems);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println(" Error al obtener contador del carrito: " + e.getMessage());
            response.put("count", 0);
            response.put("error", true);
            response.put("mensaje", e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
}