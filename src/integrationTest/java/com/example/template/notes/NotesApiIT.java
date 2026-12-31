package com.example.template.notes;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.template.support.PostgresTestConfiguration;
import org.junit.jupiter.api.Test;

class NotesApiIT extends PostgresTestConfiguration {
  @Test
  void crud() throws Exception {
    String path = "/api/v1/notes";
    String json = "{\"title\":\"sampleXYZ\",\"body\":\"text\"}";
    var created = request("POST", path, "notes.write", json);
    assertThat(created.statusCode()).isEqualTo(201);
    String item = created.headers().firstValue("Location").orElseThrow();
    assertThat(request("GET", item, "notes.read", null).body()).contains("sampleXYZ");
    assertThat(request("GET", path + "?q=sampleXYZ&limit=1", "notes.read", null).body())
        .contains("sampleXYZ");
    assertThat(request("PUT", item, "notes.write", json.replace("sampleXYZ", "edited")).body())
        .contains("edited");
    assertThat(request("DELETE", item, "notes.write", null).statusCode()).isEqualTo(204);
    assertThat(request("GET", item, "notes.read", null).statusCode()).isEqualTo(404);
  }

  @Test
  void rejectsBlankTitle() throws Exception {
    var response =
        request("POST", "/api/v1/notes", "notes.write", "{\"title\":\" \",\"body\":\"\"}");
    assertThat(response.statusCode()).isEqualTo(400);
    assertThat(response.headers().firstValue("Content-Type").orElseThrow())
        .contains("problem+json");
  }
}
