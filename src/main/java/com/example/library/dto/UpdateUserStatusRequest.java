package com.example.library.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusRequest(
  @NotNull Boolean enabled
) {
  
}
