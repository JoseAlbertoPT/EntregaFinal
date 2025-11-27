package com.example.Lengendany.Controllers.auth;

import com.example.Lengendany.models.User;
import com.example.Lengendany.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * Página de login
     */
    @GetMapping("/login")
    public String mostrarLogin(
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            Model model) {

        if (error != null) {
            model.addAttribute("error", true);
            model.addAttribute("mensaje", "Email o contraseña incorrectos");
        }

        if (logout != null) {
            model.addAttribute("success", true);
            model.addAttribute("mensaje", "Sesión cerrada exitosamente");
        }

        return "auth/login";
    }

    /**
     * Página de registro
     */
    @GetMapping("/register")
    public String mostrarRegistro() {
        return "auth/register";
    }

    /**
     * Procesar registro
     */
    @PostMapping("/register")
    public String registrarUsuario(
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            @RequestParam("confirmPassword") String confirmPassword,
            RedirectAttributes redirectAttributes) {

        try {
            // Validaciones
            if (email == null || email.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", true);
                redirectAttributes.addFlashAttribute("mensaje", "El email es obligatorio");
                return "redirect:/register";
            }

            if (password == null || password.length() < 6) {
                redirectAttributes.addFlashAttribute("error", true);
                redirectAttributes.addFlashAttribute("mensaje", "La contraseña debe tener al menos 6 caracteres");
                return "redirect:/register";
            }

            if (!password.equals(confirmPassword)) {
                redirectAttributes.addFlashAttribute("error", true);
                redirectAttributes.addFlashAttribute("mensaje", "Las contraseñas no coinciden");
                return "redirect:/register";
            }

            if (userService.existsByEmail(email)) {
                redirectAttributes.addFlashAttribute("error", true);
                redirectAttributes.addFlashAttribute("mensaje", "El email ya está registrado");
                return "redirect:/register";
            }

            // Registrar usuario con rol CLIENTE
            userService.registerUser(email, password, "CLIENTE");

            redirectAttributes.addFlashAttribute("success", true);
            redirectAttributes.addFlashAttribute("mensaje", "¡Registro exitoso! Ahora puedes iniciar sesión");
            return "redirect:/login";

        } catch (Exception e) {
            System.err.println(" Error al registrar: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", true);
            redirectAttributes.addFlashAttribute("mensaje", "Error al registrar usuario");
            return "redirect:/register";
        }
    }
}