package ru.gamestore.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Форма регистрации. Валидация полей — Bean Validation.
 */
@Getter
@Setter
public class RegisterForm {

    @NotBlank(message = "Укажите имя")
    @Size(min = 2, max = 60, message = "Имя должно быть от 2 до 60 символов")
    private String fullName;

    @NotBlank(message = "Укажите электронную почту")
    @Email(message = "Некорректный адрес почты")
    private String email;

    @NotBlank(message = "Придумайте пароль")
    @Size(min = 6, max = 60, message = "Пароль должен быть не короче 6 символов")
    private String password;

    @NotBlank(message = "Повторите пароль")
    private String confirmPassword;
}
