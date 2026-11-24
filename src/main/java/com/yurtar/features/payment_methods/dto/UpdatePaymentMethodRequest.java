package com.yurtar.features.payment_methods.dto;

import com.yurtar.features.shared.enums.PaymentMethodType;

import jakarta.validation.constraints.Size;

public record UpdatePaymentMethodRequest(
  @Size(min=3, max=100) String label,
  PaymentMethodType type,
  @Size(min=4, max=4) String lastFourDigits
) { }
