package com.yurtar.features.payment_methods.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.yurtar.features.payment_methods.dto.PaymentMethodDto;
import com.yurtar.features.payment_methods.dto.PaymentMethodRequest;
import com.yurtar.features.payment_methods.dto.UpdatePaymentMethodRequest;
import com.yurtar.features.payment_methods.service.PaymentMethodService;
import com.yurtar.features.user.entity.User;
import com.yurtar.utils.Mapper;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping ("/pays")
public class PaymentMethodController {

  private final PaymentMethodService paymentMethodService;

  @GetMapping("/all")
  public ResponseEntity<List<PaymentMethodDto>> getPaymentMethods(@AuthenticationPrincipal(expression = "id") UUID userId) {
    List<PaymentMethodDto> paymentMethods = paymentMethodService.getPaymentMethods(userId);
    return ResponseEntity.ok(paymentMethods);
  }

  @GetMapping("/{id}")
  public ResponseEntity<PaymentMethodDto> getPaymentMethod(@PathVariable UUID id) {
    return ResponseEntity.ok(
      paymentMethodService.getPaymentMethod(id)
    );
  } 

  @PostMapping("/add")
  public ResponseEntity<PaymentMethodDto> addPaymentMethod(
    @AuthenticationPrincipal User user,
    @RequestBody PaymentMethodRequest paymentMethodRequest
  ) {
    PaymentMethodDto paymentMethod = Mapper.MapToPaymentMethodDto(
      paymentMethodService.addPaymentMethod(user, paymentMethodRequest)
    );

    return new ResponseEntity<>(paymentMethod, HttpStatus.CREATED);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> removePaymentMethod(
    @PathVariable UUID id,
    @AuthenticationPrincipal(expression = "id") UUID userId
  ) {
    paymentMethodService.removePaymentMethod(id, userId);
    return ResponseEntity.noContent().build();
  }

  @PatchMapping("/{id}")
  public ResponseEntity<PaymentMethodDto> updatePaymentMethod(
    @PathVariable UUID id,
    @AuthenticationPrincipal(expression = "id") UUID userId,
    @Valid @RequestBody UpdatePaymentMethodRequest pmRequest
  ) {
    return ResponseEntity.ok(paymentMethodService.updatePaymentMethod(id, userId, pmRequest));
  }
}