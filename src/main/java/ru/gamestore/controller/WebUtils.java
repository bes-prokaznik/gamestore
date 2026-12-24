package ru.gamestore.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import ru.gamestore.model.User;
import ru.gamestore.service.UserService;

/**
 * Общий помощник: получить текущего пользователя из Authentication.
 */
@Component
public class WebUtils {

    private final UserService userService;

    public WebUtils(UserService userService) {
        this.userService = userService;
    }

    /** Возвращает пользователя или null, если не авторизован. */
    public User currentUser(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return null;
        String name = auth.getName();
        if ("anonymousUser".equals(name)) return null;
        try {
            return userService.getByEmail(name);
        } catch (Exception e) {
            return null;
        }
    }
}
