package com.Lumi.br.LUMI.controller;

import com.Lumi.br.LUMI.model.UserAccount;
import com.Lumi.br.LUMI.repository.UserAccountRepository;
import com.Lumi.br.LUMI.security.AuthUser;
import com.Lumi.br.LUMI.security.JwtService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(UserAccountRepository userAccountRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public record RegisterRequest(@NotBlank @Email String email, @NotBlank @Size(min = 6, max = 100) String password, String name) {}
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (userAccountRepository.existsByEmailIgnoreCase(email)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "email_in_use", "message", "Email ja cadastrado"));
        }
        UserAccount user = new UserAccount();
        user.setEmail(email);
        user.setName((req.name() == null || req.name().isBlank()) ? email.substring(0, email.indexOf('@')) : req.name().trim());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user = userAccountRepository.save(user);
        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(authPayload(token, user));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        String email = req.email().trim().toLowerCase();
        return userAccountRepository.findByEmailIgnoreCase(email)
                .filter(u -> passwordEncoder.matches(req.password(), u.getPasswordHash()))
                .<ResponseEntity<?>>map(u -> ResponseEntity.ok(authPayload(jwtService.generateToken(u.getId(), u.getEmail(), u.getName()), u)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "invalid_credentials", "message", "Email ou senha invalidos")));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me() {
        UUID userId = AuthUser.id();
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized", "message", "Autenticacao necessaria"));
        }
        return userAccountRepository.findById(userId)
                .<ResponseEntity<?>>map(u -> ResponseEntity.ok(Map.of("id", u.getId(), "email", u.getEmail(), "name", u.getName())))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized", "message", "Usuario nao encontrado")));
    }

    private Map<String, Object> authPayload(String token, UserAccount user) {
        return Map.of(
                "token", token,
                "user", Map.of("id", user.getId(), "email", user.getEmail(), "name", user.getName())
        );
    }
}
