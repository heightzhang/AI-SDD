package com.example.scaffold;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GreetingHttpTest {
  private static final HttpClient CLIENT =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

  @LocalServerPort private int port;
  private final JsonMapper mapper = JsonMapper.builder().build();

  @Test
  void servesJsonOverRealHttp() throws Exception {
    HttpResponse<String> response = request("/api/greeting");
    assertThat(response.statusCode()).isEqualTo(200);
    assertThat(response.headers().firstValue("Content-Type").orElseThrow())
        .startsWith("application/json");
    assertThat(mapper.readTree(response.body()).get("message").asString())
        .isEqualTo("Hello, World!");
  }

  @Test
  void servesProblemDetailsOverRealHttp() throws Exception {
    HttpResponse<String> response = request("/api/greeting?name=%20");
    assertThat(response.statusCode()).isEqualTo(400);
    assertThat(response.headers().firstValue("Content-Type").orElseThrow())
        .startsWith("application/problem+json");
    JsonNode body = mapper.readTree(response.body());
    assertThat(body.get("status").asInt()).isEqualTo(400);
    assertThat(body.get("title").asString()).isNotBlank();
    assertThat(body.get("detail").asString()).contains("empty");
    assertThat(body.has("trace")).isFalse();
    assertThat(body.has("exception")).isFalse();
  }

  private HttpResponse<String> request(String path) throws Exception {
    HttpRequest request =
        HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
            .timeout(Duration.ofSeconds(5))
            .GET()
            .build();
    return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
  }
}
