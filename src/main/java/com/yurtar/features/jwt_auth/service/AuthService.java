package com.yurtar.features.jwt_auth.service;

import java.util.UUID;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yurtar.features.jwt_auth.dto.AuthResponse;
import com.yurtar.features.jwt_auth.dto.LoginRequest;
import com.yurtar.features.jwt_auth.dto.RegisterRequest;
import com.yurtar.features.user.dto.ChangeEmailRequest;
import com.yurtar.features.user.dto.ChangePasswordRequest;
import com.yurtar.features.user.dto.ChangeUsernameRequest;
import com.yurtar.features.user.dto.UserResponse;
import com.yurtar.features.shared.exceptions.InvalidPasswordException;
import com.yurtar.features.shared.exceptions.ResourceNotFoundException;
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

  @Transactional
  public AuthResponse changeEmail(UUID userId, ChangeEmailRequest changeEmailRequest) {
    User user = userRepository.findById(userId).orElseThrow(
      ()->new ResourceNotFoundException("User", userId)
    );

    if(!passwordEncoder.matches(changeEmailRequest.currentPassword(), user.getPassword())) {
      throw new InvalidPasswordException("Password is incorrect.");
    }

    if(!userRepository.existsByEmail(changeEmailRequest.newEmail())) {
      throw new UserAlreadyExistsException("Email is already in use.");
    }

    user.setEmail(changeEmailRequest.newEmail());
    return issueTokens(user);
  }

  @Transactional 
  public void changePassword(UUID userId, ChangePasswordRequest changePasswordRequest) {
    User user = userRepository.findById(userId).orElseThrow(
      ()->new ResourceNotFoundException("User", userId)
    );

    if(!passwordEncoder.matches(changePasswordRequest.oldPassword(), user.getPassword())) {
      throw new InvalidPasswordException("Old password is incorrect.");
    }

    if(passwordEncoder.matches(changePasswordRequest.newPassword(), user.getPassword())) {
      throw new InvalidPasswordException(
        "New password must be different from the old one."
      );
    }

    user.setPassword(passwordEncoder.encode(changePasswordRequest.newPassword()));
  }

  @Transactional
  public void changeUsername(UUID userId, ChangeUsernameRequest changeUsernameRequest) {
    User user = userRepository.findById(userId).orElseThrow(
      ()->new ResourceNotFoundException("User", userId)
    );

    if(!passwordEncoder.matches(changeUsernameRequest.currentPassword(), user.getPassword())) {
      throw new InvalidPasswordException("Password is incorrect.");
    }

    if(userRepository.existsByUsername(changeUsernameRequest.newUsername())) {
      throw new UserAlreadyExistsException("Username is already in use.");
    }

    user.setUsername(changeUsernameRequest.newUsername());
  }
}
