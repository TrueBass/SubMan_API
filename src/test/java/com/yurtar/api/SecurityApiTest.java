package com.yurtar.api;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;

import java.util.Date;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SecurityApiTest extends AbstractApiTest {

  @Value("${jwt.secret}")
  private String jwtSecret;

  @Test
  @DisplayName("TC05 Chronione endpointy bez tokena: 401")
  void protectedEndpointsRequireToken() throws Exception {
    mvc.perform(get("/subs")).andExpect(status().isUnauthorized());
    mvc.perform(post("/subs").contentType(MediaType.APPLICATION_JSON).content("{}"))
        .andExpect(status().isUnauthorized());
    mvc.perform(get("/pays")).andExpect(status().isUnauthorized());
    mvc.perform(post("/pays").contentType(MediaType.APPLICATION_JSON).content("{}"))
        .andExpect(status().isUnauthorized());
    mvc.perform(put("/users/me/password").contentType(MediaType.APPLICATION_JSON).content("{}"))
        .andExpect(status().isUnauthorized());
    mvc.perform(put("/users/me/email").contentType(MediaType.APPLICATION_JSON).content("{}"))
        .andExpect(status().isUnauthorized());
  }

  @Test
  @DisplayName("TC06 Token ze sfalszowanym podpisem i token wygasly: 401")
  void forgedAndExpiredTokensAreRejected() throws Exception {
    registerAndGetToken("john_doe");

    // Signed with a different key
    String forged = Jwts.builder()
        .subject("john_doe@test.com")
        .issuedAt(new Date())
        .expiration(new Date(System.currentTimeMillis() + 3_600_000))
        .signWith(Keys.hmacShaKeyFor(new byte[32]))
        .compact();

    // Signed with the real key, but expired an hour ago
    String expired = Jwts.builder()
        .subject("john_doe@test.com")
        .issuedAt(new Date(System.currentTimeMillis() - 7_200_000))
        .expiration(new Date(System.currentTimeMillis() - 3_600_000))
        .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret)))
        .compact();

    mvc.perform(auth(get("/subs"), forged)).andExpect(status().isUnauthorized());
    mvc.perform(auth(get("/subs"), expired)).andExpect(status().isUnauthorized());
  }
}
