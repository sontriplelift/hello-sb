package com.example.library.dto;

import com.example.library.entity.Role;

public record RegisterResponse(
  Long id,
  String username,
  Role role
) {
  
}
