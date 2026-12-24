package ru.gamestore.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.gamestore.model.enums.Role;

/**
 * Пользователь магазина. Регистрация и вход — по электронной почте.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Электронная почта — одновременно логин. */
    @Column(unique = true, nullable = false)
    private String email;

    /** Пароль хранится в зашифрованном виде (BCrypt). */
    @Column(nullable = false)
    private String password;

    private String fullName;

    /** Бонусный счёт: начисляется процентом от покупок, можно тратить. */
    private int bonusBalance = 0;

    @Enumerated(EnumType.STRING)
    private Role role = Role.ROLE_USER;

    public User(String email, String password, String fullName, Role role) {
        this.email = email;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
    }
}
