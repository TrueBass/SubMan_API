package com.yurtar.features.subs.dto;

import com.yurtar.features.shared.enums.BillingCycle;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record SubscriptionRequest(

        @NotBlank
        @Size(max = 100, min = 3)
        String title,

        @Size(max = 50, min = 3)
        String plan,

        @NotNull
        @DecimalMin("0.00")
        BigDecimal price,

        @NotNull
        BillingCycle billingCycle,

        @NotNull
        LocalDate startDate,

        @NotNull
        UUID paymentMethodId

) { }
