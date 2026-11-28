package com.yurtar.features.user.controller;

import com.yurtar.features.jwt_auth.dto.AuthResponse;
import com.yurtar.features.jwt_auth.service.AuthService;
import com.yurtar.features.user.dto.ChangeEmailRequest;
import com.yurtar.features.user.dto.ChangePasswordRequest;
import com.yurtar.features.user.dto.ChangeUsernameRequest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

  private final AuthService authService;

  @PutMapping("/me/password")
  public ResponseEntity<Void> changePassword(
    @AuthenticationPrincipal(expression = "id") UUID userId,
    @Valid @RequestBody ChangePasswordRequest changePasswordRequest
  ) {
    authService.changePassword(userId, changePasswordRequest);
    return ResponseEntity.noContent().build();
  }

  @PutMapping("/me/username")
  public ResponseEntity<Void> changeUsername(
    @AuthenticationPrincipal(expression = "id") UUID userId,
    @Valid @RequestBody ChangeUsernameRequest changeUsernameRequest
  ) {
    authService.changeUsername(userId, changeUsernameRequest);
    return ResponseEntity.noContent().build();
  }

  @PutMapping("/me/email")
  public ResponseEntity<AuthResponse> changeEmail(
    @AuthenticationPrincipal(expression = "id") UUID userId,
    @Valid @RequestBody ChangeEmailRequest changeEmailRequest
  ) {
    return ResponseEntity.ok(
      authService.changeEmail(userId, changeEmailRequest)
    );
  }

}