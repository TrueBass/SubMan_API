package com.yurtar.features.payment_methods.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yurtar.features.payment_methods.dto.PaymentMethodDto;
import com.yurtar.features.payment_methods.dto.PaymentMethodRequest;
import com.yurtar.features.payment_methods.dto.UpdatePaymentMethodRequest;
import com.yurtar.features.payment_methods.entity.PaymentMethod;
import com.yurtar.features.payment_methods.repository.PaymentMethodRepository;
import com.yurtar.features.shared.exceptions.ResourceInUseException;
import com.yurtar.features.shared.exceptions.PaymentMethodAlreadyExistsException;
import com.yurtar.features.shared.exceptions.ResourceNotFoundException;
import com.yurtar.features.subs.repository.SubsRepository;
import com.yurtar.features.user.entity.User;
import com.yurtar.utils.Mapper;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class PaymentMethodService {

  private final SubsRepository subsRepository;
  private final PaymentMethodRepository paymentMethodRepository;

  public List<PaymentMethodDto> getPaymentMethods(UUID userId) {
    List<PaymentMethodDto> paymentMethods = paymentMethodRepository.findAll(userId);

    return paymentMethods;
  }

  public PaymentMethodDto getPaymentMethod(UUID id) {
    PaymentMethod paymentMethod = paymentMethodRepository.findById(id)
      .orElseThrow(() -> new ResourceNotFoundException("Payment Method", id));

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

  public void removePaymentMethod(UUID id, UUID userId) {
    PaymentMethod pm = paymentMethodRepository.findByIdAndUserId(id, userId).orElseThrow(
      ()->new ResourceNotFoundException("Payment Method", id)
    );

    if (subsRepository.existsByPaymentMethodId(id))
      throw new ResourceInUseException(
        "Payment Method", id, "one or more subscriptions"
      );

    paymentMethodRepository.delete(pm);
  }

  @Transactional 
  public PaymentMethodDto updatePaymentMethod(UUID id, UUID userId, UpdatePaymentMethodRequest pmRequest) {
    PaymentMethod pm = paymentMethodRepository.findByIdAndUserId(id, userId).orElseThrow(
      ()->new ResourceNotFoundException("Payment Method", id)
    );

    if (pmRequest.label() != null) pm.setLabel(pmRequest.label());
    if (pmRequest.type() != null) pm.setType(pmRequest.type());
    if (pmRequest.lastFourDigits() != null) {
      pm.setLastFourDigits(
        pmRequest.lastFourDigits().isEmpty()? null:
        pmRequest.lastFourDigits()
      );
    }

    return Mapper.MapToPaymentMethodDto(pm);
  }
}
