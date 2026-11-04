package com.yurtar.features.jwt_auth.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yurtar.features.jwt_auth.dto.AuthResponse;
import com.yurtar.features.jwt_auth.dto.LoginRequest;
import com.yurtar.features.jwt_auth.dto.RegisterRequest;
import com.yurtar.features.shared.dto.UserResponse;
import com.yurtar.features.shared.exceptions.UserAlreadyExistsException;
import com.yurtar.features.user.entity.User;
import com.yurtar.features.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

  private final JwtService jwtService;
  private final RefreshTokenService refreshTokenService;
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final AuthenticationManager authenticationManager;

  @Transactional
  public AuthResponse register(RegisterRequest request) {
    if(userRepository.existsByEmail(request.getEmail())) {
      throw new UserAlreadyExistsException(
        String.format("User with email %s already exists", request.getEmail())
      );
    }

    if(userRepository.existsByUsername(request.getUsername())) {
      throw new UserAlreadyExistsException(
        String.format("User with username %s already exists", request.getUsername())
      );
    }

    User user = User.builder()
      .username(request.getUsername())
      .email(request.getEmail())
      .password(passwordEncoder.encode(request.getPassword()))
      .build();

    // Log the user in immediately after registration
    return issueTokens(userRepository.save(user));
  }

  public AuthResponse login(LoginRequest request) {
    Authentication authentication = authenticationManager.authenticate(
      new UsernamePasswordAuthenticationToken(
        request.getEmail(),
        request.getPassword()
      )
    );

    // If we get here, credentials are valid and the principal is our User
    return issueTokens((User) authentication.getPrincipal());
  }

  public AuthResponse refresh(String refreshToken) {
    return issueTokens(refreshTokenService.getValidToken(refreshToken).getUser());
  }

  private AuthResponse issueTokens(User user) {
    return AuthResponse.builder()
      .accessToken(jwtService.generateToken(user))
      .refreshToken(refreshTokenService.createRefreshToken(user).getToken())
      .user(new UserResponse(user.getEmail(), user.getDisplayName()))
      .build();
  }
}
