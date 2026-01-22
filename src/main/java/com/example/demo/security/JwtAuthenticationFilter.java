package com.example.demo.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        System.out.println("=== JWT FILTER HIT ===");

        if (header == null || !header.startsWith("Bearer ")) {
            System.out.println("No Authorization header");
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(7);

        System.out.println("JWT Token received: " + token);

        try {
            boolean valid = JwtUtil.validateToken(token);
            System.out.println("Token valid: " + valid);

            if (valid) {

                String email = JwtUtil.extractEmail(token);
                String role = JwtUtil.extractRole(token);

                System.out.println("JWT Email: " + email);
                System.out.println("JWT Role: " + role);

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                email,
                                null,
                                List.of(new SimpleGrantedAuthority(role))
                        );

                System.out.println("Authorities set: " + authentication.getAuthorities());

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }

        } catch (Exception e) {
            System.out.println("JWT ERROR: " + e.getMessage());
        }

        filterChain.doFilter(request, response);
    }

}
