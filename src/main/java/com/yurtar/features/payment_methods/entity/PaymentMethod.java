package com.yurtar.features.payment_methods.entity;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.yurtar.features.shared.enums.PaymentMethodType;
import com.yurtar.features.user.entity.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table (name = "payment_methods")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentMethod {

  @Id
  @GeneratedValue (strategy = GenerationType.UUID)
  private UUID id;

  @ManyToOne (fetch = FetchType.LAZY, optional = false)
  @JoinColumn (name = "user_id",
    referencedColumnName = "id",
    nullable = false,
    foreignKey = @ForeignKey(
      name = "fk_payment_method_user"
    )
  )
  private User user;

  @Column (nullable = false)
  private String label;

  @Enumerated (EnumType.STRING)
  @Column (nullable = false)
  private PaymentMethodType type;

  @Column (length = 4)
  private String lastFourDigits;

  @CreationTimestamp
  @Column (nullable = false, updatable = false)
  private Instant createdAt;

  @UpdateTimestamp
  @Column (nullable = false)
  private Instant updatedAt;

}
