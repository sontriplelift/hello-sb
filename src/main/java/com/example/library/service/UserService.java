package com.example.library.service;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.library.dto.ChangePasswordRequest;
import com.example.library.dto.PageResponse;
import com.example.library.dto.UpdateUserStatusRequest;
import com.example.library.dto.UserResponse;
import com.example.library.entity.User;
import com.example.library.exception.BusinessException;
import com.example.library.exception.InvalidRequestException;
import com.example.library.repository.UserRepository;

@Service
public class UserService implements UserDetailsService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final RefreshTokenService refreshTokenService;

  private static final Logger logger = LoggerFactory.getLogger(AuthorService.class);

  public UserService(
    UserRepository userRepository,
    PasswordEncoder passwordEncoder,
    RefreshTokenService refreshTokenService
  ) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.refreshTokenService = refreshTokenService;
  }

  private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
      "id", "username", "createdAt");

  private void validateSort(Pageable pageable) {
    for (Sort.Order order : pageable.getSort()) {
      if (!ALLOWED_SORT_FIELDS.contains(order.getProperty())) {
        throw new InvalidRequestException(
            "Invalid sort field: " + order.getProperty());
      }
    }
  }
  
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    User user = userRepository.findByUsername(username)
      .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

    return org.springframework.security.core.userdetails.User
      .withUsername(username)
      .password(user.getPasswordHash())
      .roles(user.getRole().name())
      .disabled(!user.getEnabled())
      .build();
  }

  @Transactional
  public void changePassword(String username, ChangePasswordRequest changePasswordRequest) {
    User user = userRepository.findByUsername(username)
      .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

    if (passwordEncoder.matches(user.getPasswordHash(), changePasswordRequest.newPassword())) {
      throw new BusinessException("Current password is incorrect");
    }

    user.setPasswordHash(passwordEncoder.encode(changePasswordRequest.newPassword()));

    refreshTokenService.revokeAllActiveTokens(username, Instant.now());
  }

  @Transactional
  public void updateUserStatus(String username, UpdateUserStatusRequest updateUserStatusRequest) {
    User user = userRepository.findByUsername(username)
      .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

    Boolean enabled = updateUserStatusRequest.enabled();
    user.setEnabled(enabled);

    if (!enabled) {
      refreshTokenService.revokeAllActiveTokens(username, Instant.now());
    } 
  }

  // @Transactional(readOnly = true)
  // public PageResponse<UserResponse> searchUsers(
  //   String username,
  //   String role,
  //   Pageable pageable
  // ) {
  //   logger.debug(
  //       "Searching users with username={}, role={}, page={}, size={}, sort={}",
  //       username,
  //       role,
  //       pageable.getPageNumber(),
  //       pageable.getPageSize(),
  //       pageable.getSort()
  //   );

  //   validateSort(pageable);

  //   Page<User> userPage;
  // }
}
