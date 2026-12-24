package ru.gamestore.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import ru.gamestore.model.Order;
import ru.gamestore.model.User;
import ru.gamestore.service.CartService;
import ru.gamestore.service.OrderService;
import ru.gamestore.service.UserService;

/**
 * Личный кабинет: профиль, бонусный счёт, текущая покупка, история покупок.
 */
@Controller
@RequestMapping("/account")
@RequiredArgsConstructor
public class AccountController {

    private final UserService userService;
    private final OrderService orderService;
    private final CartService cartService;

    @GetMapping
    public String account(Authentication auth, Model model,
                          @org.springframework.web.bind.annotation.RequestParam(required = false) Long paid) {
        User user = userService.getByEmail(auth.getName());
        Order lastOrder = orderService.getLastOrder(user);

        model.addAttribute("user", user);
        model.addAttribute("cart", cartService.getCart(user));
        model.addAttribute("cartTotal", cartService.getTotal(user));
        model.addAttribute("cartCount", cartService.getCount(user));
        model.addAttribute("lastOrder", lastOrder);
        model.addAttribute("orders", orderService.getOrderHistory(user));
        model.addAttribute("justPaidId", paid);
        return "account";
    }
}
