package ru.gamestore.service;


import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.gamestore.model.PasswordResetToken;
import ru.gamestore.model.User;
import ru.gamestore.repository.PasswordResetTokenRepository;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private final PasswordResetTokenRepository tokenRepository;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    /** Запрос сброса: создаём токен и «отправляем письмо». */
    @Transactional
    public void createResetLink(String email) {
        User user = null;
        try {
            user = userService.getByEmail(email);
        } catch (Exception ignored) {}
        if (user == null) return; // намеренно: не раскрываем, существует ли email

        tokenRepository.deleteByUser(user); // старые токены этого пользователя больше не действуют

        PasswordResetToken token = new PasswordResetToken();
        token.setToken(UUID.randomUUID().toString().replace("-", ""));
        token.setUser(user);
        token.setExpiresAt(LocalDateTime.now().plusHours(1));
        tokenRepository.save(token);

        // Имитация письма: в реальной версии здесь отправка через JavaMailSender.
        System.out.println("=== ПИСЬМО (имитация) ===");
        System.out.println("Кому: " + email);
        System.out.println("Ссылка для сброса пароля (действительна 1 час):");
        System.out.println("http://localhost:8080/reset-password?token=" + token.getToken());
        System.out.println("=========================");
    }

    /** Смена пароля по токену. Возвращает false, если токен не найден или просрочен. */
    @Transactional
    public boolean resetPassword(String token, String newPassword) {
        PasswordResetToken reset = tokenRepository.findByToken(token).orElse(null);
        if (reset == null || reset.isExpired()) return false;

        User user = reset.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        tokenRepository.delete(reset); // одноразовость: токен гасим после использования
        return true;
    }
}
