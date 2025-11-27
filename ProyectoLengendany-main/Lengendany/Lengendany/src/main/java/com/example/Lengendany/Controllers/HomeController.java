package com.example.Lengendany.Controllers;

import com.example.Lengendany.models.User;
import com.example.Lengendany.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @Autowired
    private UserService userService;

    /**
     *  Ruta raíz - TODOS van a la tienda al iniciar sesión
     */
    @GetMapping("/")
    public String home(Authentication auth) {
        System.out.println("═══════════════════════════════════════════");
        System.out.println(" ACCESO A RUTA RAÍZ");
        System.out.println("═══════════════════════════════════════════");

        try {
            if (auth == null || !auth.isAuthenticated()) {
                System.err.println(" Usuario no autenticado");
                return "redirect:/login";
            }

            String email = auth.getName();
            System.out.println(" Email autenticado: " + email);

            User usuario = userService.findByEmail(email);
            if (usuario == null) {
                System.err.println(" Usuario no encontrado en BD");
                return "redirect:/login";
            }

            String rol = usuario.getRol();
            System.out.println("Rol del usuario: " + rol);

            // TODOS van a la tienda (ADMIN y CLIENTE)
            System.out.println(" Redirigiendo a /tienda (" + rol + ")");
            return "redirect:/tienda";

        } catch (Exception e) {
            System.err.println(" Error en home: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/login";
        }
    }
}