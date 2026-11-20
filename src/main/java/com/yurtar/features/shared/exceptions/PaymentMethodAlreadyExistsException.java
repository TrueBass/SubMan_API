package com.yurtar.features.shared.exceptions;

public class PaymentMethodAlreadyExistsException extends RuntimeException {
  public PaymentMethodAlreadyExistsException(String message) {
    super(message);
  }
}
