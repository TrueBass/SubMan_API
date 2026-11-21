package com.yurtar.features.subs.entity;

import com.yurtar.features.payment_methods.entity.PaymentMethod;
import com.yurtar.features.shared.enums.BillingCycle;
import com.yurtar.features.user.entity.User;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import lombok.*;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.DialectOverride;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.UUID;

@Entity
@Table(name = "subscriptions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Subscription {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(nullable = false, length = 100)
  private String title;

  @Column(length = 50)
  private String plan;

  @Column(nullable = false, precision = 10, scale = 2)
  @DecimalMin("0.00")
  private BigDecimal price;

  @Column(nullable = false)
  @Enumerated(EnumType.STRING)
  private BillingCycle billingCycle;

  @Column(nullable = false)
  private LocalDate nextBillingDate;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_id",
    referencedColumnName = "id",
    nullable = false,
    foreignKey = @ForeignKey(
      name = "fk_subscription_user"
    )
  )
  private User user;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "payment_method_id",
    referencedColumnName = "id",
    nullable = false,
    foreignKey = @ForeignKey(
      name = "fk_subscription_payment_method"
    )
  )
  private PaymentMethod paymentMethod;
}
