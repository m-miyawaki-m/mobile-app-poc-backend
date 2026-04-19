package com.example.app.controller;

import com.example.app.generated.api.AuthApi;
import com.example.app.generated.model.LoginRequest;
import com.example.app.generated.model.LoginResponse;
import com.example.app.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController implements AuthApi {

  private final AuthService authService;

  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  @Override
  public ResponseEntity<LoginResponse> login(LoginRequest request) {
    var result = authService.authenticate(request.getUsername(), request.getPassword());
    var body = new LoginResponse();
    body.setToken(result.token());
    body.setExpiresIn((int) result.expiresInSeconds());
    return ResponseEntity.ok(body);
  }
}
