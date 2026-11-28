package com.yurtar.api;

import com.jayway.jsonpath.JsonPath;
import com.yurtar.features.jwt_auth.repository.RefreshTokenRepository;
import com.yurtar.features.payment_methods.repository.PaymentMethodRepository;
import com.yurtar.features.subs.repository.SubsRepository;
import com.yurtar.features.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public abstract class AbstractApiTest {

  @Autowired protected MockMvc mvc;
  @Autowired protected UserRepository userRepository;
  @Autowired protected SubsRepository subsRepository;
  @Autowired protected PaymentMethodRepository paymentMethodRepository;
  @Autowired protected RefreshTokenRepository refreshTokenRepository;

  @BeforeEach
  void cleanDatabase() {
    refreshTokenRepository.deleteAll();
    subsRepository.deleteAll();
    paymentMethodRepository.deleteAll();
    userRepository.deleteAll();
  }

  protected String register(String username, String email, String password) throws Exception {
    String body = """
        {"username":"%s","email":"%s","password":"%s"}""".formatted(username, email, password);
    return mvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isCreated())
        .andReturn().getResponse().getContentAsString();
  }

  protected String registerAndGetToken(String username) throws Exception {
    return JsonPath.read(register(username, username + "@test.com", "Password123"), "$.accessToken");
  }

  protected MockHttpServletRequestBuilder auth(MockHttpServletRequestBuilder request, String token) {
    return request.header("Authorization", "Bearer " + token);
  }

  protected MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String token, String body) {
    return auth(request, token).contentType(MediaType.APPLICATION_JSON).content(body);
  }

  protected String createPaymentMethod(String token, String label) throws Exception {
    String body = """
        {"label":"%s","type":"CREDIT_CARD","lastFourDigits":"1234"}""".formatted(label);
    MvcResult result = mvc.perform(json(post("/pays"), token, body))
        .andExpect(status().isCreated())
        .andReturn();
    return JsonPath.read(result.getResponse().getContentAsString(), "$.id");
  }

  protected String subscriptionJson(String title, String cycle, String startDate, String paymentMethodId) {
    return """
        {"title":"%s","plan":"Premium","price":49.99,"billingCycle":"%s","startDate":"%s","paymentMethodId":"%s"}"""
        .formatted(title, cycle, startDate, paymentMethodId);
  }

  protected String createSubscription(String token, String title, String cycle, String startDate, String pmId)
      throws Exception {
    MvcResult result = mvc.perform(json(post("/subs"), token, subscriptionJson(title, cycle, startDate, pmId)))
        .andExpect(status().isCreated())
        .andReturn();
    return JsonPath.read(result.getResponse().getContentAsString(), "$.id");
  }
}
