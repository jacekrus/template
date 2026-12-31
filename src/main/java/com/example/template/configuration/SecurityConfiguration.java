package com.example.template.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class SecurityConfiguration {
  @Bean
  SecurityFilterChain filter(
      HttpSecurity http, Environment env, JwtAuthenticationConverter converter) throws Exception {
    var errors = new ApiSecurityErrorHandler();
    return http.csrf(csrf -> csrf.disable())
        .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(
            a -> {
              a.requestMatchers("/actuator/health").permitAll();
              if (env.acceptsProfiles(Profiles.of("local")))
                a.requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**")
                    .permitAll();
              a.requestMatchers(HttpMethod.GET, "/api/v1/users/me")
                  .hasAuthority("SCOPE_profile")
                  .requestMatchers(HttpMethod.POST, "/api/v1/users/me/sync")
                  .hasAuthority("SCOPE_profile");
              String[] notes = {"/api/v1/notes", "/api/v1/notes/**"};
              a.requestMatchers(HttpMethod.GET, notes)
                  .hasAuthority("SCOPE_notes.read")
                  .requestMatchers(HttpMethod.POST, notes)
                  .hasAuthority("SCOPE_notes.write")
                  .requestMatchers(HttpMethod.PUT, notes)
                  .hasAuthority("SCOPE_notes.write")
                  .requestMatchers(HttpMethod.DELETE, notes)
                  .hasAuthority("SCOPE_notes.write")
                  .anyRequest()
                  .denyAll();
            })
        .oauth2ResourceServer(
            o ->
                o.jwt(j -> j.jwtAuthenticationConverter(converter))
                    .authenticationEntryPoint(errors)
                    .accessDeniedHandler(errors))
        .exceptionHandling(e -> e.authenticationEntryPoint(errors).accessDeniedHandler(errors))
        .build();
  }
}
