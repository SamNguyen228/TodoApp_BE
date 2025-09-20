package com.tinasoft.todoapp.controller;

import com.tinasoft.todoapp.dto.*;
import com.tinasoft.todoapp.model.User;
import com.tinasoft.todoapp.config.JwtUtils;
import com.tinasoft.todoapp.service.AuthService;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final AuthService authService;
  private final PasswordEncoder passwordEncoder;
  private final JwtUtils jwtUtils;

  public AuthController(AuthService authService, PasswordEncoder passwordEncoder, JwtUtils jwtUtils) {
    this.authService = authService;
    this.passwordEncoder = passwordEncoder;
    this.jwtUtils = jwtUtils;
  }

  @PostMapping("/register")
  public ResponseEntity<?> register(@RequestBody AuthRequest req) {
    try {
      User u = authService.register(req.getUsername(), req.getPassword());
      return ResponseEntity.ok(new AuthResponse(null, u.getUsername()));
    } catch (RuntimeException e) {
      return ResponseEntity
          .badRequest()
          .body(e.getMessage());
    }
  }

  @PostMapping("/login")
  public ResponseEntity<?> login(@RequestBody AuthRequest req) {
    return authService.findByUsername(req.getUsername())
        .map(u -> {
          if (passwordEncoder.matches(req.getPassword(), u.getPassword())) {
            String token = jwtUtils.generateToken(u.getUsername());
            return ResponseEntity.ok(new AuthResponse(token, u.getUsername()));
          } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
          }
        }).orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not found"));
  }

  @GetMapping("/username")
  public ResponseEntity<?> getCurrentUser(org.springframework.security.core.Authentication authentication) {
    if (authentication == null || !(authentication.getPrincipal() instanceof User)) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
    }
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(new AuthResponse(null, user.getUsername()));
  }
}
