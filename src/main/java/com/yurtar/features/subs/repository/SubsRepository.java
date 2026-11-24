package com.yurtar.features.subs.repository;

import com.yurtar.features.subs.dto.SubscriptionDto;
import com.yurtar.features.subs.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubsRepository extends JpaRepository<Subscription, UUID> {

  Optional<Subscription> findByIdAndUserId(UUID id, UUID userId);

  boolean existsByPaymentMethodId(UUID paymentMethodId);

  @Query("SELECT new com.yurtar.features.subs.dto.SubscriptionDto(" +
          "s.id, s.title, s.plan, s.price, s.billingCycle, s.nextBillingDate, s.paymentMethod.id) " +
          "FROM Subscription s WHERE s.user.id = :userId")
  List<SubscriptionDto> findAllByUserId(UUID userId);
}
