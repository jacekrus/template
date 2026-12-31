package com.example.template.support;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(JwtTestSupport.class)
@ActiveProfiles("integration")
public abstract class PostgresTestConfiguration {
  @DynamicPropertySource
  static void database(DynamicPropertyRegistry registry) {
    String url = System.getenv("TEMPLATE_DISPOSABLE_JDBC_URL");
    if (url == null) {
      registry.add("spring.datasource.url", Db.INSTANCE::getJdbcUrl);
      registry.add("spring.datasource.username", Db.INSTANCE::getUsername);
      registry.add("spring.datasource.password", Db.INSTANCE::getPassword);
    } else {
      registry.add("spring.datasource.url", () -> url);
      registry.add(
          "spring.datasource.username", () -> System.getenv("TEMPLATE_DISPOSABLE_DB_USER"));
      registry.add(
          "spring.datasource.password", () -> System.getenv("TEMPLATE_DISPOSABLE_DB_PASSWORD"));
    }
  }

  private static class Db {
    static final PostgreSQLContainer INSTANCE = new PostgreSQLContainer("postgres:17-alpine");

    static {
      INSTANCE.start();
    }
  }

  @LocalServerPort private int port;
  @Autowired protected JwtTestSupport jwt;
  @Autowired protected org.springframework.jdbc.core.JdbcTemplate jdbc;
  @Autowired protected org.springframework.security.oauth2.jwt.JwtEncoder encoder;
  private final HttpClient client = HttpClient.newHttpClient();

  protected HttpResponse<String> request(String method, String path, String scope, String json)
      throws Exception {
    if (scope == null) return rawRequest(method, path, null, json);
    String uid = "fixture-" + scope.hashCode();
    String email = uid + "@example.test";
    jdbc.update(
        "insert into users(firebase_uid,email,display_name,notes_read,notes_write) values(?,?,?,?,?) on conflict do nothing",
        uid,
        email,
        "Developer",
        scope.contains("notes.read"),
        scope.contains("notes.write"));
    return rawRequest(
        method, path, jwt.token(uid, email, true, "demo-luma", "password", encoder), json);
  }

  protected HttpResponse<String> rawRequest(String method, String path, String bearer, String json)
      throws Exception {
    var builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
    if (bearer != null) builder.header("Authorization", "Bearer " + bearer);
    if (json != null) builder.header("Content-Type", "application/json");
    return client.send(
        builder
            .method(
                method,
                json == null
                    ? HttpRequest.BodyPublishers.noBody()
                    : HttpRequest.BodyPublishers.ofString(json))
            .build(),
        HttpResponse.BodyHandlers.ofString());
  }
}
