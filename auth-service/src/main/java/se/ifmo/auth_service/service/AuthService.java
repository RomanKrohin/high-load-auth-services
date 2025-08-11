package se.ifmo.auth_service.service;

import se.ifmo.auth_service.model.User;
import se.ifmo.auth_service.repository.UserRepository;
import se.ifmo.auth_service.security.JwtTokenProvider;
import se.ifmo.auth_service.security.PasswordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordService passwordService;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public CompletableFuture<User> registerUser(User user) {
        return passwordService.hashPasswordAsync(user.getPassword())
            .thenApply(hashedPassword -> {
                user.setPassword(hashedPassword);
                return userRepository.save(user);
            });
    }

    @Transactional(readOnly = true)
    public CompletableFuture<String> authenticateUser(String username, String password) {
        return CompletableFuture.supplyAsync(() ->
            userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"))
        ).thenCompose(user ->
            passwordService.verifyPasswordAsync(password, user.getPassword())
                .thenCompose(valid -> {
                    if (valid) {
                        return jwtTokenProvider.generateToken(username);
                    } else {
                        throw new RuntimeException("Invalid credentials");
                    }
                })
        );
    }
}