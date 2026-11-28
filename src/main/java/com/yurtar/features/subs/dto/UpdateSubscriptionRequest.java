package com.yurtar.features.subs.dto;

import java.math.BigDecimal;
import java.util.UUID;

import com.yurtar.features.shared.enums.BillingCycle;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

public record UpdateSubscriptionRequest(
  
  @Size (min=3, max=100)
  String title,

  @Size (min=3, max=50)
  String plan,

  @DecimalMin("0.00")
  BigDecimal price,
  
  BillingCycle billingCycle,

  UUID paymentMethodId

) { }
