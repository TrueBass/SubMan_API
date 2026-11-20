package com.yurtar.features.payment_methods.dto;

import java.util.UUID;

import com.yurtar.features.shared.enums.PaymentMethodType;

import lombok.Builder;

@Builder 
public record PaymentMethodDto(
  UUID id,
  String label,
  PaymentMethodType type,
  String lastFourDigits
) { }
