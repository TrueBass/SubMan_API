package com.yurtar.features.jwt_auth.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.yurtar.features.jwt_auth.entity.RefreshToken;
import com.yurtar.features.user.entity.User;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
  Optional<RefreshToken> findByUser(User user);

  @EntityGraph(attributePaths = "user")
  Optional<RefreshToken> findByToken(String token);
}
