package com.yurtar.features.payment_methods.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.yurtar.features.payment_methods.dto.PaymentMethodDto;
import com.yurtar.features.payment_methods.dto.PaymentMethodRequest;
import com.yurtar.features.payment_methods.dto.UpdatePaymentMethodRequest;
import com.yurtar.features.payment_methods.entity.PaymentMethod;
import com.yurtar.features.payment_methods.repository.PaymentMethodRepository;
import com.yurtar.features.shared.exceptions.PaymentMethodAlreadyExistsException;
import com.yurtar.features.user.entity.User;
import com.yurtar.utils.Mapper;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class PaymentMethodService {

  private final PaymentMethodRepository paymentMethodRepository;

  public List<PaymentMethodDto> getPaymentMethods(UUID userId) {
    List<PaymentMethodDto> paymentMethods = paymentMethodRepository.findAll(userId);

    return paymentMethods;
  }

  public PaymentMethodDto getPaymentMethod(UUID id) {
    PaymentMethod paymentMethod = paymentMethodRepository.findById(id)
      .orElseThrow(() -> new IllegalArgumentException(
        String.format("Payment method with id \"%s\" not found.", id)
      ));

    return Mapper.MapToPaymentMethodDto(paymentMethod);
  }
  
  public PaymentMethod addPaymentMethod(User user, PaymentMethodRequest paymentMethodRequest) {
    if (paymentMethodRepository.existsByLabel(paymentMethodRequest.label())) {
      throw new PaymentMethodAlreadyExistsException(String.format(
        "Payment method with label \"%s\" already exists.",
        paymentMethodRequest.label()
      ));
    }

    PaymentMethod paymentMethod = Mapper.MapToPaymentMethod(paymentMethodRequest);
    paymentMethod.setUser(user);
    
    return paymentMethodRepository.save(paymentMethod);
  }

  public void removePaymentMethod(UUID id) {
    paymentMethodRepository.deleteById(id);
  }

  public PaymentMethodDto updatePaymentMethod(UUID id, User user, UpdatePaymentMethodRequest pmRequest) {
    PaymentMethod pm = paymentMethodRepository.findByIdAndUserId(id, user.getId());
    // TODO: continue this method.
  }
}
