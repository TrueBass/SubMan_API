package com.yurtar.features.payment_methods.repository;

import com.yurtar.features.payment_methods.dto.PaymentMethodDto;
import com.yurtar.features.payment_methods.entity.PaymentMethod;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, UUID> {
  Optional<PaymentMethod> findByIdAndUserId(UUID id, UUID userId);
  Optional<PaymentMethod> findByLabel(String label);

  boolean existsByLabel(String label);

  @Query(
    "SELECT new com.yurtar.features.payment_methods.dto.PaymentMethodDto(" +
      "p.id, p.label, p.type, p.lastFourDigits)" +
    " FROM PaymentMethod p" +
    " WHERE p.user.id = :userId"
  )
  List<PaymentMethodDto> findAll(UUID userId);
}
