package ru.gamestore.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.gamestore.model.PasswordResetToken;
import ru.gamestore.model.User;

import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByToken(String token);
    void deleteByUser(User user);
}
