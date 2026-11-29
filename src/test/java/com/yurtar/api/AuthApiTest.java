package com.yurtar.api;

import com.jayway.jsonpath.JsonPath;
import com.yurtar.features.user.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthApiTest extends AbstractApiTest {

  @Test
  @DisplayName("TC01 Rejestracja: 201, tokeny, haslo zapisane jako BCrypt")
  void registerStoresBcryptHash() throws Exception {
    String response = register("john_doe", "john@test.com", "Password123");

    assertThat((String) JsonPath.read(response, "$.accessToken")).isNotBlank();
    assertThat((String) JsonPath.read(response, "$.refreshToken")).isNotBlank();

    User saved = userRepository.findByEmail("john@test.com").orElseThrow();
    assertThat(saved.getPassword()).isNotEqualTo("Password123").matches("^\\$2[aby]\\$.+");
  }

  @Test
  @DisplayName("TC02 Rejestracja z zajetym e-mailem i nazwa: 409")
  void registerDuplicateReturnsConflict() throws Exception {
    register("john_doe", "john@test.com", "Password123");

    mvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON)
            .content("{\"username\":\"other_user\",\"email\":\"john@test.com\",\"password\":\"Password123\"}"))
        .andExpect(status().isConflict());
    mvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON)
            .content("{\"username\":\"john_doe\",\"email\":\"other@test.com\",\"password\":\"Password123\"}"))
        .andExpect(status().isConflict());
  }

  @Test
  @DisplayName("TC03 Logowanie zlym haslem i nieznanym e-mailem: 401, ten sam komunikat")
  void loginFailureDoesNotRevealWhichFieldIsWrong() throws Exception {
    register("john_doe", "john@test.com", "Password123");

    String wrongPassword = mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"john@test.com\",\"password\":\"WrongPass1\"}"))
        .andExpect(status().isUnauthorized())
        .andReturn().getResponse().getContentAsString();
    String unknownEmail = mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"nobody@test.com\",\"password\":\"Password123\"}"))
        .andExpect(status().isUnauthorized())
        .andReturn().getResponse().getContentAsString();

    assertThat((String) JsonPath.read(wrongPassword, "$.detail"))
        .isEqualTo(JsonPath.read(unknownEmail, "$.detail"));
  }

  @Test
  @DisplayName("TC04 Refresh: poprawny token 200, nieznany token 401")
  void refreshToken() throws Exception {
    String refreshToken = JsonPath.read(register("john_doe", "john@test.com", "Password123"), "$.refreshToken");

    mvc.perform(post("/auth/refresh").contentType(MediaType.APPLICATION_JSON)
            .content("{\"refreshToken\":\"" + refreshToken + "\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accessToken").isNotEmpty());

    mvc.perform(post("/auth/refresh").contentType(MediaType.APPLICATION_JSON)
            .content("{\"refreshToken\":\"not-a-real-token\"}"))
        .andExpect(status().isUnauthorized());
  }
}
