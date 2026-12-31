package com.example.template.configuration;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;

class ApiSecurityErrorHandler implements AuthenticationEntryPoint, AccessDeniedHandler {
  public void commence(HttpServletRequest req, HttpServletResponse res, AuthenticationException ex)
      throws IOException {
    res.setHeader("WWW-Authenticate", "Bearer");
    write(res, 401, "Unauthorized");
  }

  public void handle(HttpServletRequest req, HttpServletResponse res, AccessDeniedException ex)
      throws IOException {
    write(res, 403, "Forbidden");
  }

  private void write(HttpServletResponse res, int status, String title) throws IOException {
    res.setStatus(status);
    res.setContentType("application/problem+json");
    res.getWriter()
        .printf("{\"type\":\"about:blank\",\"title\":\"%s\",\"status\":%d}", title, status);
  }
}
