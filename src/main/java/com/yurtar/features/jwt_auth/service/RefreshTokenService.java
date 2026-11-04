package com.yurtar.features.jwt_auth.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yurtar.features.jwt_auth.entity.RefreshToken;
import com.yurtar.features.jwt_auth.repository.RefreshTokenRepository;
import com.yurtar.features.shared.exceptions.TokenNotFoundException;
import com.yurtar.features.shared.exceptions.UnauthorizedException;
import com.yurtar.features.user.entity.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

  @Value("${refresh.token.expiration}")
  private long refreshTokenExpirationMillis;

  private final RefreshTokenRepository refreshTokenRepository;

  // Each user has one refresh token, so issuing a new one invalidates the old one
  @Transactional
  public RefreshToken createRefreshToken(User user) {
    Instant now = Instant.now();

    RefreshToken refreshToken = refreshTokenRepository.findByUser(user)
      .orElseGet(() -> RefreshToken.builder().user(user).build());
    refreshToken.setToken(UUID.randomUUID().toString());
    refreshToken.setCreatedAt(now);
    refreshToken.setExpiresOn(now.plusMillis(refreshTokenExpirationMillis));

    return refreshTokenRepository.save(refreshToken);
  }

  // Not @Transactional: throwing after the delete would roll the delete back
  public RefreshToken getValidToken(String token) {
    RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
      .orElseThrow(() -> new TokenNotFoundException("Refresh token not found"));

    if (refreshToken.getExpiresOn().isBefore(Instant.now())) {
      refreshTokenRepository.delete(refreshToken);
      throw new UnauthorizedException("Refresh token expired");
    }

    return refreshToken;
  }
}
