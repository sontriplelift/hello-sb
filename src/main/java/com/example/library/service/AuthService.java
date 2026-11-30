package com.example.library.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.library.dto.RegisterRequest;
import com.example.library.dto.RegisterResponse;
import com.example.library.entity.Role;
import com.example.library.entity.User;
import com.example.library.exception.DuplicateResourceException;
import com.example.library.repository.UserRepository;

@Service
public class AuthService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public AuthService(
    UserRepository userRepository,
    PasswordEncoder passwordEncoder
  ) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Transactional
  public RegisterResponse register(RegisterRequest registerRequest) {
    if (userRepository.findByUsername(registerRequest.username()).isPresent()) {
      throw new DuplicateResourceException(
          "Username already exists"
      );
    }

    User user = new User(
      registerRequest.username(),
      passwordEncoder.encode(registerRequest.password()),
      Role.USER,
      true
    );

    userRepository.save(user);

    return new RegisterResponse(
      user.getId(),
      user.getUsername(),
      user.getRole()
    );
  }
  
}
