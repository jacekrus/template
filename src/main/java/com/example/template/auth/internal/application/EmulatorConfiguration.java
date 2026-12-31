package com.example.template.auth.internal.application;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

// The local emulator issues unsigned tokens. Only use its loopback account
// lookup, never parse these tokens as trusted production credentials.
@Configuration(proxyBeanMethods = false)
@Profile("local & auth-emulator")
class EmulatorConfiguration {
  record Account(
      String localId,
      String email,
      boolean emailVerified,
      String displayName,
      String photoUrl,
      boolean disabled) {}

  record Lookup(List<Account> users) {}

  @Bean
  org.jooq.conf.Settings emulatorSettings() {
    return new org.jooq.conf.Settings().withRenderSchema(false);
  }

  @Bean
  @org.springframework.boot.sql.init.dependency.DependsOnDatabaseInitialization
  JwtDecoder emulatorDecoder(
      DataSource db, org.jooq.DSLContext sql, @Value("${server.address}") String bind)
      throws Exception {
    try (var connection = db.getConnection()) {
      if (!Boolean.FALSE.equals(sql.settings().isRenderSchema())
          || !"auth_emulator".equals(connection.getSchema())
          || !"127.0.0.1".equals(bind))
        throw new IllegalStateException(
            "Authentication emulator requires loopback and an isolated schema");
    }
    var client = RestClient.create();
    return token -> {
      try {
        Lookup result =
            client
                .post()
                .uri(
                    "http://127.0.0.1:9099/identitytoolkit.googleapis.com/v1/accounts:lookup?key=demo")
                .body(Map.of("idToken", token))
                .retrieve()
                .body(Lookup.class);
        if (result == null || result.users() == null || result.users().size() != 1)
          throw new BadJwtException("Unknown test user");
        var user = result.users().getFirst();
        if (user.disabled() || user.localId() == null || user.email() == null)
          throw new BadJwtException("Invalid test user");
        var jwt =
            Jwt.withTokenValue(token)
                .header("alg", "none")
                .subject(user.localId())
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(60))
                .claim("email", user.email())
                .claim("email_verified", user.emailVerified());
        if (user.displayName() != null) jwt.claim("name", user.displayName());
        if (user.photoUrl() != null) jwt.claim("picture", user.photoUrl());
        return jwt.build();
      } catch (RestClientException ex) {
        throw new BadJwtException("Invalid emulator credentials");
      }
    };
  }
}
