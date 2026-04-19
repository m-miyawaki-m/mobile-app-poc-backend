package com.example.app;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
class ApplicationSmokeTest {

  @Autowired
  TestRestTemplate rest;

  @Test
  void contextLoads() {
  }

  @Test
  @SuppressWarnings({"unchecked", "rawtypes"})
  void loginAndListItems() {
    var body = Map.of("username", "demo-user", "password", "demo-password");
    ResponseEntity<Map> loginRes = rest.postForEntity("/auth/login", body, Map.class);
    assertThat(loginRes.getStatusCode().is2xxSuccessful()).isTrue();
    var token = (String) loginRes.getBody().get("token");
    assertThat(token).isNotBlank();

    var headers = new HttpHeaders();
    headers.setBearerAuth(token);
    ResponseEntity<List> itemsRes = rest.exchange("/items", HttpMethod.GET,
        new HttpEntity<>(headers), List.class);
    assertThat(itemsRes.getStatusCode().is2xxSuccessful()).isTrue();
    assertThat(itemsRes.getBody()).hasSizeGreaterThanOrEqualTo(2);
  }
}
