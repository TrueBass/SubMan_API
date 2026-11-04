package com.yurtar.features.jwt_auth.controller;

import com.yurtar.features.jwt_auth.dto.AuthResponse;
import com.yurtar.features.jwt_auth.dto.LoginRequest;
import com.yurtar.features.jwt_auth.dto.RefreshTokenDto;
import com.yurtar.features.jwt_auth.service.AuthService;
import com.yurtar.features.jwt_auth.dto.RegisterRequest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/auth")
public class AuthController {

  private final AuthService authService;

  @GetMapping("/welcome")
  public String welcome() {
    return "Welcome to unsecured endpoint";
  }

  @PostMapping("/register")
  public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
  }

  @PostMapping("/login")
  public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
    return ResponseEntity.ok(authService.login(request));
  }

  @PostMapping("/refresh")
  public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshTokenDto dto) {
    return ResponseEntity.ok(authService.refresh(dto.getRefreshToken()));
  }
}
