package ru.gamestore.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.gamestore.model.User;
import ru.gamestore.service.CartService;
import ru.gamestore.service.UserService;

/**
 * Корзина: добавить, удалить, изменить количество.
 */
@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final UserService userService;

    @GetMapping
    public String cartPage(Authentication auth, Model model) {
        User user = userService.getByEmail(auth.getName());
        model.addAttribute("cart", cartService.getCart(user));
        model.addAttribute("total", cartService.getTotal(user));
        model.addAttribute("cartCount", cartService.getCount(user));
        return "cart";
    }

    @PostMapping("/add/{productId}")
    public String addToCart(@PathVariable Long productId,
                            @RequestParam(defaultValue = "1") int quantity,
                            Authentication auth,
                            @RequestParam(required = false) String back) {
        User user = userService.getByEmail(auth.getName());
        cartService.addToCart(user, productId, quantity);
        return back != null && back.equals("product")
                ? "redirect:/product/" + productId + "?added"
                : "redirect:/cart";
    }

    @PostMapping("/remove/{productId}")
    public String removeFromCart(@PathVariable Long productId, Authentication auth) {
        User user = userService.getByEmail(auth.getName());
        cartService.removeFromCart(user, productId);
        return "redirect:/cart";
    }

    @PostMapping("/update/{productId}")
    public String updateQuantity(@PathVariable Long productId,
                                 @RequestParam int quantity,
                                 Authentication auth) {
        User user = userService.getByEmail(auth.getName());
        cartService.changeQuantity(user, productId, quantity);
        return "redirect:/cart";
    }
}
