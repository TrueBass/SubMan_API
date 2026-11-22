package com.yurtar.features.subs.dto;

import com.yurtar.features.shared.enums.BillingCycle;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Builder
public record SubscriptionDto(
        UUID id,
        String title,
        String plan,
        BigDecimal price,
        BillingCycle billingCycle,
        LocalDate nextBillingDate,
        UUID paymentMethodId
) { }
