package com.example.library.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.library.dto.AuthorResponse;
import com.example.library.dto.ChangePasswordRequest;
import com.example.library.dto.PageResponse;
import com.example.library.dto.UpdateUserStatusRequest;
import com.example.library.dto.UserResponse;
import com.example.library.service.UserService;

import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "User", description = "API User")
@RestController
@RequestMapping("api/users")
public class UserController {

  private final UserService userService;

  public UserController(
    UserService userService
  ) {
    this.userService = userService;
  }

  @PutMapping("/me/password")
  public ResponseEntity<Void> changePassword(
    @AuthenticationPrincipal UserDetails userDetails,
    @Valid @RequestBody ChangePasswordRequest changePasswordRequest
  ) {
    userService.changePassword(userDetails.getUsername(), changePasswordRequest);

    return ResponseEntity.noContent().build();
  }

  @PatchMapping("{username}/status")
  public ResponseEntity<Void> updateUserStatus(
    @PathVariable String username,
    @Valid @RequestBody UpdateUserStatusRequest updateUserStatusRequest,
    @AuthenticationPrincipal UserDetails userDetails
  ) {
    userService.updateUserStatus(username, updateUserStatusRequest, userDetails.getUsername());

    return ResponseEntity.noContent().build();
  }

  @GetMapping
  public ResponseEntity<PageResponse<UserResponse>> getUsers() {
    return ResponseEntity.ok(userService.getUsers());
  }
}
