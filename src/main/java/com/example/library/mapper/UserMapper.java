package com.example.library.mapper;

import org.springframework.stereotype.Component;

import com.example.library.dto.UserResponse;
import com.example.library.entity.User;

@Component
public class UserMapper {

  public UserResponse toResponse(User user) {
    if (user == null) {
      return null;
    }
    return new UserResponse(
      user.getId(),
      user.getUsername(),
      user.getRole(),
      user.getEnabled(),
      user.getCreatedAt()
    );
  }

}
