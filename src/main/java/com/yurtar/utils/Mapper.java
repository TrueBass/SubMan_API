
package com.yurtar.utils;

import com.yurtar.features.payment_methods.dto.PaymentMethodDto;
import com.yurtar.features.payment_methods.dto.PaymentMethodRequest;
import com.yurtar.features.payment_methods.entity.PaymentMethod;
import com.yurtar.features.subs.dto.SubscriptionDto;
import com.yurtar.features.subs.dto.SubscriptionRequest;
import com.yurtar.features.subs.entity.Subscription;
import com.yurtar.features.user.dto.UserAuthDto;
import com.yurtar.features.user.dto.UserDto;
import com.yurtar.features.user.entity.User;

public final class Mapper {
  public static User MapToUser(UserDto userDto){
    return User.builder()
            .id(userDto.getId())
            .username(userDto.getUsername())
            .email(userDto.getEmail())
            .build();
  }

  public static User MapToUser(UserAuthDto userAuthDto){
    return User.builder()
            .username(userAuthDto.getUsername())
            .email(userAuthDto.getEmail())
            .password(userAuthDto.getPassword())
            .build();
  }

  public static PaymentMethod MapToPaymentMethod(PaymentMethodDto paymentMethodDto) {
    return PaymentMethod.builder()
      .id(paymentMethodDto.id())
      .label(paymentMethodDto.label())
      .type(paymentMethodDto.type())
      .lastFourDigits(paymentMethodDto.lastFourDigits())
      .build();
  }

  public static PaymentMethod MapToPaymentMethod(PaymentMethodRequest paymentMethodRequest) {
    return PaymentMethod.builder()
      .label(paymentMethodRequest.label())
      .type(paymentMethodRequest.type())
      .lastFourDigits(paymentMethodRequest.lastFourDigits())
      .build();
  }

  public static PaymentMethodDto MapToPaymentMethodDto(PaymentMethod paymentMethod) {
    return PaymentMethodDto.builder()
      .id(paymentMethod.getId())
      .label(paymentMethod.getLabel())
      .lastFourDigits(paymentMethod.getLastFourDigits())
      .type(paymentMethod.getType())
      .build();
  }

  public static Subscription MapToSubscription(SubscriptionDto subsDto) {
    return Subscription.builder()
            .id(subsDto.id())
            .title(subsDto.title())
            .plan(subsDto.plan())
            .price(subsDto.price())
            .billingCycle(subsDto.billingCycle())
            .nextBillingDate(subsDto.nextBillingDate())
            .build();
  }

  public static Subscription MapToSubscription(SubscriptionRequest sub) {
    return Subscription.builder()
            .title(sub.title())
            .plan(sub.plan())
            .price(sub.price())
            .billingCycle(sub.billingCycle())
            .build();
  }

  public static SubscriptionDto MapToSubscriptionDto(Subscription sub) {
    return SubscriptionDto.builder()
            .id(sub.getId())
            .title(sub.getTitle())
            .plan(sub.getPlan())
            .price(sub.getPrice())
            .billingCycle(sub.getBillingCycle())
            .nextBillingDate(sub.getNextBillingDate())
            .paymentMethodId(sub.getPaymentMethod().getId())
            .build();
  }
}
