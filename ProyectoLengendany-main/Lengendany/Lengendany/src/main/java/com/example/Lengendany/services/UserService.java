package com.example.Lengendany.services;

import com.example.Lengendany.models.User;
import com.example.Lengendany.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Registrar nuevo usuario
     */
    @Transactional
    public User registerUser(String email, String password, String rol) {
        try {
            if (userRepository.existsByEmail(email)) {
                throw new RuntimeException("El email ya está registrado");
            }

            User user = new User();
            user.setEmail(email);
            user.setPassword(passwordEncoder.encode(password));
            user.setRol(rol != null && !rol.trim().isEmpty() ? rol : "CLIENTE");
            user.setActivo(true);
            user.setFechaRegistro(LocalDateTime.now());

            System.out.println("✅ Registrando usuario: " + email + " | Rol: " + user.getRol());
            return userRepository.save(user);
        } catch (Exception e) {
            System.err.println("❌ Error al registrar usuario: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al registrar usuario", e);
        }
    }

    /**
     * Buscar usuario por email
     */
    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        try {
            return userRepository.findByEmail(email).orElse(null);
        } catch (Exception e) {
            System.err.println("❌ Error al buscar usuario por email: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Buscar usuario por ID
     */
    @Transactional(readOnly = true)
    public User findById(Long id) {
        try {
            return userRepository.findById(id).orElse(null);
        } catch (Exception e) {
            System.err.println("❌ Error al buscar usuario por ID: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Verificar si existe un email
     */
    public boolean existsByEmail(String email) {
        try {
            return userRepository.existsByEmail(email);
        } catch (Exception e) {
            System.err.println("❌ Error al verificar existencia de email: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}