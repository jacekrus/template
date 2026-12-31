package com.example.template.auth.internal.application;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

@Configuration(proxyBeanMethods = false)
class SessionConfiguration {
  @Bean
  OAuth2TokenValidator<Jwt> firebaseValidator(@Value("${auth.firebase-project}") String project) {
    if (project.isBlank()) throw new IllegalStateException("Set FIREBASE_PROJECT_ID");
    var defaults =
        JwtValidators.createDefaultWithIssuer("https://securetoken.google.com/" + project);
    return jwt -> {
      var now = Instant.now();
      if (defaults.validate(jwt).hasErrors()
          || !List.of(project).equals(jwt.getAudience())
          || jwt.getSubject() == null
          || jwt.getSubject().isBlank()
          || jwt.getSubject().length() > 128
          || jwt.getExpiresAt() == null
          || !jwt.getExpiresAt().isAfter(now)
          || jwt.getIssuedAt() == null
          || jwt.getIssuedAt().isAfter(now)
          || !(jwt.getClaims().get("auth_time") instanceof Number time)
          || time.longValue() > now.getEpochSecond()
          || time.longValue() <= 0
          || !(jwt.getClaims().get("firebase") instanceof Map<?, ?> identity)
          || !(identity.get("sign_in_provider") instanceof String provider)
          || !Set.of("password", "google.com").contains(provider))
        return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"));
      return OAuth2TokenValidatorResult.success();
    };
  }

  @Bean
  @Profile("!integration & !auth-emulator")
  JwtDecoder decoder(OAuth2TokenValidator<Jwt> validator) {
    var decoder =
        NimbusJwtDecoder.withJwkSetUri(
                "https://www.googleapis.com/service_accounts/v1/jwk/securetoken@system.gserviceaccount.com")
            .build();
    decoder.setJwtValidator(
        jwt ->
            jwt.getHeaders().get("kid") instanceof String kid && !kid.isBlank()
                ? validator.validate(jwt)
                : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token")));
    return decoder;
  }

  @Bean
  JwtAuthenticationConverter firebaseAuthentication(AccountRepository accounts) {
    var converter = new JwtAuthenticationConverter();
    converter.setJwtGrantedAuthoritiesConverter(
        jwt -> {
          var roles = new ArrayList<GrantedAuthority>();
          if (!Boolean.TRUE.equals(jwt.getClaims().get("email_verified"))
              || !(jwt.getClaims().get("email") instanceof String email)
              || email.length() > 254
              || email.indexOf('@') < 1) return roles;
          var access = accounts.access(jwt.getSubject());
          if (access.isPresent() && !access.get().active()) return roles;
          roles.add(new SimpleGrantedAuthority("SCOPE_profile"));
          access.ifPresent(
              a -> {
                if (a.read()) roles.add(new SimpleGrantedAuthority("SCOPE_notes.read"));
                if (a.write()) roles.add(new SimpleGrantedAuthority("SCOPE_notes.write"));
              });
          return roles;
        });
    return converter;
  }
}
