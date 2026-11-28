package com.yurtar.features.subs.controller;

import com.yurtar.features.subs.dto.SubscriptionDto;
import com.yurtar.features.subs.dto.SubscriptionRequest;
import com.yurtar.features.subs.dto.UpdateSubscriptionRequest;
import com.yurtar.features.subs.service.SubsService;
import com.yurtar.features.user.entity.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/subs")
@RequiredArgsConstructor
public class SubsController {

  private final SubsService subsService;

  @PostMapping
  public ResponseEntity<SubscriptionDto> addSubscription(
          @AuthenticationPrincipal User user,
          @Valid @RequestBody SubscriptionRequest subRequest
  ) {

    return new ResponseEntity<>(
            subsService.addSubscription(user, subRequest),
            HttpStatus.CREATED
    );
  }

  @GetMapping
  public ResponseEntity<List<SubscriptionDto>> getSubscriptions(
          @AuthenticationPrincipal(expression = "id") UUID userId
  ) {
    return ResponseEntity.ok(subsService.getAllSubscriptions(userId));
  }

  @DeleteMapping("/{subId}")
  public ResponseEntity<Void> removeSubscription(
          @AuthenticationPrincipal(expression = "id") UUID userId,
          @PathVariable UUID subId) {
    subsService.removeSubscription(subId, userId);
    return ResponseEntity.noContent().build();
  }

  @PatchMapping("/{subId}")
  public ResponseEntity<SubscriptionDto> updateSubscription(
    @PathVariable UUID subId,
    @AuthenticationPrincipal(expression = "id") UUID userId,
    @Valid @RequestBody UpdateSubscriptionRequest updateSubRequest
  ) {
    return ResponseEntity.ok(subsService.updateSubscription(subId, userId, updateSubRequest));
  }
}
