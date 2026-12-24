package ru.gamestore.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.gamestore.dto.RegisterForm;
import ru.gamestore.model.User;
import ru.gamestore.model.enums.Role;
import ru.gamestore.repository.UserRepository;

/**
 * Регистрация, вход и работа с текущим пользователем.
 */
@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /** Вход по почте: Spring Security вызывает этот метод при авторизации. */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден: " + email));
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole().name().replace("ROLE_", ""))
                .build();
    }

    @Transactional
    public User register(RegisterForm form) {
        if (userRepository.existsByEmail(form.getEmail().toLowerCase())) {
            throw new IllegalArgumentException("Пользователь с такой почтой уже зарегистрирован");
        }
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new IllegalArgumentException("Пароли не совпадают");
        }
        User user = new User(
                form.getEmail().toLowerCase(),
                passwordEncoder.encode(form.getPassword()),
                form.getFullName(),
                Role.ROLE_USER);
        user.setBonusBalance(100); // приветственные бонусы новым покупателям
        return userRepository.save(user);
    }

    public User getByEmail(String email) {
        return userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден: " + email));
    }

    /** Добавить бонусы на счёт пользователя. */
    @Transactional
    public void addBonus(User user, int amount) {
        user.setBonusBalance(Math.max(0, user.getBonusBalance() + amount));
        userRepository.save(user);
    }

    /** Списать бонусы со счёта. */
    @Transactional
    public void spendBonus(User user, int amount) {
        int spend = Math.min(amount, user.getBonusBalance());
        user.setBonusBalance(user.getBonusBalance() - spend);
        userRepository.save(user);
    }
}
