package com.yurtar.api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PaymentMethodApiTest extends AbstractApiTest {

  @Test
  @DisplayName("TC13 GET /pays/{id} cudzej metody platnosci: 404")
  void cannotReadOtherUsersPaymentMethod() throws Exception {
    String alice = registerAndGetToken("alice");
    String bob = registerAndGetToken("bob_user");
    String alicePm = createPaymentMethod(alice, "Alice card");

    mvc.perform(auth(get("/pays/" + alicePm), bob))
        .andExpect(status().isNotFound());
  }

  @Test
  @DisplayName("TC15 POST /pays bez etykiety i typu: 400")
  void invalidPaymentMethodReturnsBadRequest() throws Exception {
    String token = registerAndGetToken("john_doe");

    mvc.perform(json(post("/pays"), token, "{\"lastFourDigits\":\"1234\"}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  @DisplayName("TC17 Usuniecie metody platnosci uzywanej przez subskrypcje: 409")
  void cannotDeletePaymentMethodInUse() throws Exception {
    String token = registerAndGetToken("john_doe");
    String pmId = createPaymentMethod(token, "Visa");
    createSubscription(token, "Netflix", "MONTHLY", "2026-03-15", pmId);

    mvc.perform(auth(delete("/pays/" + pmId), token))
        .andExpect(status().isConflict());
    assertThat(paymentMethodRepository.existsById(UUID.fromString(pmId))).isTrue();
  }

  @Test
  @DisplayName("TC18 Dwoch uzytkownikow tworzy metode o tej samej etykiecie: 201 dla obu")
  void labelsAreUniquePerUserNotGlobally() throws Exception {
    String alice = registerAndGetToken("alice");
    String bob = registerAndGetToken("bob_user");

    createPaymentMethod(alice, "Visa");
    String body = "{\"label\":\"Visa\",\"type\":\"CREDIT_CARD\",\"lastFourDigits\":\"9999\"}";
    mvc.perform(json(post("/pays"), bob, body))
        .andExpect(status().isCreated());
  }
}
