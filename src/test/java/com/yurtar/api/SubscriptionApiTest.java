package com.yurtar.api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SubscriptionApiTest extends AbstractApiTest {

  @Test
  @DisplayName("TC07 Utworzenie subskrypcji MONTHLY: 201, nextBillingDate = start + 1 miesiac")
  void createMonthlySubscription() throws Exception {
    String token = registerAndGetToken("john_doe");
    String pmId = createPaymentMethod(token, "Visa");

    mvc.perform(json(post("/subs"), token, subscriptionJson("Netflix", "MONTHLY", "2026-03-15", pmId)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").isNotEmpty())
        .andExpect(jsonPath("$.title").value("Netflix"))
        .andExpect(jsonPath("$.plan").value("Premium"))
        .andExpect(jsonPath("$.price").value(49.99))
        .andExpect(jsonPath("$.billingCycle").value("MONTHLY"))
        .andExpect(jsonPath("$.nextBillingDate").value("2026-04-15"))
        .andExpect(jsonPath("$.paymentMethodId").value(pmId));
  }

  @Test
  @DisplayName("TC08 YEARLY i koniec miesiaca: 2027-03-15 oraz 2028-01-31 -> 2028-02-29")
  void billingDateEdgeCases() throws Exception {
    String token = registerAndGetToken("john_doe");
    String pmId = createPaymentMethod(token, "Visa");

    mvc.perform(json(post("/subs"), token, subscriptionJson("Cloud", "YEARLY", "2026-03-15", pmId)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.nextBillingDate").value("2027-03-15"));
    mvc.perform(json(post("/subs"), token, subscriptionJson("Gym", "MONTHLY", "2028-01-31", pmId)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.nextBillingDate").value("2028-02-29"));
  }

  @Test
  @DisplayName("TC09 GET /subs i GET /pays zwracaja tylko rekordy zalogowanego uzytkownika")
  void listsAreIsolatedPerUser() throws Exception {
    String alice = registerAndGetToken("alice");
    String bob = registerAndGetToken("bob_user");
    String alicePm = createPaymentMethod(alice, "Alice card");
    String bobPm = createPaymentMethod(bob, "Bob card");
    createSubscription(alice, "Netflix", "MONTHLY", "2026-03-15", alicePm);
    createSubscription(alice, "Spotify", "MONTHLY", "2026-03-15", alicePm);
    createSubscription(bob, "HBO", "MONTHLY", "2026-03-15", bobPm);

    mvc.perform(auth(get("/subs"), alice))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(2)));
    mvc.perform(auth(get("/subs"), bob))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(1)))
        .andExpect(jsonPath("$[0].title").value("HBO"));
    mvc.perform(auth(get("/pays"), bob))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(1)))
        .andExpect(jsonPath("$[0].label").value("Bob card"));
  }

  @Test
  @DisplayName("TC10 PATCH z samym title zmienia tylko tytul")
  void patchChangesOnlySentFields() throws Exception {
    String token = registerAndGetToken("john_doe");
    String pmId = createPaymentMethod(token, "Visa");
    String subId = createSubscription(token, "Netflix", "MONTHLY", "2026-03-15", pmId);

    mvc.perform(json(patch("/subs/" + subId), token, "{\"title\":\"Netflix 4K\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.title").value("Netflix 4K"))
        .andExpect(jsonPath("$.plan").value("Premium"))
        .andExpect(jsonPath("$.price").value(49.99))
        .andExpect(jsonPath("$.billingCycle").value("MONTHLY"))
        .andExpect(jsonPath("$.nextBillingDate").value("2026-04-15"));
  }

  @Test
  @DisplayName("TC11 PATCH i DELETE cudzej subskrypcji: 404, rekord bez zmian")
  void cannotModifyOtherUsersSubscription() throws Exception {
    String alice = registerAndGetToken("alice");
    String bob = registerAndGetToken("bob_user");
    String alicePm = createPaymentMethod(alice, "Alice card");
    String subId = createSubscription(alice, "Netflix", "MONTHLY", "2026-03-15", alicePm);

    mvc.perform(json(patch("/subs/" + subId), bob, "{\"title\":\"Hacked\"}"))
        .andExpect(status().isNotFound());
    mvc.perform(auth(delete("/subs/" + subId), bob))
        .andExpect(status().isNotFound());

    assertThat(subsRepository.findById(UUID.fromString(subId)))
        .hasValueSatisfying(s -> assertThat(s.getTitle()).isEqualTo("Netflix"));
  }

  @Test
  @DisplayName("TC12 Subskrypcja z cudza metoda platnosci: 404")
  void cannotUseOtherUsersPaymentMethod() throws Exception {
    String alice = registerAndGetToken("alice");
    String bob = registerAndGetToken("bob_user");
    String alicePm = createPaymentMethod(alice, "Alice card");

    mvc.perform(json(post("/subs"), bob, subscriptionJson("Netflix", "MONTHLY", "2026-03-15", alicePm)))
        .andExpect(status().isNotFound());
    assertThat(subsRepository.count()).isZero();
  }

  @Test
  @DisplayName("TC14 Niepoprawne dane subskrypcji: 400")
  void invalidSubscriptionInputReturnsBadRequest() throws Exception {
    String token = registerAndGetToken("john_doe");
    String pmId = createPaymentMethod(token, "Visa");

    // missing title
    mvc.perform(json(post("/subs"), token,
            "{\"price\":10,\"billingCycle\":\"MONTHLY\",\"startDate\":\"2026-03-15\",\"paymentMethodId\":\"" + pmId + "\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors.title").exists());
    // negative price
    mvc.perform(json(post("/subs"), token,
            "{\"title\":\"Netflix\",\"price\":-5,\"billingCycle\":\"MONTHLY\",\"startDate\":\"2026-03-15\",\"paymentMethodId\":\"" + pmId + "\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors.price").exists());
    // wrong date format
    mvc.perform(json(post("/subs"), token,
            "{\"title\":\"Netflix\",\"price\":10,\"billingCycle\":\"MONTHLY\",\"startDate\":\"15.03.2026\",\"paymentMethodId\":\"" + pmId + "\"}"))
        .andExpect(status().isBadRequest());
    // malformed UUID in path
    mvc.perform(auth(delete("/subs/not-a-uuid"), token))
        .andExpect(status().isBadRequest());
  }

  @Test
  @DisplayName("TC16 DELETE nieistniejacej subskrypcji: 404 ProblemDetail")
  void deleteMissingSubscriptionReturnsProblemDetail() throws Exception {
    String token = registerAndGetToken("john_doe");

    mvc.perform(auth(delete("/subs/" + UUID.randomUUID()), token))
        .andExpect(status().isNotFound())
        .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.detail").isNotEmpty());
  }

  @Test
  @DisplayName("TC19 PATCH zmieniajacy cykl MONTHLY -> YEARLY przelicza nextBillingDate")
  void changingCycleRecalculatesNextBillingDate() throws Exception {
    String token = registerAndGetToken("john_doe");
    String pmId = createPaymentMethod(token, "Visa");
    String subId = createSubscription(token, "Netflix", "MONTHLY", "2026-03-15", pmId);

    mvc.perform(json(patch("/subs/" + subId), token, "{\"billingCycle\":\"YEARLY\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.billingCycle").value("YEARLY"))
        .andExpect(jsonPath("$.nextBillingDate").value("2027-03-15"));
  }
}
