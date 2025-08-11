package se.ifmo.auth_service.security;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class PasswordService {

    private static final int COST_FACTOR = 12;

    @Async
    public CompletableFuture<String> hashPasswordAsync(String password) {
        String salt = BCrypt.gensalt(COST_FACTOR);
        String hashedPassword = BCrypt.hashpw(password, salt);
        return CompletableFuture.completedFuture(hashedPassword);
    }

    @Async
    public CompletableFuture<Boolean> verifyPasswordAsync(String password, String hashedPassword) {
        boolean isMatched = BCrypt.checkpw(password, hashedPassword);
        return CompletableFuture.completedFuture(isMatched);
    }
}
