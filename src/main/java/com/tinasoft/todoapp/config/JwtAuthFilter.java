package com.tinasoft.todoapp.config;

import com.tinasoft.todoapp.model.User;
import com.tinasoft.todoapp.service.AuthService;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Collections;

public class JwtAuthFilter extends OncePerRequestFilter {

  private final JwtUtils jwtUtils;
  private final AuthService authService;

  public JwtAuthFilter(JwtUtils jwtUtils, AuthService authService) {
    this.jwtUtils = jwtUtils;
    this.authService = authService;
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {

    String header = request.getHeader("Authorization");
    String token = null;
    if (header != null && header.startsWith("Bearer ")) {
      token = header.substring(7);
    }

    if (token != null && jwtUtils.validateJwtToken(token)) {
      String username = jwtUtils.getUsernameFromToken(token);
      User user = authService.findByUsername(username).orElse(null);
      if (user != null) {
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
            user, null, Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(auth);
      }
    }
    filterChain.doFilter(request, response);
  }
}
