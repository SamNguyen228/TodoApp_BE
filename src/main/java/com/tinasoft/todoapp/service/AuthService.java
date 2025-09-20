package com.tinasoft.todoapp.service;

import com.tinasoft.todoapp.model.User;
import com.tinasoft.todoapp.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class AuthService {
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  public User register(String username, String password) {
    if (userRepository.existsByUsername(username)) {
      throw new RuntimeException("Username already exist!");
    }
    User u = User.builder()
        .username(username)
        .password(passwordEncoder.encode(password))
        .role("USER")
        .build();
    return userRepository.save(u);
  }

  public Optional<User> findByUsername(String username) {
    return userRepository.findByUsername(username);
  }
}

