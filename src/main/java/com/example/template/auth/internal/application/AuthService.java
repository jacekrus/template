package com.example.template.auth.internal.application;

import com.example.template.auth.internal.domain.User;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
  private final AccountRepository accounts;

  public AuthService(AccountRepository accounts) {
    this.accounts = accounts;
  }

  public record Profile(
      UUID id, String email, String displayName, String avatarUrl, boolean emailVerified) {
    static Profile from(User user) {
      return new Profile(
          user.id(), user.email(), user.displayName(), user.avatarUrl(), user.emailVerified());
    }
  }

  public Optional<Profile> me(String uid) {
    return accounts.find(uid).map(Profile::from);
  }

  public Optional<Profile> sync(String uid, String email, String name, String avatar) {
    String display = name == null || name.isBlank() ? null : name.strip();
    if (display != null && display.length() > 120) display = display.substring(0, 120);
    return accounts
        .sync(uid, email.strip().toLowerCase(Locale.ROOT), display, avatar)
        .map(Profile::from);
  }
}
