package com.yurtar.features.jwt_auth.dto;

import com.yurtar.features.shared.dto.UserResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class AuthResponse {
  private String accessToken;
  @Builder.Default
  private String accessTokenType = "Bearer";
  private String refreshToken;
  private UserResponse user;
}
