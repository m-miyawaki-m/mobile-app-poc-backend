package com.example.app.service;

import com.example.app.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
  private final String configuredUsername;
  private final String configuredPassword;
  private final JwtTokenProvider tokenProvider;

  public AuthService(
      @Value("${app.demo-user.username}") String configuredUsername,
      @Value("${app.demo-user.password}") String configuredPassword,
      JwtTokenProvider tokenProvider) {
    this.configuredUsername = configuredUsername;
    this.configuredPassword = configuredPassword;
    this.tokenProvider = tokenProvider;
  }

  public record TokenResult(String token, long expiresInSeconds) { }

  public TokenResult authenticate(String username, String password) {
    if (!configuredUsername.equals(username) || !configuredPassword.equals(password)) {
      throw new BadCredentialsException("invalid credentials");
    }
    var token = tokenProvider.create(username);
    return new TokenResult(token, tokenProvider.getExpirationSeconds());
  }
}
