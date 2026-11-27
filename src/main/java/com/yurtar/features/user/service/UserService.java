package com.yurtar.features.user.service;

import com.yurtar.features.user.repository.UserRepository;
import lombok.AllArgsConstructor;

import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UserService implements UserDetailsService {

  private final UserRepository repository;

  @Override @NullMarked
  public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
    return repository.findByEmail(email).orElseThrow(
      () -> new UsernameNotFoundException("User not found with email: " + email)
    );
  }
}
