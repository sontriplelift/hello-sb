package com.example.library.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.library.entity.Role;
import com.example.library.entity.User;
import com.example.library.repository.UserRepository;

@Component
public class InitialUserInitializer implements ApplicationRunner {

  private final LibraryProperties libraryProperties;
  private final PasswordEncoder passwordEncoder;
  private final UserRepository userRepository;

  public InitialUserInitializer(
      LibraryProperties libraryProperties,
      PasswordEncoder passwordEncoder,
      UserRepository userRepository) {
    this.libraryProperties = libraryProperties;
    this.passwordEncoder = passwordEncoder;
    this.userRepository = userRepository;
  }

  @Override
  @Transactional
  public void run(ApplicationArguments args) throws Exception {
    createInitialUser(
        "librarian",
        libraryProperties.security().adminPassword(),
        Role.ADMIN);

    createInitialUser(
        "reader",
        libraryProperties.security().readerPassword(),
        Role.USER);
  }

  private void createInitialUser(
      String username,
      String rawPassword,
      Role role) {
    if (userRepository.findByUsername(username).isPresent()) {
      return;
    }

    User user = new User();
    user.setUsername(username);
    user.setPasswordHash(passwordEncoder.encode(rawPassword));
    user.setRole(role);
    user.setEnabled(true);

    userRepository.save(user);
  }
}
