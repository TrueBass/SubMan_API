package com.yurtar.features.jwt_auth.entity;

import java.time.Instant;
import java.util.UUID;

import com.yurtar.features.user.entity.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Entity
@Table (name = "refresh_tokens")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefreshToken {
    @Id
    @GeneratedValue (strategy = GenerationType.UUID)
    private UUID id;

    @Column (nullable = false, unique = true)
    private String token;

    @Column (nullable = false)
    private Instant expiresOn;

    @Column (nullable = false)
    private Instant createdAt;

    @OneToOne (fetch = FetchType.LAZY, optional = false)
    @JoinColumn (name = "user_id",
      referencedColumnName = "id",
      foreignKey = @ForeignKey(
        name = "fk_refresh_token_user"
      )
    )
    private User user;
}
