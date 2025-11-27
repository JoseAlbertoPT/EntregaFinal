package com.example.Lengendany.config;

import com.example.Lengendany.services.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.ignoringRequestMatchers(
                        "/favoritos/agregar/**",
                        "/favoritos/eliminar/**",
                        "/favoritos/verificar/**",
                        "/favoritos/contar/**"
                ))

                .authorizeHttpRequests(authorize -> authorize
                        // ========== RUTAS PÚBLICAS ==========
                        .requestMatchers(
                                "/login",
                                "/register",
                                "/css/**",
                                "/js/**",
                                "/static/img/**",
                                "/images/**",
                                "/lib/**",
                                "/static/**",
                                "/webjars/**",
                                "/favicon.ico",
                                "/error"
                        ).permitAll()

                        // ========== RUTAS SOLO ADMIN ==========
                        .requestMatchers(
                                "/productos",           // Inventario/Listado
                                "/create",              // Crear producto
                                "/editar/**",           // Editar producto
                                "/guardar",             // Guardar producto
                                "/eliminar/**",         // Eliminar producto
                                "/admin/**"             // Otras rutas admin
                        ).hasRole("ADMIN")

                        // ========== RUTAS PARA CLIENTES (y ADMIN también puede acceder) ==========
                        .requestMatchers(
                                "/tienda",
                                "/tienda/**",
                                "/favoritos",
                                "/favoritos/**",
                                "/carrito/**",
                                "/pedido/**",
                                "/checkout/**",
                                "/ordenes/**",
                                "/perfil/**",
                                "/analytics/**"
                        ).hasAnyRole("CLIENTE", "ADMIN")

                        // ========== RUTA RAÍZ ==========
                        .requestMatchers("/").authenticated()

                        // Cualquier otra ruta requiere autenticación
                        .anyRequest().authenticated()
                )

                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/tienda", true) // TODOS van directo a tienda
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .failureUrl("/login?error=true")
                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )

                .exceptionHandling(exception -> exception
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            System.err.println(" ACCESO DENEGADO: " + request.getRequestURI());
                            System.err.println("Usuario: " + (request.getUserPrincipal() != null ?
                                    request.getUserPrincipal().getName() : "No autenticado"));
                            response.sendRedirect("/login?error=access_denied");
                        })
                )

                .userDetailsService(userDetailsService);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}