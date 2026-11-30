package com.example.library.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
  @NotBlank(message = "Username must not be blank")
  @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
  @Pattern(
      regexp = "^[a-z0-9_]+$",
      message = "Username can only contain lowercase letters, numbers and underscores"
  )
  String username,

  @NotBlank(message = "Password must not be blank")
  @Size(min = 8, message = "Password must be at least 8 characters") 
  String password
) {
  
}
