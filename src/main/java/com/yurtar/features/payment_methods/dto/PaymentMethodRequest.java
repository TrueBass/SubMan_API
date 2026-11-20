package com.yurtar.features.payment_methods.dto;

import com.yurtar.features.shared.enums.PaymentMethodType;

public record PaymentMethodRequest(
  String label,
  String lastFourDigits,
  PaymentMethodType type
) { }