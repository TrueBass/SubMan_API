package com.yurtar.features.subs.service;

import com.yurtar.features.payment_methods.entity.PaymentMethod;
import com.yurtar.features.payment_methods.repository.PaymentMethodRepository;
import com.yurtar.features.shared.enums.BillingCycle;
import com.yurtar.features.shared.exceptions.PaymentMethodAlreadyExistsException;
import com.yurtar.features.shared.exceptions.ResourceNotFoundException;
import com.yurtar.features.subs.dto.SubscriptionDto;
import com.yurtar.features.subs.dto.SubscriptionRequest;
import com.yurtar.features.subs.entity.Subscription;
import com.yurtar.features.subs.repository.SubsRepository;
import com.yurtar.features.user.entity.User;
import com.yurtar.utils.Mapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SubsService {

  private final SubsRepository subsRepository;
  private final PaymentMethodRepository paymentMethodRepository;

  public SubscriptionDto addSubscription(User user, SubscriptionRequest subsRequest) {
    Subscription sub = Mapper.MapToSubscription(subsRequest);
    sub.setNextBillingDate(
            sub.getBillingCycle() == BillingCycle.MONTHLY?
                    subsRequest.startDate().plusMonths(1):
                    subsRequest.startDate().plusYears(1)
    );
    sub.setUser(user);

    PaymentMethod paymentMethod = paymentMethodRepository.findById(
            subsRequest.paymentMethodId()).orElseThrow(
                    () -> new ResourceNotFoundException(
                            "Payment Method", subsRequest.paymentMethodId())
    );
    sub.setPaymentMethod(paymentMethod);

    return Mapper.MapToSubscriptionDto(subsRepository.save(sub));
  }
}
