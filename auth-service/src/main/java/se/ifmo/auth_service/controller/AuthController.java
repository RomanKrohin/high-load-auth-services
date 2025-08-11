package se.ifmo.auth_service.controller;

import se.ifmo.auth_service.model.User;
import se.ifmo.auth_service.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public CompletableFuture<ResponseEntity<User>> register(@RequestBody User user) {
        return authService.registerUser(user)
            .thenApply(ResponseEntity::ok);
    }

    @PostMapping("/login")
    public CompletableFuture<ResponseEntity<String>> login(
            @RequestParam String username,
            @RequestParam String password) {
        return authService.authenticateUser(username, password)
            .thenApply(ResponseEntity::ok);
    }
}