package com.example.library.dto;

import com.example.library.entity.Role;
import java.time.Instant;

public record UserResponse(
    Long id,
    String username,
    Role role,
    boolean enabled,
    Instant createdAt
) {}