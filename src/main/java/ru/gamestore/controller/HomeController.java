package ru.gamestore.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import ru.gamestore.model.Product;
import ru.gamestore.model.User;
import ru.gamestore.service.CartService;
import ru.gamestore.service.PromotionService;
import ru.gamestore.service.ProductService;

import java.util.List;

/**
 * Главная страница: рекламный баннер акций, новинки каталога.
 */
@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ProductService productService;
    private final PromotionService promotionService;
    private final CartService cartService;
    private final WebUtils webUtils;

    @GetMapping("/")
    public String home(Authentication auth, Model model) {
        User user = webUtils.currentUser(auth);
        if (user != null) {
            model.addAttribute("cartCount", cartService.getCount(user));
        }
        List<Product> all = productService.findAll();
        model.addAttribute("popular", all.stream().limit(8).toList());
        model.addAttribute("promotions", promotionService.getActivePromotions());
        return "index";
    }
}
