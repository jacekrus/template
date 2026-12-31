package com.example.template.support;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

@TestConfiguration
public class JwtTestSupport {
  @Bean
  KeyPair integrationKeys() throws Exception {
    return KeyPairGenerator.getInstance("RSA").generateKeyPair();
  }

  @Bean
  JwtEncoder encoder(KeyPair pair) {
    return NimbusJwtEncoder.withKeyPair(
            (RSAPublicKey) pair.getPublic(), (RSAPrivateKey) pair.getPrivate())
        .build();
  }

  @Bean
  JwtDecoder decoder(KeyPair pair, OAuth2TokenValidator<Jwt> validator) {
    var decoder = NimbusJwtDecoder.withPublicKey((RSAPublicKey) pair.getPublic()).build();
    decoder.setJwtValidator(validator);
    return decoder;
  }

  public String token(
      String uid,
      String email,
      boolean verified,
      String audience,
      String provider,
      JwtEncoder encoder) {
    var now = Instant.now();
    return encoder
        .encode(
            JwtEncoderParameters.from(
                JwtClaimsSet.builder()
                    .issuer("https://securetoken.google.com/demo-luma")
                    .subject(uid)
                    .audience(List.of(audience))
                    .claim("email", email)
                    .claim("email_verified", verified)
                    .claim("firebase", Map.of("sign_in_provider", provider))
                    .claim("scope", "notes.read notes.write")
                    .claim("auth_time", now.minusSeconds(7200).getEpochSecond())
                    .issuedAt(now)
                    .expiresAt(now.plusSeconds(120))
                    .build()))
        .getTokenValue();
  }
}
