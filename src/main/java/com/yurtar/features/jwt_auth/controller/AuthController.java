package com.yurtar.features.jwt_auth.controller;

import com.yurtar.features.jwt_auth.dto.AuthResponse;
import com.yurtar.features.jwt_auth.dto.LoginRequest;
import com.yurtar.features.jwt_auth.dto.SignupRequest;
import com.yurtar.features.jwt_auth.dto.RefreshTokenRequest;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@AllArgsConstructor
@RestController
@RequestMapping("/auth")
public class AuthController {

  @GetMapping("/welcome")
  public String welcome() {
    return "Welcome to unsecured endpoint";
  }

  @PostMapping("/signup")
  public ResponseEntity<AuthResponse> signup(@Valid @RequestBody SignupRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(authService.signup(request));
  }

  @PostMapping("/login")
  public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
    return ResponseEntity.ok(authService.login(request));
  }

  @PostMapping("/refresh")
  public ResponseEntity<AuthResponse> refresh(@RequestBody RefreshTokenRequest request) {
    return ResponseEntity.ok(authService.refresh(request.getRefreshToken()));
  }

  @PostMapping("/logout")
  public ResponseEntity<Void> logout(@RequestBody RefreshTokenRequest request) {
    authService.logout(request.getRefreshToken());
    return ResponseEntity.noContent().build();
  }
}
