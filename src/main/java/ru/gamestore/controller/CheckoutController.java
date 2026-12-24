package ru.gamestore.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.gamestore.model.Order;
import ru.gamestore.model.User;
import ru.gamestore.service.CartService;
import ru.gamestore.service.OrderService;
import ru.gamestore.service.UserService;

/**
 * Оформление покупки: подтверждение корзины и оплата.
 */
@Controller
@RequestMapping("/checkout")
@RequiredArgsConstructor
public class CheckoutController {

    private final CartService cartService;
    private final OrderService orderService;
    private final UserService userService;

    @GetMapping
    public String checkoutPage(Authentication auth, Model model) {
        User user = userService.getByEmail(auth.getName());
        model.addAttribute("cart", cartService.getCart(user));
        model.addAttribute("total", cartService.getTotal(user));
        model.addAttribute("bonusBalance", user.getBonusBalance());
        model.addAttribute("cartCount", cartService.getCount(user));
        return "checkout";
    }

    @PostMapping
    public String pay(Authentication auth,
                      @RequestParam(defaultValue = "false") boolean useBonus,
                      Model model) {
        User user = userService.getByEmail(auth.getName());
        try {
            Order order = orderService.checkout(user, useBonus);
            return "redirect:/account?paid=" + order.getId();
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("cart", cartService.getCart(user));
            model.addAttribute("total", cartService.getTotal(user));
            model.addAttribute("bonusBalance", user.getBonusBalance());
            return "checkout";
        }
    }
}
