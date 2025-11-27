package com.student.backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

/**
 * JWT filter:
 * - validates token using JwtUtil
 * - if valid, creates a simple Authentication with ROLE_USER and sets it into SecurityContext
 * - skips auth/ oauth2/ login/error endpoints
 */
@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7).trim();
            try {
                // validate token and parse claims
                Jws<Claims> jws = jwtUtil.validateToken(token);
                Claims claims = jws.getBody();

                // extract useful info from token
                String subject = claims.getSubject(); // you stored studentId or email as subject
                String email = claims.get("email", String.class);

                // create a simple Authentication object. Adjust authorities if you need roles.
                // We put email as principal if available, else subject.
                String principal = Objects.requireNonNullElse(email, subject);

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                principal,
                                null,
                                List.of(new SimpleGrantedAuthority("ROLE_USER"))
                        );

                // set details if you want (optional)
                authentication.setDetails(claims);

                // set authentication into context
                SecurityContextHolder.getContext().setAuthentication(authentication);

            } catch (Exception e) {
                // invalid token -> reject request with 401
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Invalid or expired JWT\"}");
                response.getWriter().flush();
                return;
            }
        }
        // continue filter chain
        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // allow unauthenticated access to these paths (adjust if your paths differ)
        String path = request.getRequestURI();
        return path.startsWith("/auth")
                || path.startsWith("/oauth2")
                || path.startsWith("/login")                // spring default oauth2 login redirect
                || path.startsWith("/error")
                || path.startsWith("/actuator");           // permit actuator endpoints if desired
    }
}
