package com.fernando.backend.tesloshop.backend_tesloshop.security;

import com.fernando.backend.tesloshop.backend_tesloshop.models.entities.User;
import com.fernando.backend.tesloshop.backend_tesloshop.repositories.UserRepositorie;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepositorie userRepositorie;

    public JwtAuthFilter(JwtService jwtService, UserRepositorie userRepositorie) {
        this.jwtService = jwtService;
        this.userRepositorie = userRepositorie;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        // ✅ No filtrar login/register
        String path = request.getServletPath();
        if (path.startsWith("/api/auth") || path.equals("/api/users/register")) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");

        // Si no viene token, dejamos que siga (security decidirá si bloquea)
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        // Si ya hay auth en el contexto, seguimos
        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            filterChain.doFilter(request, response);
            return;
        }

        // Validar token
        if (!jwtService.isTokenValid(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Extraer email del token
        String email;
        try {
            email = jwtService.extractEmail(token);
        } catch (Exception e) {
            filterChain.doFilter(request, response);
            return;
        }

        // Buscar usuario en DB
        User user = userRepositorie.findByEmail(email).orElse(null);
        if (user == null) {
            filterChain.doFilter(request, response);
            return;
        }

        // Crear authorities desde role
        // Ejemplo: ROLE_ADMIN / ROLE_USER
        List<SimpleGrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority(user.getRole()));

        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                user, // principal
                null,
                authorities);

        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        SecurityContextHolder.getContext().setAuthentication(authToken);
        System.out.println("AUTH HEADER: " + request.getHeader("Authorization"));
        filterChain.doFilter(request, response);
    }
}
