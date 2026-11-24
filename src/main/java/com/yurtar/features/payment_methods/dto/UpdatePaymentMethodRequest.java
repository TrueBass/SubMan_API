package com.yurtar.features.payment_methods.dto;

import com.yurtar.features.shared.enums.PaymentMethodType;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdatePaymentMethodRequest(
  
  @Size(min=3, max=100)
  String label,
  
  PaymentMethodType type,

  @Pattern(regexp = "^$|^\\d{4}$", message = "must be empty or exactly 4 digits")
  String lastFourDigits

) { }
