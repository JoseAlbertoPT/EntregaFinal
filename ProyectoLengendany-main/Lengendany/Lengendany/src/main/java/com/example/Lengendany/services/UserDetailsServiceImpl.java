package com.example.Lengendany.services;

import com.example.Lengendany.models.User;
import com.example.Lengendany.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        System.out.println("🔍 Buscando usuario: " + email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    System.err.println("❌ Usuario no encontrado: " + email);
                    return new UsernameNotFoundException("Usuario no encontrado: " + email);
                });

        // Verificar que el usuario esté activo
        if (!user.getActivo()) {
            System.err.println("❌ Usuario inactivo: " + email);
            throw new UsernameNotFoundException("Usuario inactivo: " + email);
        }

        System.out.println("✅ Usuario encontrado: " + user.getEmail() + " | Rol: " + user.getRol());

        // Asegurar que el rol tenga el prefijo ROLE_
        String rol = user.getRol();
        if (rol == null || rol.trim().isEmpty()) {
            rol = "CLIENTE"; // Rol por defecto
        }
        if (!rol.startsWith("ROLE_")) {
            rol = "ROLE_" + rol;
        }

        System.out.println("✅ Rol procesado: " + rol);

        List<GrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority(rol)
        );

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                user.getActivo(), // enabled
                true, // accountNonExpired
                true, // credentialsNonExpired
                true, // accountNonLocked
                authorities
        );
    }
}