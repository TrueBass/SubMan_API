package com.yurtar.features.subs.service;

import com.yurtar.features.payment_methods.entity.PaymentMethod;
import com.yurtar.features.payment_methods.repository.PaymentMethodRepository;
import com.yurtar.features.shared.enums.BillingCycle;
import com.yurtar.features.shared.exceptions.ResourceNotFoundException;
import com.yurtar.features.subs.dto.SubscriptionDto;
import com.yurtar.features.subs.dto.SubscriptionRequest;
import com.yurtar.features.subs.dto.UpdateSubscriptionRequest;
import com.yurtar.features.subs.entity.Subscription;
import com.yurtar.features.subs.repository.SubsRepository;
import com.yurtar.features.user.entity.User;
import com.yurtar.utils.Mapper;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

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

    PaymentMethod paymentMethod = paymentMethodRepository.findByIdAndUserId(
            subsRequest.paymentMethodId(), user.getId()
    ).orElseThrow(() -> new ResourceNotFoundException(
            "Payment Method", subsRequest.paymentMethodId()
    ));
    sub.setPaymentMethod(paymentMethod);

    return Mapper.MapToSubscriptionDto(subsRepository.save(sub));
  }

  public List<SubscriptionDto> getAllSubscriptions(UUID userId) {
    return subsRepository.findAllByUserId(userId);
  }

  public void removeSubscription(UUID subId, UUID userId) {
    Subscription sub = subsRepository.findByIdAndUserId(subId, userId).orElseThrow(
            ()->new ResourceNotFoundException("Subscription", subId)
    );

    subsRepository.delete(sub);
  }

  @Transactional 
  public SubscriptionDto updateSubscription(UUID subId, UUID userId, UpdateSubscriptionRequest updateSubRequest) {
    Subscription sub = subsRepository.findByIdAndUserId(subId, userId).orElseThrow(
      ()->new ResourceNotFoundException("Subscription", subId)
    );

    if(updateSubRequest.title() != null) sub.setTitle(updateSubRequest.title());
    if(updateSubRequest.plan() != null) sub.setPlan(updateSubRequest.plan());
    if(updateSubRequest.price() != null) sub.setPrice(updateSubRequest.price());
    if(updateSubRequest.billingCycle() != null)
      sub.setBillingCycle(updateSubRequest.billingCycle());
    
    UUID pmId = updateSubRequest.paymentMethodId();
    if(pmId != null) {
      PaymentMethod pm = paymentMethodRepository.findByIdAndUserId(pmId, userId)
      .orElseThrow(()->new ResourceNotFoundException("Payment Method", pmId));

      sub.setPaymentMethod(pm);
    }


    return Mapper.MapToSubscriptionDto(sub);
  }
}
