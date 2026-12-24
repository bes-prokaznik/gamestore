package ru.gamestore.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import ru.gamestore.model.User;
import ru.gamestore.service.CartService;
import ru.gamestore.service.PromotionService;
import ru.gamestore.service.UserService;

import java.security.Principal;

/**
 * Глобальные атрибуты для всех страниц: данные шапки (корзина, акции) и футера.
 */
@ControllerAdvice
@RequiredArgsConstructor
public class GlobalControllerAdvice {

    private final UserService userService;
    private final CartService cartService;
    private final PromotionService promotionService;

    @ModelAttribute
    public void addGlobalAttributes(Principal principal, org.springframework.ui.Model model) {
        model.addAttribute("promotions", promotionService.getActivePromotions());
        if (principal instanceof Authentication auth) {
            User user = null;
            if (auth != null && auth.isAuthenticated()) {
                String name = auth.getName();
                if (!"anonymousUser".equals(name)) {
                    try { user = userService.getByEmail(name); } catch (Exception ignored) {}
                }
            }
            if (user != null) {
                model.addAttribute("currentUserName", user.getFullName());
                model.addAttribute("cartCount", cartService.getCount(user));
                model.addAttribute("bonusBalanceGlobal", user.getBonusBalance());
            }
        }
    }
}
