package com.yurtar.api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PerformanceSmokeTest extends AbstractApiTest {

  @Test
  @DisplayName("TC20 100 zadan GET /subs przy 50 subskrypcjach: p95 < 200 ms")
  void listSubscriptionsIsFast() throws Exception {
    String token = registerAndGetToken("john_doe");
    String pmId = createPaymentMethod(token, "Visa");
    for (int i = 0; i < 50; i++) {
      createSubscription(token, "Sub " + i, "MONTHLY", "2026-03-15", pmId);
    }

    // warm-up, not measured
    for (int i = 0; i < 10; i++) {
      mvc.perform(auth(get("/subs"), token)).andExpect(status().isOk());
    }

    long[] timesMicros = new long[100];
    for (int i = 0; i < timesMicros.length; i++) {
      long start = System.nanoTime();
      mvc.perform(auth(get("/subs"), token)).andExpect(status().isOk());
      timesMicros[i] = (System.nanoTime() - start) / 1_000;
    }
    Arrays.sort(timesMicros);
    double p50 = timesMicros[49] / 1000.0;
    double p95 = timesMicros[94] / 1000.0;
    double max = timesMicros[99] / 1000.0;
    System.out.printf("PERF GET /subs: p50=%.2f ms, p95=%.2f ms, max=%.2f ms%n", p50, p95, max);

    assertThat(p95).isLessThan(200.0);
  }
}
